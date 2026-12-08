package com.modelshelf.sdk.internal

import android.content.Context
import com.modelshelf.core.EnsureResult
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.FileSources
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.ModelFile
import com.modelshelf.core.FilesFingerprint
import com.modelshelf.core.ModelRef
import com.modelshelf.core.SpacePlan
import com.modelshelf.core.ModelSource
import com.modelshelf.core.PackageManifest
import com.modelshelf.core.RetryPolicy
import com.modelshelf.core.SdkContract
import com.modelshelf.core.TransferPolicy
import com.modelshelf.core.TransferProgress
import com.modelshelf.sdk.TransferControl
import com.modelshelf.sdk.internal.store.PathStore
import org.json.JSONObject

/**
 * 下载与提交。
 *
 * 关键约束（来自 PRD §5 与 A02/A07/A08/A09/A10）：
 * - 只有持有**包级独占锁**的进程才写 staging 与 packages（并发时第二个进程要么等，要么拿到 BUSY）；
 * - 已就绪的包**不得产生任何网络请求**；
 * - 续传必须按服务端真实响应决定追加还是重写：发了 Range 不等于一定会得到 206；
 * - `ready.json` 最后写，任何中途失败都不得让它出现。
 * - 失败按 [RetryPolicy] 退避重试；暂停在缓冲区边界生效，先落检查点再释放锁。
 */
internal class TransferEngine(
    private val store: PathStore,
    private val context: Context,
    private val locks: LockFiles,
) {

    private val client = HttpSourceClient(context)

    fun ensure(
        ref: ModelRef,
        source: ModelSource,
        policy: TransferPolicy,
        control: TransferControl? = null,
        onProgress: ((TransferProgress) -> Unit)? = null,
        mirrors: List<String> = emptyList(),
        preferMirror: Boolean = false,
    ): EnsureResult {
        if (policy.requireChargingOnly && !BatteryGate.isCharging(context)) {
            return EnsureResult.Failed(ref, LibraryError.of(ErrorCode.NETWORK_DISALLOWED, "策略要求充电时才允许传输"))
        }
        if (control?.isPaused == true) {
            return pausedBeforeStart(ref)
        }

        // 第二个进程并发进入：短暂等待持锁者完成，避免它把「别人正在下载」读成 BUSY 而误导用户
        val deadline = System.currentTimeMillis() + LOCK_WAIT_MILLIS
        var exclusive: LockHandle? = null
        while (exclusive == null) {
            if (queryReady(ref)) {
                val readyBytes = bytesOf(ref)
                onProgress?.invoke(TransferProgress(ref, readyBytes, readyBytes, System.currentTimeMillis()))
                return EnsureResult.Ready(ref, readyBytes, networkBytes = 0, resumedFromBytes = 0)
            }
            exclusive = locks.tryExclusive(ref.packageDigest)
            if (exclusive == null) {
                if (System.currentTimeMillis() >= deadline) {
                    return EnsureResult.Failed(
                        ref,
                        LibraryError.of(ErrorCode.BUSY, "另一个进程正在写入该模型包"),
                    )
                }
                Thread.sleep(LOCK_POLL_MILLIS)
            }
        }

        try {
            // 拿到锁后再查一次：持锁者可能刚刚提交完成
            if (queryReady(ref)) {
                val readyBytes = bytesOf(ref)
                onProgress?.invoke(TransferProgress(ref, readyBytes, readyBytes, System.currentTimeMillis()))
                return EnsureResult.Ready(ref, readyBytes, networkBytes = 0, resumedFromBytes = 0)
            }
            return download(ref, source, policy, control, onProgress, mirrors, preferMirror)
        } catch (error: LibraryException) {
            return EnsureResult.Failed(ref, error.error)
        } catch (error: Exception) {
            return EnsureResult.Failed(
                ref,
                LibraryError.of(ErrorCode.IO_ERROR, "下载失败：${error.message}", error),
            )
        } finally {
            exclusive.close()
        }
    }

    private fun download(
        ref: ModelRef,
        source: ModelSource,
        policy: TransferPolicy,
        control: TransferControl?,
        onProgress: ((TransferProgress) -> Unit)?,
        mirrors: List<String>,
        preferMirror: Boolean,
    ): EnsureResult {
        client.requireNetwork(policy.allowMeteredNetwork)

        val manifest = fetchManifest(source)
        val expected = source.expectedDigest
        if (expected != null && expected != manifest.contentId()) {
            throw LibraryException(
                LibraryError.of(
                    ErrorCode.HASH_MISMATCH,
                    "服务端清单的内容标识 ${manifest.contentId()} 与期望 $expected 不符",
                ),
            )
        }
        if (manifest.contentId() != ref.packageDigest) {
            throw LibraryException(
                LibraryError.of(
                    ErrorCode.HASH_MISMATCH,
                    "服务端清单内容标识 ${manifest.contentId()} 与本引用 ${ref.packageDigest} 不符",
                ),
            )
        }

        val checkpoint = DownloadCheckpoint.read(store, ref.packageDigest)
        val resumedFrom = checkpoint?.currentFileBytes ?: 0L
        var networkBytes = 0L
        val available = runCatching { store.availableBytes() }.getOrNull()?.let(Faults::availableBytes)
        if (available != null) {
            // 峰值 = 已落盘 + 包体 + 最大单文件（提交复制阶段），不是「包体 - 已下载」（PRD §5.2）
            val staged = checkpoint?.let { completedBytes(manifest, it) } ?: 0L
            val peak = SpacePlan.peakBytes(manifest.totalBytes, manifest.files.maxOfOrNull { it.size } ?: 0L, staged)
            SpacePlan.errorOrNull(peak, available)?.let { throw LibraryException(it) }
        }

        store.ensureDir(LibraryLayout.stagingPayload(ref.packageDigest))
        val files = manifest.files.sortedBy { it.path }
        fun emitProgress(written: Long) {
            onProgress?.invoke(TransferProgress(ref, written, manifest.totalBytes, System.currentTimeMillis()))
        }
        var startIndex = checkpoint?.completedFiles ?: 0
        var generation = (checkpoint?.generation ?: 0L)
        // 已完成文件的字节合计：写进检查点后，其它进程不必读清单也能显示进度
        var finishedBytes = files.take(startIndex).sumOf { it.size }

        var current = DownloadCheckpoint(
            ref = ref,
            totalBytes = manifest.totalBytes,
            completedFiles = startIndex,
            currentFile = files.getOrNull(startIndex)?.path,
            currentFileBytes = checkpoint?.currentFileBytes ?: 0L,
            etag = checkpoint?.etag,
            updatedAtMillis = System.currentTimeMillis(),
            generation = generation,
            completedBytes = finishedBytes,
        )
        onProgress?.invoke(
            TransferProgress(
                ref = ref,
                bytesWritten = finishedBytes + current.currentFileBytes,
                totalBytes = manifest.totalBytes,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )

        for (index in startIndex until files.size) {
            val file = files[index]
            val target = LibraryLayout.stagingEntry(ref.packageDigest, file.path)
            val candidates = FileSources.candidates(
                manifestUrl = source.manifestUrl,
                path = file.path,
                urls = file.urls,
                legacyUrl = file.url,
                mirrors = mirrors,
                preferMirror = preferMirror,
            )
            val failures = mutableListOf<String>()
            var success = false

            for ((candidateIndex, candidate) in candidates.withIndex()) {
                val label = "源 ${candidateIndex + 1}/${candidates.size}"
                val url = when (candidate) {
                    is FileSources.Resolution.Ok -> candidate.url
                    is FileSources.Resolution.Rejected -> {
                        failures += "$label ${candidate.url}：url 不合法：${candidate.reason}"
                        continue
                    }
                }

                // 切源必须丢弃上一源的半成品：不同源的字节即使 sha 相同，也不能假设前缀一致
                if (candidateIndex > 0) {
                    store.createFile(target)
                    current = current.copy(currentFileBytes = 0, etag = null)
                    current.write(store)
                }
                if (!store.exists(target)) store.createFile(target)
                var position = if (index == startIndex && candidateIndex == 0) current.currentFileBytes else 0L
                var attempt = 0
                onProgress?.invoke(
                    TransferProgress(
                        ref = ref,
                        bytesWritten = finishedBytes + position,
                        totalBytes = manifest.totalBytes,
                        updatedAtMillis = System.currentTimeMillis(),
                        sourceIndex = candidateIndex + 1,
                        sourceCount = candidates.size,
                    ),
                )

                var oversizedRetries = 0
                while (true) {
                    if (control?.isPaused == true) {
                        emitProgress(finishedBytes + position)
                        return paused(ref, manifest, current, files, file.path, position)
                    }
                    attempt++
                    var pausedMidFile = false
                    var stopSource = false
                    try {
                        val response = client.openStream(url, position, current.etag, source.headers)
                        val declared = response.totalBytes
                        if (declared != null && declared > 0 && declared != file.size) {
                            failures += "$label $url：长度不符（清单 ${file.size}，服务端 $declared）"
                            store.createFile(target)
                            position = 0
                            stopSource = true
                        } else {
                            var writePosition = position
                            if (!response.resumed) {
                                writePosition = 0
                                position = 0
                            }
                            response.use { streamResponse ->
                                store.openOutput(target, append = writePosition > 0).use { output ->
                                    val buffer = ByteArray(BUFFER_SIZE)
                                    while (true) {
                                        if (control?.isPaused == true) {
                                            pausedMidFile = true
                                            break
                                        }
                                        val read = streamResponse.stream.read(buffer)
                                        if (read < 0) break
                                        output.write(buffer, 0, read)
                                        writePosition += read
                                        networkBytes += read
                                        if (writePosition % CHECKPOINT_INTERVAL < read) {
                                            generation++
                                            current = current.copy(
                                                currentFile = file.path,
                                                currentFileBytes = writePosition,
                                                etag = streamResponse.etag ?: current.etag,
                                                updatedAtMillis = System.currentTimeMillis(),
                                                generation = generation,
                                            )
                                            current.write(store)
                                            onProgress?.invoke(
                                                TransferProgress(
                                                    ref = ref,
                                                    bytesWritten = finishedBytes + writePosition,
                                                    totalBytes = manifest.totalBytes,
                                                    updatedAtMillis = System.currentTimeMillis(),
                                                    sourceIndex = candidateIndex + 1,
                                                    sourceCount = candidates.size,
                                                ),
                                            )
                                        }
                                    }
                                    output.flush()
                                }
                            }
                            position = writePosition
                        }
                    } catch (error: LibraryException) {
                        if (error === HttpSourceClient.RANGE_UNSATISFIABLE) {
                            position = 0
                            current = current.copy(currentFileBytes = 0, etag = null)
                            if (!policy.retry.allowsAttempt(attempt)) {
                                failures += "$label $url：${error.error.message}"
                                stopSource = true
                            } else if (!sleepBeforeRetry(attempt, policy.retry, control)) {
                                emitProgress(finishedBytes + position)
                                return paused(ref, manifest, current, files, file.path, position)
                            }
                        } else if (!error.error.retryable || !policy.retry.allowsAttempt(attempt)) {
                            // 这一源没救了：记原因，换下一个源；全部失败才对外报错
                            failures += "$label $url：${error.error.message}"
                            stopSource = true
                        } else {
                            val onDisk = store.stat(target)?.sizeBytes ?: 0L
                            if (onDisk > position) {
                                store.createFile(target)
                                position = 0
                                current = current.copy(currentFileBytes = 0)
                            }
                            if (!sleepBeforeRetry(attempt, policy.retry, control)) {
                                return paused(ref, manifest, current, files, file.path, position)
                            }
                        }
                    }

                    if (stopSource) break
                    if (pausedMidFile) {
                        generation++
                        current = current.copy(
                            currentFile = file.path,
                            currentFileBytes = position,
                            updatedAtMillis = System.currentTimeMillis(),
                            generation = generation,
                        )
                        current.write(store)
                        emitProgress(finishedBytes + position)
                        return paused(ref, manifest, current, files, file.path, position)
                    }

                    val actualSize = store.stat(target)?.sizeBytes ?: -1
                    if (actualSize == file.size) {
                        val actualHash = store.openInput(target).use { DigestHelpers.sha256(it) }
                        if (actualHash == file.sha256) {
                            success = true
                            break
                        }
                        // 镜像被污染的典型场景：长度对、摘要不对。丢弃后换下一个源
                        failures += "$label $url：摘要不符"
                        store.createFile(target)
                        position = 0
                        break
                    }
                    if (actualSize > file.size) {
                        // 暂存文件比清单还长：多半是被杀进程的写入晚到叠加。丢掉重下一次，
                        // 但不把「可自愈的本地残渣」记成源失败。
                        oversizedRetries++
                        if (oversizedRetries > 2) {
                            failures += "$label $url：长度超出（$actualSize > ${file.size}）"
                            break
                        }
                        store.delete(target)
                        store.createFile(target)
                        position = 0
                        attempt = 0
                        continue
                    }
                    if (!policy.retry.allowsAttempt(attempt)) {
                        failures += "$label $url：未下载完整（$actualSize / ${file.size}）"
                        break
                    }
                    if (!sleepBeforeRetry(attempt, policy.retry, control)) {
                        return paused(ref, manifest, current, files, file.path, position)
                    }
                }
                if (success) break
            }

            if (!success) {
                discardStaging(ref)
                throw LibraryException(
                    LibraryError.of(
                        ErrorCode.TRANSFER_FAILED,
                        "文件 ${file.path} 的所有源都失败：\n" + failures.joinToString("\n") { "  - $it" },
                    ),
                )
            }

            generation++
            finishedBytes += file.size
            current = current.copy(
                completedFiles = index + 1,
                completedBytes = finishedBytes,
                currentFile = files.getOrNull(index + 1)?.path,
                currentFileBytes = 0,
                updatedAtMillis = System.currentTimeMillis(),
                generation = generation,
            )
            current.write(store)
        }

        commit(ref, manifest)
        onProgress?.invoke(TransferProgress(ref, manifest.totalBytes, manifest.totalBytes, System.currentTimeMillis()))
        return EnsureResult.Ready(
            ref = ref,
            bytes = manifest.totalBytes,
            networkBytes = networkBytes,
            resumedFromBytes = resumedFrom,
        )
    }

    /**
     * 退避等待。返回 false 表示等待期间用户按下暂停，调用方应立即落检查点返回。
     * 分片休眠是为了让暂停最多延迟 [PAUSE_POLL_MILLIS]，而不是一觉睡到下一次重试。
     */
    private fun sleepBeforeRetry(
        attempt: Int,
        retry: RetryPolicy,
        control: TransferControl?,
    ): Boolean {
        var remaining = retry.delayAfterFailure(attempt)
        while (remaining > 0) {
            if (control?.isPaused == true) return false
            val slice = minOf(remaining, PAUSE_POLL_MILLIS)
            Thread.sleep(slice)
            remaining -= slice
        }
        return control?.isPaused != true
    }

    private fun paused(
        ref: ModelRef,
        manifest: PackageManifest,
        checkpoint: DownloadCheckpoint,
        files: List<ModelFile>,
        currentFile: String?,
        currentFileBytes: Long,
    ): EnsureResult.Paused {
        val done = if (checkpoint.completedBytes > 0) {
            checkpoint.completedBytes
        } else {
            files.take(checkpoint.completedFiles).sumOf { it.size }
        }
        return EnsureResult.Paused(
            ref = ref,
            bytesWritten = done + currentFileBytes,
            totalBytes = manifest.totalBytes,
        )
    }

    /** 尚未拿到清单就被暂停：只能按磁盘上的检查点估算进度。 */
    private fun pausedBeforeStart(ref: ModelRef): EnsureResult.Paused {
        val checkpoint = runCatching { DownloadCheckpoint.read(store, ref.packageDigest) }.getOrNull()
        val manifest = runCatching {
            ManifestCodec.parse(JsonDocuments.read(store, LibraryLayout.packageManifest(ref.packageDigest)) ?: return@runCatching null)
        }.getOrNull()
        val total = manifest?.totalBytes ?: checkpoint?.totalBytes ?: 0L
        val written = if (manifest != null && checkpoint != null) completedBytes(manifest, checkpoint) else 0L
        return EnsureResult.Paused(ref, bytesWritten = written, totalBytes = total)
    }

    private fun fetchManifest(source: ModelSource): PackageManifest {
        val text = client.fetchText(source.manifestUrl, source.headers)
        val json = try {
            JSONObject(text)
        } catch (error: Exception) {
            throw LibraryException(
                LibraryError.of(ErrorCode.TRANSFER_FAILED, "清单不是合法 JSON：${error.message}", error),
            )
        }
        return try {
            ManifestCodec.parse(json)
        } catch (error: Exception) {
            throw LibraryException(
                LibraryError.of(ErrorCode.TRANSFER_FAILED, "清单结构不合法：${error.message}", error),
            )
        }
    }

    /** 提交：清单 → fsync → `ready.json` 最后写。 */
    private fun commit(ref: ModelRef, manifest: PackageManifest) {
        val digest = ref.packageDigest
        val packageDir = LibraryLayout.packageDir(digest)
        if (store.exists(LibraryLayout.packageReady(digest))) {
            // 持锁期间理论上不会有人发布；但 ready 可能存在而清单已丢（外部删除、半截恢复）。
            // 只有「ready + 清单且摘要一致」才算真发布，否则当半成品重建，否则会永远停在缺清单状态。
            val published = JsonDocuments.read(store, LibraryLayout.packageManifest(digest))
                ?.let { runCatching { ManifestCodec.parse(it).contentId() == digest }.getOrDefault(false) }
                ?: false
            if (published) return
            runCatching { store.delete(LibraryLayout.packageReady(digest)) }
        }
        if (store.exists(packageDir) && store.list(packageDir).isNotEmpty()) {
            // 半成品目录：先清空，避免上次中断留下的旧文件混进新提交（A10）
            store.deleteTree(packageDir)
        }
        store.ensureDir(LibraryLayout.packagePayload(digest))

        manifest.files.forEach { file ->
            val from = LibraryLayout.stagingEntry(digest, file.path)
            val to = LibraryLayout.packageEntry(digest, file.path)
            store.ensureDir(to.substringBeforeLast('/'))
            // 复制而不是移动：SAF 上跨目录 rename 常被提供方拒绝，复制一遍更可控
            store.openInput(from).use { input ->
                store.openOutput(to, append = false).use { output -> input.copyTo(output, BUFFER_SIZE) }
            }
        }

        JsonDocuments.writeAtomic(store, LibraryLayout.packageManifest(digest), ManifestCodec.toJson(manifest, manifest.contentId()))
        val now = System.currentTimeMillis()
        val ready = JSONObject()
            .put("schemaVersion", SdkContract.PACKAGE_SCHEMA_VERSION)
            .put("contentId", manifest.contentId())
            .put("totalBytes", manifest.totalBytes)
            .put("publishedAtMillis", now)
            .put("verifiedAtMillis", now)
        FilesFingerprint.ofFiles(manifest.files, lastModifiedOf(manifest, digest))?.let {
            ready.put("filesFingerprint", it)
        }
        JsonDocuments.writeAtomic(store, LibraryLayout.packageReady(digest), ready)

        store.deleteTree(LibraryLayout.stagingDir(digest))
    }

    /** 提交后各文件的修改时间，供「已核验指纹」使用（路径 → mtime）。 */
    internal fun lastModifiedOf(manifest: PackageManifest, digest: String): Map<String, Long> {
        val result = LinkedHashMap<String, Long>(manifest.files.size)
        manifest.files.forEach { file ->
            store.stat(LibraryLayout.packageEntry(digest, file.path))?.let { result[file.path] = it.lastModifiedMillis }
        }
        return result
    }

    private fun discardStaging(ref: ModelRef) {
        runCatching { store.deleteTree(LibraryLayout.stagingDir(ref.packageDigest)) }
    }

    private fun queryReady(ref: ModelRef): Boolean {
        val digest = ref.packageDigest
        if (!store.exists(LibraryLayout.packageReady(digest))) return false
        val json = JsonDocuments.read(store, LibraryLayout.packageManifest(digest)) ?: return false
        val manifest = runCatching { ManifestCodec.parse(json) }.getOrNull() ?: return false
        return manifest.contentId() == digest
    }

    private fun bytesOf(ref: ModelRef): Long = runCatching {
        val manifest = ManifestCodec.parse(
            JsonDocuments.read(store, LibraryLayout.packageManifest(ref.packageDigest))
                ?: return@runCatching 0L,
        )
        manifest.totalBytes
    }.getOrDefault(0L)

    private fun completedBytes(manifest: PackageManifest, checkpoint: DownloadCheckpoint): Long {
        val files = manifest.files.sortedBy { it.path }
        val done = files.take(checkpoint.completedFiles).sumOf { it.size }
        return done + checkpoint.currentFileBytes
    }

    private companion object {
        const val BUFFER_SIZE = 128 * 1024
        const val CHECKPOINT_INTERVAL = 1024L * 1024L
        const val LOCK_WAIT_MILLIS = 10_000L
        const val LOCK_POLL_MILLIS = 300L
        const val PAUSE_POLL_MILLIS = 100L
    }
}

/** 充电门禁：策略要求时才查询，避免无谓的系统调用。 */
internal object BatteryGate {
    fun isCharging(context: Context): Boolean {
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as? android.os.BatteryManager
            ?: return true
        return manager.isCharging
    }
}
