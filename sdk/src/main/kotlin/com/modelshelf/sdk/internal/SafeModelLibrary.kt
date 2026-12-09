package com.modelshelf.sdk.internal

import android.content.Context
import android.os.SystemClock
import android.util.Log
import android.os.Build
import com.modelshelf.core.DeleteResult
import com.modelshelf.core.DiagnosticReport
import com.modelshelf.core.EnsureResult
import com.modelshelf.core.EngineCompatibility
import com.modelshelf.core.EngineInfo
import com.modelshelf.core.CleanupResult
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.FilesFingerprint
import com.modelshelf.core.ProbeInfo
import com.modelshelf.core.toTaskState
import com.modelshelf.core.ImportResult
import com.modelshelf.core.LibraryError
import com.modelshelf.core.ModelPolicy
import com.modelshelf.core.LibraryException
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.ModelFile
import com.modelshelf.core.ModelHandle
import com.modelshelf.core.CachePolicy
import com.modelshelf.core.MigrationPolicy
import com.modelshelf.core.MigrationRecord
import com.modelshelf.core.MigrationSummary
import com.modelshelf.core.SdkContract
import com.modelshelf.core.CacheResult
import com.modelshelf.core.TelemetryEvent
import com.modelshelf.core.TelemetryPolicy
import com.modelshelf.core.ModelRef
import com.modelshelf.core.ModelSource
import com.modelshelf.core.PackageDetails
import com.modelshelf.core.PackageManifest
import com.modelshelf.core.PackageState
import com.modelshelf.core.PathRequirement
import com.modelshelf.core.PathResult
import com.modelshelf.core.StorageKind
import com.modelshelf.core.StorageLocation
import com.modelshelf.core.StorageStatus
import com.modelshelf.core.TransferPolicy
import com.modelshelf.core.TransferProgress
import com.modelshelf.core.UpgradeOffer
import com.modelshelf.core.VerifyResult
import com.modelshelf.sdk.LegacySource
import com.modelshelf.sdk.ModelLibrary
import com.modelshelf.sdk.TransferControl
import com.modelshelf.sdk.internal.store.PathStore
import com.modelshelf.sdk.internal.store.PrivatePathStore
import com.modelshelf.sdk.internal.store.SafPathStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import java.io.FileDescriptor

/** 复制时至少给用户留出的空间，避免把设备撑到 0。 */
private const val MIN_SPARE_BYTES = 8L * 1024 * 1024

/**
 * `ModelLibrary` 的实现。
 *
 * 所有状态判断都从磁盘重新读取，不做「内存里记着它好了」的缓存：
 * 共享目录的写入者可能是另一个 App，缓存会让 A04（隔离）、A06（卸载后仍可用）
 * 这类跨进程场景出现「本地看着好、实际已坏」。
 */
private const val LIST_CACHE_TTL_MILLIS = 1_200L
private const val TAG = "MODELSDK"

internal class SafeModelLibrary(
    private val store: PathStore,
    private val identity: JSONObject,
    override val location: StorageLocation,
    override val status: StorageStatus,
    private val context: Context,
) : ModelLibrary {

    val libraryId: String = identity.optString("libraryId")

    private val lockGuard = LockFiles(store)

    @Volatile
    private var listCache: List<PackageState>? = null

    @Volatile
    private var listCachedAtMillis: Long = 0L

    /** 一次目录遍历的结果在短窗口内复用：打开库时诊断与列表刷新不再各扫一遍。 */
    internal fun invalidateListCache() {
        listCache = null
        listCachedAtMillis = 0L
    }

    private val recorder = TelemetryRecorder(java.io.File(context.filesDir, "modelshelf-telemetry"))

    override fun query(ref: ModelRef): PackageState = try {
        queryRaw(ref)
    } catch (error: LibraryException) {
        if (error.error.code == ErrorCode.DIRECTORY_AUTH_REQUIRED) {
            PackageState.Broken(ref, error.error)
        } else {
            throw error
        }
    }

    private fun queryRaw(ref: ModelRef): PackageState = withIo {
        val digest = ref.packageDigest
        if (store.exists(LibraryLayout.packageDeletePending(digest))) {
            return@withIo PackageState.Deleting(ref)
        }

        val manifest = readManifestOrNull(digest)
        val ready = readReadyOrNull(digest)
        if (manifest == null || ready == null) {
            val checkpoint = readCheckpointOrNull(digest)
            return@withIo when {
                checkpoint != null -> PackageState.Partial(
                    ref = ref,
                    bytesWritten = checkpoint.bytesWritten,
                    totalBytes = checkpoint.totalBytes,
                )
                store.exists(LibraryLayout.packageDir(digest)) -> PackageState.Broken(
                    ref = ref,
                    error = LibraryError.of(
                        ErrorCode.MODEL_MISSING,
                        when {
                            ready != null -> "发布标记存在但清单缺失：目录可能被外部删除或篡改"
                            manifest != null -> "清单存在但发布标记缺失：上次提交未完成"
                            else -> "包目录存在但清单与发布标记都缺失"
                        },
                    ),
                )
                else -> PackageState.Missing(ref)
            }
        }

        val contentId = manifest.contentId()
        if (contentId != digest || readContentId(ready) != digest) {
            return@withIo PackageState.Broken(
                ref = ref,
                error = LibraryError.of(
                    ErrorCode.HASH_MISMATCH,
                    "内容标识不符：目录 $digest，清单 $contentId，发布标记 ${readContentId(ready)}",
                ),
            )
        }
        val lastModified = LinkedHashMap<String, Long>(manifest.files.size)
        val missing = manifest.files.firstOrNull { file ->
            val stat = store.stat(LibraryLayout.packageEntry(digest, file.path))
            if (stat != null && stat.sizeBytes == file.size) {
                lastModified[file.path] = stat.lastModifiedMillis
            }
            stat == null || stat.sizeBytes != file.size
        }
        if (missing != null) {
            return@withIo PackageState.Broken(
                ref = ref,
                error = LibraryError.of(ErrorCode.MODEL_MISSING, "包内文件缺失或大小不符：${missing.path}"),
            )
        }
        // 廉价指纹：明显被外部改过的包，不等到 verify 才降级（PRD §7.2）。
        val recorded = ready.optString("filesFingerprint").ifEmpty { null }
        val current = FilesFingerprint.ofFiles(manifest.files, lastModified)
        if (recorded != null && current != null && recorded != current) {
            return@withIo PackageState.Broken(
                ref = ref,
                error = LibraryError.of(
                    ErrorCode.HASH_MISMATCH,
                    "包内文件在发布后被改动：内容指纹与 ready.json 记录不符",
                ),
            )
        }
        PackageState.Ready(
            ref = ref,
            bytes = manifest.totalBytes,
            contentVerifiedAtMillis = ready.optLong("verifiedAtMillis", ready.optLong("publishedAtMillis", 0L)),
        )
    }

    override fun observe(ref: ModelRef): Flow<PackageState> = flow {
        while (true) {
            emit(query(ref))
            delay(OBSERVE_INTERVAL_MILLIS)
        }
    }.flowOn(Dispatchers.IO)

    override fun list(): List<PackageState> = try {
        val now = android.os.SystemClock.elapsedRealtime()
        val cached = listCache
        if (cached != null && now - listCachedAtMillis <= LIST_CACHE_TTL_MILLIS) {
            Log.i(TAG, "list count=${cached.size} elapsedMs=0 cached=true")
            cached
        } else {
            val started = android.os.SystemClock.elapsedRealtime()
            val fresh = listRaw()
            listCache = fresh
            listCachedAtMillis = android.os.SystemClock.elapsedRealtime()
            Log.i(TAG, "list count=${fresh.size} elapsedMs=${listCachedAtMillis - started} cached=false")
            fresh
        }
    } catch (error: LibraryException) {
        if (error.error.code == ErrorCode.DIRECTORY_AUTH_REQUIRED) emptyList() else throw error
    }

    private fun listRaw(): List<PackageState> = withIo {
        val states = LinkedHashMap<String, PackageState>()
        store.list(LibraryLayout.PACKAGES_DIR)
            .filter { it.isDirectory && it.name.length == 64 }
            .forEach { entry ->
                val digest = entry.name
                val manifest = readManifestOrNull(digest)
                if (manifest != null) {
                    states[digest] = query(manifest.ref())
                }
            }
        store.list(LibraryLayout.STAGING_DIR)
            .filter { it.isDirectory && it.name.length == 64 }
            .forEach { entry ->
                if (states.containsKey(entry.name)) return@forEach
                val digest = entry.name
                val checkpoint = readCheckpointOrNull(digest) ?: return@forEach
                states[digest] = PackageState.Partial(
                    ref = checkpoint.ref,
                    bytesWritten = checkpoint.bytesWritten,
                    totalBytes = checkpoint.totalBytes,
                )
            }
        store.list(LibraryLayout.PACKAGES_DIR)
            .filter { it.isDirectory && it.name.length == 64 && !states.containsKey(it.name) }
            .forEach { entry ->
                states[entry.name] = PackageState.Broken(
                    ref = ModelRef("unknown", 0, entry.name),
                    error = LibraryError.of(ErrorCode.HASH_MISMATCH, "包目录没有可解析的清单"),
                )
            }
        states.values.toList()
    }

    override suspend fun ensure(
        ref: ModelRef,
        source: ModelSource,
        policy: TransferPolicy,
        control: TransferControl?,
    ): EnsureResult = ensure(ref, source, policy, control, null)

    override suspend fun ensure(
        ref: ModelRef,
        source: ModelSource,
        policy: TransferPolicy,
        control: TransferControl?,
        onProgress: ((TransferProgress) -> Unit)?,
    ): EnsureResult {
        invalidateListCache()
        val taskId = recorder.newTaskId()
        val startedAt = System.currentTimeMillis()
        val result = withContext(Dispatchers.IO) {
            val rule = runCatching { policy() }.getOrNull()?.rule(ref.modelId)
            TransferEngine(store, context, lockGuard).ensure(
                ref = ref,
                source = source,
                policy = policy,
                control = control,
                onProgress = onProgress,
                mirrors = rule?.mirrors.orEmpty(),
                preferMirror = rule?.preferMirror ?: false,
            )
        }
        val (code, bytes) = when (result) {
            is EnsureResult.Ready -> "OK" to result.bytes
            is EnsureResult.Paused -> "PAUSED" to result.bytesWritten
            is EnsureResult.Failed -> result.error.code.name to 0L
        }
        recorder.record(taskId, "ensure", ref.packageDigest, bytes, System.currentTimeMillis() - startedAt, "final", code)
        return result
    }

    override fun cache(ref: ModelRef): CacheResult = withIo {
        val details = details(ref)
        val bytes = details?.totalBytes
        if (details == null || bytes == null) {
            CacheResult.Failed(LibraryError.of(ErrorCode.MODEL_MISSING, "模型未发布：$ref"))
        } else {
            val policy = CachePolicy.forModel(bytes, store.availableBytes() ?: 0L)
            cache(ref, policy)
        }
    }

    override fun cache(ref: ModelRef, policy: CachePolicy): CacheResult = withIo {
        val state = query(ref)
        if (state !is PackageState.Ready) {
            return@withIo CacheResult.Failed(LibraryError.of(ErrorCode.MODEL_MISSING, "包未就绪，无法缓存"))
        }
        val manifestJson = JsonDocuments.read(store, LibraryLayout.packageManifest(ref.packageDigest))
            ?: return@withIo CacheResult.Failed(LibraryError.of(ErrorCode.MODEL_MISSING, "缺少清单"))
        val manifest = ManifestCodec.parse(manifestJson)
        // 全盘权限下能直接读共享实体，复制就是纯浪费：返回包目录本身，`file()` 仍可拼出 payload/…
        val payloadDir = LibraryLayout.packagePayload(ref.packageDigest)
        val realRoot = store.realPath(payloadDir)
        if (realRoot != null) {
            return@withIo CacheResult.Ready(
                path = LibraryLayout.packageDir(ref.packageDigest),
                bytes = manifest.totalBytes,
                reused = true,
            )
        }
        ModelCache(store, context).ensure(ref, manifest, policy)
    }


    override fun pathRequirement(ref: ModelRef, files: List<String>?): PathRequirement? = withIo {
        val manifest = readManifestOrNull(ref.packageDigest) ?: return@withIo null
        val selected = selectFiles(manifest, files) ?: return@withIo null
        val bytes = selected.sumOf { it.size }
        val first = selected.firstOrNull { it.path == manifest.entry } ?: selected.firstOrNull() ?: return@withIo null
        val real = store.realPath(LibraryLayout.packageEntry(ref.packageDigest, first.path))
        PathRequirement(
            bytes = bytes,
            files = selected.size,
            allFilesAvailable = real != null,
            cacheReady = ModelCache(store, context).isReady(ref, selected),
        )
    }

    override fun pathFor(
        ref: ModelRef,
        files: List<String>?,
        onProgress: ((Long, Long) -> Unit)?,
    ): PathResult = withIo {
        val manifest = readManifestOrNull(ref.packageDigest)
            ?: return@withIo PathResult.Unavailable(LibraryError.of(ErrorCode.MODEL_MISSING, "清单缺失：$ref"))
        val selected = selectFiles(manifest, files)
            ?: return@withIo PathResult.Unavailable(LibraryError.of(ErrorCode.IO_ERROR, "清单里没有请求的文件：$files"))
        if (query(ref) !is PackageState.Ready) {
            return@withIo PathResult.Unavailable(LibraryError.of(ErrorCode.MODEL_MISSING, "包未就绪：$ref"))
        }
        val total = selected.sumOf { it.size }
        // 默认把清单的 entry 放在前面：调用方通常要的就是入口文件，而不是字典序第一个。
        val first = selected.firstOrNull { it.path == manifest.entry } ?: selected.first()
        // 1) 有全盘权限：直接给共享实体的绝对路径，零拷贝。
        val shared = store.realPath(LibraryLayout.packageEntry(ref.packageDigest, first.path))
        if (shared != null) return@withIo PathResult.Shared(shared, total)

        // 2) 没有全盘权限：复制到 App 私有目录，先算空间再说。
        val available = Faults.availableBytes(context.filesDir.usableSpace)
        if (available < total + MIN_SPARE_BYTES) {
            return@withIo PathResult.NeedsSpace(total, available)
        }
        val policy = CachePolicy(
            enabled = true,
            maxBytes = maxOf(total * 2, 64L * 1024 * 1024),
            ttlMillis = 7L * 24 * 60 * 60 * 1000,
        )
        when (val result = ModelCache(store, context).ensureSubset(ref, selected, policy, onProgress)) {
            is CacheResult.Ready -> PathResult.Copied(
                path = File(File(result.path, "payload"), first.path).absolutePath,
                bytes = result.bytes,
                reused = result.reused,
            )
            is CacheResult.Failed -> PathResult.Unavailable(result.error)
            CacheResult.Disabled -> PathResult.Disabled("缓存被禁用，无法提供私有路径")
        }
    }

    /** 取调用方点名的文件；`null` 表示整包，未知路径返回 null。 */
    private fun selectFiles(manifest: PackageManifest, files: List<String>?): List<ModelFile>? {
        if (files.isNullOrEmpty()) return manifest.files
        val wanted = files.toSet()
        val selected = manifest.files.filter { it.path in wanted }
        return if (selected.size == wanted.size) selected else null
    }

    override suspend fun import(
        ref: ModelRef,
        source: LegacySource,
        deleteSourceAfterImport: Boolean,
    ): ImportResult {
        invalidateListCache()
        val taskId = recorder.newTaskId()
        val startedAt = System.currentTimeMillis()
        val result = withContext(Dispatchers.IO) {
            LegacyImporter(store, context, lockGuard).import(ref, source, deleteSourceAfterImport)
        }
        val (code, bytes) = when (result) {
            is ImportResult.Imported -> "OK" to result.bytes
            is ImportResult.AlreadyCurrent -> "ALREADY_CURRENT" to 0L
            is ImportResult.Rejected -> result.error.code.name to 0L
        }
        recorder.record(taskId, "import", ref.packageDigest, bytes, System.currentTimeMillis() - startedAt, "final", code)
        return result
    }

    override fun openModel(ref: ModelRef): ModelHandle = openModel(ref, null)

    override fun openModel(ref: ModelRef, requirements: EngineInfo?): ModelHandle = withIo {
        val state = query(ref)
        if (state !is PackageState.Ready) {
            throw LibraryException(
                LibraryError.of(
                    ErrorCode.MODEL_MISSING,
                    "包未就绪：$state",
                ),
            )
        }
        val manifest = readManifestOrNull(ref.packageDigest)
            ?: throw LibraryException(LibraryError.of(ErrorCode.MODEL_MISSING, "清单缺失"))
        // 引擎兼容性在拿锁与开 FD 之前判定（PRD §4.1）：让失败停在码上，而不是让引擎加载到一半崩。
        val engine = manifest.engine
        if (engine == null) {
            // 旧清单可以不带 engine；但调用方明确给了期望引擎时，不能假装校验过。
            if (requirements != null) {
                throw LibraryException(
                    LibraryError.of(ErrorCode.ENGINE_INCOMPATIBLE, "清单未声明引擎，无法确认与 ${requirements.name} 兼容"),
                )
            }
        } else {
            val verdict = EngineCompatibility.check(engine, Build.SUPPORTED_ABIS.toList(), requirements)
            EngineCompatibility.errorOrNull(verdict)?.let { throw LibraryException(it) }
        }
        // 共享锁：读者之间互不阻塞，但会挡住 delete 的独占锁（A12）
        val handle = lockGuard.tryShared(ref.packageDigest)
            ?: throw LibraryException(LibraryError.of(ErrorCode.BUSY, "包正在被写入或删除"))
        try {
            val pfd = store.openFileDescriptor(LibraryLayout.packageEntry(ref.packageDigest, manifest.entry), "r")
            Handle(
                store, ref, manifest.entry, manifest.entryFile,
                LibraryLayout.packageEntry(ref.packageDigest, manifest.entry), pfd, handle,
                realPath = store.realPath(LibraryLayout.packageEntry(ref.packageDigest, manifest.entry)),
            )
        } catch (error: Exception) {
            handle.close()
            throw error
        }
    }

    override fun openFile(ref: ModelRef, relativePath: String): ModelHandle = withIo {
        val state = query(ref)
        if (state !is PackageState.Ready) {
            throw LibraryException(LibraryError.of(ErrorCode.MODEL_MISSING, "包未就绪：$state"))
        }
        val manifest = readManifestOrNull(ref.packageDigest)
            ?: throw LibraryException(LibraryError.of(ErrorCode.MODEL_MISSING, "清单缺失"))
        val file = manifest.files.firstOrNull { it.path == relativePath }
            ?: throw LibraryException(
                LibraryError.of(ErrorCode.MODEL_MISSING, "清单里没有这个文件：$relativePath"),
            )
        val handle = lockGuard.tryShared(ref.packageDigest)
            ?: throw LibraryException(LibraryError.of(ErrorCode.BUSY, "包正在被写入或删除"))
        try {
            val pfd = store.openFileDescriptor(LibraryLayout.packageEntry(ref.packageDigest, file.path), "r")
            Handle(
                store, ref, file.path, file,
                LibraryLayout.packageEntry(ref.packageDigest, file.path), pfd, handle,
                realPath = store.realPath(LibraryLayout.packageEntry(ref.packageDigest, file.path)),
            )
        } catch (error: Exception) {
            handle.close()
            throw error
        }
    }

    override fun verify(ref: ModelRef): VerifyResult = withIo {
        val manifest = readManifestOrNull(ref.packageDigest)
            ?: return@withIo VerifyResult.Invalid(
                ref,
                // 「清单不存在」与「清单存在但读不出来」是两件事：前者可能只是没下载，
                // 后者说明目录被外部破坏，必须报 IO_ERROR 而不是伪装成缺失（AUD-01）。
                if (store.exists(LibraryLayout.packageManifest(ref.packageDigest))) {
                    LibraryError.of(ErrorCode.IO_ERROR, "清单存在但无法读取或解析，目录可能已被破坏")
                } else {
                    LibraryError.of(ErrorCode.MODEL_MISSING, "清单缺失，无法校验")
                },
            )
        var bytes = 0L
        var checked = 0
        for (file in manifest.files) {
            val path = LibraryLayout.packageEntry(ref.packageDigest, file.path)
            val stat = store.stat(path)
                ?: return@withIo VerifyResult.Invalid(
                    ref,
                    LibraryError.of(ErrorCode.MODEL_MISSING, "文件缺失：${file.path}"),
                )
            if (stat.sizeBytes != file.size) {
                return@withIo VerifyResult.Invalid(
                    ref,
                    LibraryError.of(
                        ErrorCode.HASH_MISMATCH,
                        "大小不符：${file.path} 期望 ${file.size} 实际 ${stat.sizeBytes}",
                    ),
                )
            }
            val actual = store.openInput(path).use { input -> DigestHelpers.sha256(input) }
            if (actual != file.sha256) {
                return@withIo VerifyResult.Invalid(
                    ref,
                    LibraryError.of(
                        ErrorCode.HASH_MISMATCH,
                        "摘要不符：${file.path} 期望 ${file.sha256} 实际 $actual",
                    ),
                )
            }
            bytes += stat.sizeBytes
            checked++
        }
        val contentId = manifest.contentId()
        if (contentId != ref.packageDigest) {
            return@withIo VerifyResult.Invalid(
                ref,
                LibraryError.of(ErrorCode.HASH_MISMATCH, "内容标识不符：清单 $contentId，引用 ${ref.packageDigest}"),
            )
        }
        // 全量校验通过 → 刷新「已核验」时间与指纹，后续 query 用廉价比对即可。
        val ready = readReadyOrNull(ref.packageDigest)
        if (ready != null) {
            val lastModified = LinkedHashMap<String, Long>(manifest.files.size)
            manifest.files.forEach { file ->
                store.stat(LibraryLayout.packageEntry(ref.packageDigest, file.path))?.let {
                    lastModified[file.path] = it.lastModifiedMillis
                }
            }
            FilesFingerprint.ofFiles(manifest.files, lastModified)?.let { ready.put("filesFingerprint", it) }
            ready.put("verifiedAtMillis", System.currentTimeMillis())
            runCatching { JsonDocuments.writeAtomic(store, LibraryLayout.packageReady(ref.packageDigest), ready) }
        }
        VerifyResult.Valid(ref, bytes, checked)
    }

    override fun delete(ref: ModelRef): DeleteResult {
        invalidateListCache()
        val taskId = recorder.newTaskId()
        val startedAt = System.currentTimeMillis()
        val result = withIo {
        val digest = ref.packageDigest
        if (!store.exists(LibraryLayout.packageDir(digest)) &&
            !store.exists(LibraryLayout.stagingDir(digest))
        ) {
            return@withIo DeleteResult.Deleted(ref)
        }
        val exclusive = lockGuard.tryExclusive(digest)
            ?: return@withIo DeleteResult.Busy(
                ref,
                LibraryError.of(ErrorCode.BUSY, "包仍被读取中，已阻止删除"),
            )
        try {
            store.writeText(LibraryLayout.packageDeletePending(digest), System.currentTimeMillis().toString())
            finishDeletion(digest)
            DeleteResult.Deleted(ref)
        } catch (error: Exception) {
            // 删到一半：保留 delete.pending，下次 delete/diagnose 继续清理
            DeleteResult.Failed(
                ref,
                LibraryError.of(
                    ErrorCode.CLEANUP_PENDING,
                    "删除被中断，已标记待清理：${error.message}",
                    error,
                ),
            )
        } finally {
            exclusive.close()
        }
        }
        val code = when (result) {
            is DeleteResult.Deleted -> "OK"
            is DeleteResult.Busy -> "BUSY"
            is DeleteResult.Failed -> result.error.code.name
        }
        recorder.record(taskId, "delete", ref.packageDigest, 0L, System.currentTimeMillis() - startedAt, "final", code)
        return result
    }

    override fun probes(): List<ProbeInfo> = withIo { CapabilityProbe.readAll(store) }

    override fun migrations(): List<MigrationRecord> = withIo {
        val files = runCatching { store.list(LibraryLayout.MIGRATIONS_DIR) }
            .getOrDefault(emptyList())
            .filter { !it.isDirectory && it.name.endsWith(".json") }
        files.mapNotNull { entry ->
            val json = runCatching { JsonDocuments.read(store, "${LibraryLayout.MIGRATIONS_DIR}/${entry.name}") }
                .getOrNull() ?: return@mapNotNull null
            MigrationRecord(
                packageName = json.optString("packageName"),
                modelId = json.optString("modelId"),
                compatVersion = json.optInt("compatVersion", 0),
                digest = json.optString("digest"),
                state = json.optString("state", "failed"),
                bytes = json.optLong("bytes", 0L),
                totalBytes = json.optLong("totalBytes", 0L),
                error = json.optString("error").takeIf { it.isNotBlank() && it != "null" },
                updatedAtMillis = json.optLong("updatedAtMillis", 0L),
            )
        }.sortedByDescending { it.updatedAtMillis }
    }

    override fun pendingSharedUpgrade(): StorageLocation? {
        if (location.kind != StorageKind.APP_PRIVATE) return null
        val grant = context.contentResolver.persistedUriPermissions
            .filter { it.isWritePermission && it.uri.scheme == "content" }
            .maxByOrNull { it.persistedTime }
            ?: return null
        val name = grant.uri.lastPathSegment?.substringAfterLast('/')?.substringAfter(':') ?: "shared"
        return StorageLocation(StorageKind.SHARED_TREE, name, StorageLocation.opaqueId(grant.uri.toString()))
    }

    private fun newestWriteGrant() = context.contentResolver.persistedUriPermissions
        .filter { it.isWritePermission && it.uri.scheme == "content" }
        .maxByOrNull { it.persistedTime }

    private fun displayNameOf(uri: android.net.Uri): String =
        uri.lastPathSegment?.substringAfterLast('/')?.substringAfter(':')?.takeIf { it.isNotBlank() } ?: "shared"

    override suspend fun upgradeOffer(): UpgradeOffer? = withContext(Dispatchers.IO) {
        if (store.kind != StorageKind.APP_PRIVATE) return@withContext null
        val grant = newestWriteGrant() ?: return@withContext null
        val mine = list().filterIsInstance<PackageState.Ready>()
        if (mine.isEmpty()) return@withContext null
        val target = runCatching { SafPathStore(context, grant.uri) }.getOrNull()
            ?: return@withContext null
        try {
            var sharedBytes = 0L
            target.list(LibraryLayout.PACKAGES_DIR).filter { it.isDirectory }.forEach { entry ->
                sharedBytes += runCatching {
                    JsonDocuments.read(target, LibraryLayout.packageReady(entry.name))?.optLong("totalBytes", 0L) ?: 0L
                }.getOrDefault(0L)
            }
            val bytes = mine.sumOf { it.bytes }
            UpgradeOffer(
                location = StorageLocation(StorageKind.SHARED_TREE, displayNameOf(grant.uri), StorageLocation.opaqueId(grant.uri.toString())),
                models = mine.size,
                bytes = bytes,
                alreadySharedBytes = sharedBytes,
                reason = "私有库里有 ${mine.size} 个模型（${bytes / 1024 / 1024} MiB），共享目录已有写授权；搬过去可让多个应用共用同一份",
            )
        } finally {
            runCatching { target.close() }
        }
    }

    override suspend fun migrateToShared(
        policy: MigrationPolicy,
        onProgress: ((MigrationRecord) -> Unit)?,
    ): MigrationSummary = withContext(Dispatchers.IO) {
        if (store.kind != StorageKind.APP_PRIVATE) {
            return@withContext migratePrivate(context, policy, onProgress)
        }
        val grant = newestWriteGrant() ?: return@withContext MigrationSummary.None
        val target = SafPathStore(context, grant.uri)
        try {
            val location = StorageLocation(
                StorageKind.SHARED_TREE,
                displayNameOf(grant.uri),
                StorageLocation.opaqueId(grant.uri.toString()),
            )
            val targetLibrary = SafeModelLibrary(target, JSONObject(), location, StorageStatus.AVAILABLE, context)
            targetLibrary.migratePrivate(context, policy, onProgress)
        } finally {
            runCatching { target.close() }
        }
    }

    override suspend fun migratePrivate(
        context: android.content.Context,
        policy: MigrationPolicy,
        onProgress: ((MigrationRecord) -> Unit)?,
    ): MigrationSummary {
        if (!policy.enabled) return MigrationSummary.None
        // 迁移记录目录第一次可能还不存在
        runCatching { store.ensureDir(LibraryLayout.MIGRATIONS_DIR) }
        val privateRoot = java.io.File(context.filesDir, SdkContract.DEFAULT_BRAND_DIR)
        val packagesDir = java.io.File(privateRoot, LibraryLayout.PACKAGES_DIR)
        val dirs = packagesDir.listFiles()?.filter { it.isDirectory } ?: return MigrationSummary.None
        var imported = 0
        var skipped = 0
        var failed = 0
        var bytes = 0L
        val writer = context.packageName
        for (dir in dirs.take(policy.maxModels)) {
            val digest = dir.name
            val manifestFile = java.io.File(dir, LibraryLayout.MANIFEST_JSON)
            val readyFile = java.io.File(dir, LibraryLayout.READY_JSON)
            if (!manifestFile.isFile || !readyFile.isFile) { skipped++; continue }
            val manifest = runCatching { ManifestCodec.parse(JSONObject(manifestFile.readText())) }.getOrNull()
            if (manifest == null) { failed++; continue }
            val ref = manifest.ref()
            val total = manifest.totalBytes
            fun marker(state: String, done: Long, error: String? = null) {
                val record = MigrationRecord(
                    packageName = writer,
                    modelId = ref.modelId,
                    compatVersion = ref.compatVersion,
                    digest = digest,
                    state = state,
                    bytes = done,
                    totalBytes = total,
                    error = error,
                    updatedAtMillis = System.currentTimeMillis(),
                )
                runCatching {
                    store.ensureDir(LibraryLayout.MIGRATIONS_DIR)
                    store.writeText(
                        LibraryLayout.migrationFile(writer, digest),
                        JSONObject(record.toJsonMap() as Map<*, *>).toString(),
                    )
                }.onFailure {
                    android.util.Log.w("MODELSDK", "migration marker failed: ${it.message}")
                }
                onProgress?.invoke(record)
            }
            marker("running", 0L)
            if (query(ref) is PackageState.Ready) { skipped++; marker("completed", total); continue }
            val result = runCatching {
                LegacyImporter(store, context, lockGuard).import(
                    ref,
                    LegacySource.AppPrivate("${SdkContract.DEFAULT_BRAND_DIR}/${LibraryLayout.PACKAGES_DIR}/$digest"),
                    policy.deleteSourceAfterImport,
                )
            }.getOrElse { error ->
                marker("failed", 0L, error.message ?: error.javaClass.simpleName)
                failed++
                return@getOrElse null
            }
            when (result) {
                is ImportResult.Imported -> { imported++; bytes += result.bytes; marker("completed", result.bytes) }
                is ImportResult.AlreadyCurrent -> { skipped++; marker("completed", total) }
                is ImportResult.Rejected -> { failed++; marker("failed", 0L, result.error.message) }
                null -> failed++
            }
        }
        return MigrationSummary(imported, skipped, failed, bytes)
    }

    override fun cleanup(): CleanupResult = withIo {
        invalidateListCache()
        var freed = 0L
        var removedStaging = 0
        var completedDeletions = 0
        val skipped = ArrayList<String>()

        val staging = runCatching { store.list(LibraryLayout.STAGING_DIR) }.getOrDefault(emptyList())
        staging.filter { it.isDirectory }.forEach { entry ->
            val lock = lockGuard.tryExclusive(entry.name)
            if (lock == null) {
                skipped += entry.name
                return@forEach
            }
            try {
                val path = "${LibraryLayout.STAGING_DIR}/${entry.name}"
                val size = runCatching { CapabilityProbe.treeSize(store, path) }.getOrDefault(0L)
                store.deleteTree(path)
                freed += size
                removedStaging++
            } catch (error: Exception) {
                skipped += entry.name
            } finally {
                lock.close()
            }
        }

        val pending = runCatching { store.list(LibraryLayout.PACKAGES_DIR) }.getOrDefault(emptyList())
            .filter { it.isDirectory && store.exists(LibraryLayout.packageDeletePending(it.name)) }
        pending.forEach { entry ->
            val lock = lockGuard.tryExclusive(entry.name)
            if (lock == null) {
                skipped += entry.name
                return@forEach
            }
            try {
                val payload = LibraryLayout.packagePayload(entry.name)
                val size = runCatching { CapabilityProbe.treeSize(store, payload) }.getOrDefault(0L)
                finishDeletion(entry.name)
                freed += size
                completedDeletions++
            } catch (error: Exception) {
                skipped += entry.name
            } finally {
                lock.close()
            }
        }

        CleanupResult(freed, removedStaging, completedDeletions, skipped)
    }

    /** 删除的收尾步骤；[cleanup] 与 [delete] 共用，保证顺序一致（ready 先删，目录最后删）。 */
    private fun finishDeletion(digest: String) {
        if (Faults.consumeDeletionFailure()) {
            throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "注入的删除故障：留给 cleanup() 重试"))
        }
        JsonDocuments.deleteIfExists(store, LibraryLayout.packageReady(digest))
        if (store.exists(LibraryLayout.packagePayload(digest))) {
            store.deleteTree(LibraryLayout.packagePayload(digest))
        }
        JsonDocuments.deleteIfExists(store, LibraryLayout.packageManifest(digest))
        JsonDocuments.deleteIfExists(store, LibraryLayout.packageDeletePending(digest))
        if (store.exists(LibraryLayout.packageDir(digest))) {
            store.delete(LibraryLayout.packageDir(digest))
        }
        if (store.exists(LibraryLayout.stagingDir(digest))) {
            store.deleteTree(LibraryLayout.stagingDir(digest))
        }
    }

    override fun diagnose(): DiagnosticReport = try {
        diagnoseRaw()
    } catch (error: LibraryException) {
        if (error.error.code == ErrorCode.DIRECTORY_AUTH_REQUIRED) {
            DiagnosticReport(
                sdkVersion = SdkContract.SDK_VERSION,
                librarySchemaVersion = SdkContract.LIBRARY_SCHEMA_VERSION,
                status = StorageStatus.AUTH_REQUIRED,
                location = location,
                availableBytes = null,
                packages = emptyList(),
                findings = listOf(
                    DiagnosticReport.Finding(
                        DiagnosticReport.Finding.Severity.ERROR,
                        "ACCESS_LOST",
                        "共享目录授权已被撤销：重新授权后模型仍在，无需重新下载",
                    ),
                ),
            )
        } else {
            throw error
        }
    }

    private fun diagnoseRaw(): DiagnosticReport = withIo {
        val findings = ArrayList<DiagnosticReport.Finding>()
        val packages = runCatching { list() }.getOrElse { error ->
            findings += DiagnosticReport.Finding(
                DiagnosticReport.Finding.Severity.ERROR,
                ErrorCode.IO_ERROR.name,
                "列举包失败：${error.message}",
            )
            emptyList()
        }

        val pendingCleanup = store.list(LibraryLayout.PACKAGES_DIR)
            .filter { it.isDirectory && store.exists(LibraryLayout.packageDeletePending(it.name)) }
        pendingCleanup.forEach {
            findings += DiagnosticReport.Finding(
                DiagnosticReport.Finding.Severity.WARN,
                ErrorCode.CLEANUP_PENDING.name,
                "包 ${it.name} 有待完成的清理",
            )
        }

        val staging = runCatching { store.list(LibraryLayout.STAGING_DIR) }.getOrDefault(emptyList())
        if (staging.isNotEmpty()) {
            findings += DiagnosticReport.Finding(
                DiagnosticReport.Finding.Severity.INFO,
                "STAGING_PRESENT",
                "存在 ${staging.size} 个未完成的下载目录",
            )
        }
        if (store.kind == StorageKind.APP_PRIVATE) {
            findings += DiagnosticReport.Finding(
                DiagnosticReport.Finding.Severity.WARN,
                "APP_PRIVATE_ONLY",
                "当前使用 App 私有目录：其他 App 无法共享这份模型",
            )
        }
        val librarySchema = identity.optInt("schemaVersion", -1)
        if (librarySchema != SdkContract.LIBRARY_SCHEMA_VERSION) {
            findings += DiagnosticReport.Finding(
                DiagnosticReport.Finding.Severity.ERROR,
                ErrorCode.SCHEMA_UNSUPPORTED.name,
                "库格式版本 $librarySchema 与 SDK 期望的 ${SdkContract.LIBRARY_SCHEMA_VERSION} 不一致",
            )
        }

        val probe = runCatching { CapabilityProbe.capture(store, context) }.getOrNull()
        if (probe != null) {
            if (!probe.writable) {
                findings += DiagnosticReport.Finding(
                    DiagnosticReport.Finding.Severity.ERROR,
                    "PROBE_NOT_WRITABLE",
                    "目录当前不可写：下载与提交都会失败",
                )
            }
            if (!probe.seekable) {
                findings += DiagnosticReport.Finding(
                    DiagnosticReport.Finding.Severity.ERROR,
                    "PROBE_NOT_SEEKABLE",
                    "提供方不支持随机访问：续传与锁都不可靠",
                )
            }
            if (!probe.lockSupported) {
                findings += DiagnosticReport.Finding(
                    DiagnosticReport.Finding.Severity.WARN,
                    "PROBE_NO_LOCK",
                    "目录不支持文件锁：多 App 并发只能靠上层退避，可能重复下载",
                )
            }
        }

        val sharedBytes = packages.filterIsInstance<PackageState.Ready>().sumOf { it.bytes }
        val cacheBytes = runCatching { ModelCache(store, context).totalBytes() }.getOrDefault(0L)
        if (cacheBytes > 0) {
            findings += DiagnosticReport.Finding(
                DiagnosticReport.Finding.Severity.INFO,
                "CACHE_PRESENT",
                "兼容缓存占用 $cacheBytes 字节（共享库 $sharedBytes 字节）；关掉缓存可释放这部分空间",
            )
        }

        DiagnosticReport(
            sdkVersion = SdkContract.SDK_VERSION,
            librarySchemaVersion = librarySchema,
            status = status,
            location = location,
            availableBytes = runCatching { store.availableBytes() }.getOrNull(),
            packages = packages,
            findings = findings,
            taskStates = packages.map { it.toTaskState() },
            probe = probe,
            sharedBytes = sharedBytes,
            cacheBytes = cacheBytes,
        )
    }

    override fun policy(): ModelPolicy? = runCatching {
        val json = JsonDocuments.read(store, LibraryLayout.POLICY_JSON) ?: return null
        val version = json.optInt("schemaVersion", 1)
        if (version > SdkContract.LIBRARY_SCHEMA_VERSION) {
            throw LibraryException(
                LibraryError.of(
                    ErrorCode.SCHEMA_UNSUPPORTED,
                    "策略文件版本 $version 高于支持的 ${SdkContract.LIBRARY_SCHEMA_VERSION}",
                ),
            )
        }
        PolicyCodec.parse(json)
    }.getOrElse { error ->
        if (error is LibraryException && error.error.code == ErrorCode.SCHEMA_UNSUPPORTED) throw error
        null
    }

    override fun savePolicy(policy: ModelPolicy): Boolean = withIo {
        val stamped = policy.copy(
            updatedAtMillis = System.currentTimeMillis(),
            updatedBy = context.packageName,
        )
        val lock = lockGuard.exclusiveOrBusy(LibraryLayout.LIBRARY_JSON.removeSuffix(".json"))
        lock.use {
            JsonDocuments.writeAtomic(store, LibraryLayout.POLICY_JSON, PolicyCodec.toJson(stamped))
        }
        true
    }

    override fun close() {
        runCatching { store.close() }
    }

    // ---- 读取辅助 ----

    override fun details(ref: ModelRef): PackageDetails? = withIo {
        val digest = ref.packageDigest
        val manifest = readManifestOrNull(digest)
        val ready = readReadyOrNull(digest)
        val staging = LibraryLayout.stagingDir(digest)
        val stagingBytes = if (store.exists(staging)) {
            runCatching { CapabilityProbe.treeSize(store, staging) }.getOrDefault(0L)
        } else {
            0L
        }
        val state = query(ref)
        PackageDetails(
            ref = ref,
            state = state,
            taskState = state.toTaskState(),
            manifest = manifest,
            readyAtMillis = ready?.optLong("publishedAtMillis", 0L)?.takeIf { it > 0 },
            verifiedAtMillis = ready?.optLong("verifiedAtMillis", 0L)?.takeIf { it > 0 },
            filesFingerprint = ready?.optString("filesFingerprint")?.takeIf { it.isNotEmpty() && it != "null" },
            stagingBytes = stagingBytes,
            totalBytes = manifest?.totalBytes,
        )
    }

    override fun progresses(): List<TransferProgress> = withIo {
        store.list(LibraryLayout.STAGING_DIR)
            .filter { it.isDirectory }
            .mapNotNull { entry ->
                val digest = entry.name
                runCatching { DownloadCheckpoint.read(store, digest) }.getOrNull()?.let { checkpoint ->
                    TransferProgress(
                        ref = checkpoint.ref,
                        bytesWritten = checkpoint.completedBytes + checkpoint.currentFileBytes,
                        totalBytes = checkpoint.totalBytes,
                        updatedAtMillis = checkpoint.updatedAtMillis,
                    )
                }
            }
            .sortedByDescending { it.updatedAtMillis }
    }

    private fun readManifestOrNull(digest: String): PackageManifest? {
        val json = runCatching { JsonDocuments.read(store, LibraryLayout.packageManifest(digest)) }.getOrNull()
            ?: return null
        return try {
            ManifestCodec.parse(json)
        } catch (error: Exception) {
            null
        }
    }

    private fun readReadyOrNull(digest: String): JSONObject? =
        runCatching { JsonDocuments.read(store, LibraryLayout.packageReady(digest)) }.getOrNull()

    private fun readContentId(ready: JSONObject?): String? =
        ready?.optString("contentId")?.takeIf { it.isNotEmpty() }

    private fun readCheckpointOrNull(digest: String): DownloadCheckpoint? =
        runCatching { DownloadCheckpoint.read(store, digest) }.getOrNull()

    private fun <T> withIo(block: () -> T): T = try {
        block()
    } catch (error: LibraryException) {
        throw error
    } catch (error: SecurityException) {
        throw LibraryException(
            LibraryError.of(ErrorCode.DIRECTORY_AUTH_REQUIRED, "共享目录授权已被撤销或失效", error),
        )
    } catch (error: Exception) {
        throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "库操作失败：${error.message}", error))
    }

    private class Handle(
        private val store: PathStore,
        override val ref: ModelRef,
        override val entry: String,
        file: ModelFile,
        private val path: String,
        pfd: android.os.ParcelFileDescriptor?,
        private val lock: LockHandle,
        private val realPath: String? = null,
    ) : ModelHandle {
        override val sizeBytes: Long = file.size
        override val sha256: String = file.sha256
        private val realInput: java.io.FileInputStream? =
            realPath?.let { runCatching { java.io.FileInputStream(it) }.getOrNull() }
        override val fileDescriptor: FileDescriptor =
            realInput?.fd ?: pfd?.fileDescriptor ?: throw LibraryException(
                LibraryError.of(ErrorCode.IO_ERROR, "句柄没有可用的文件描述符"),
            )
        private val descriptor: android.os.ParcelFileDescriptor? = pfd
        private val nativeDescriptors = mutableListOf<android.os.ParcelFileDescriptor>()
        private var closed = false

        override fun nativeFd(): Int {
            check(!closed) { "句柄已关闭" }
            realInput?.let { input ->
                val dup = android.os.ParcelFileDescriptor.dup(input.fd)
                synchronized(nativeDescriptors) { nativeDescriptors.add(dup) }
                return dup.fd
            }
            // 新开一个只读描述符：dup() 会共享文件偏移，而原生 loader 需要「从头读」，
            // 所以要的是独立打开描述，不是同一描述的复制。
            val pfd = store.openFileDescriptor(path, "r")
            android.system.Os.lseek(pfd.fileDescriptor, 0L, android.system.OsConstants.SEEK_SET)
            synchronized(nativeDescriptors) { nativeDescriptors.add(pfd) }
            return pfd.fd
        }

        override fun nativeStream(): java.io.InputStream = realInput ?: store.openInput(path)

        override fun nativePath(): String {
            check(!closed) { "句柄已关闭" }
            realPath?.let { return it }
            val fd = nativeFd()
            val resolved = "/proc/self/fd/$fd"
            // 有些提供方（SAF/FUSE）不允许应用重开自己的 /proc/self/fd，
            // 与其把「打不开的路径」交给原生 loader，不如在这里明确失败并指向 nativeFd()。
            try {
                val probe = android.system.Os.open(resolved, android.system.OsConstants.O_RDONLY, 0)
                android.system.Os.close(probe)
            } catch (error: Exception) {
                throw LibraryException(
                    LibraryError.of(
                        ErrorCode.IO_ERROR,
                        "该存储不允许重开 /proc/self/fd（${error.message}），请改用 nativeFd()",
                        error,
                    ),
                )
            }
            return resolved
        }

        override fun close() {
            if (closed) return
            closed = true
            synchronized(nativeDescriptors) {
                nativeDescriptors.forEach { runCatching { it.close() } }
                nativeDescriptors.clear()
            }
            runCatching { realInput?.close() }
            runCatching { descriptor?.close() }
            lock.close()
        }
    }

    private companion object {
        const val OBSERVE_INTERVAL_MILLIS = 500L
    }
    override fun telemetry(): List<TelemetryEvent> = recorder.read()

    override fun configureTelemetry(policy: TelemetryPolicy): Boolean {
        recorder.update(policy)
        return recorder.policy().enabled == policy.enabled
    }

    override fun clearTelemetry(): Boolean = recorder.clear()
}

/** 包级锁：把「文件不存在时先创建」的竞态收敛到一处。 */
internal class LockFiles(private val store: PathStore) {

    fun tryExclusive(digest: String): LockHandle? = lockFileFor(digest).tryExclusive()

    fun exclusiveOrBusy(digest: String): LockHandle = lockFileFor(digest).exclusiveOrBusy()

    /**
     * 共享读锁。同一进程内按引用计数复用同一把底层锁：两个 `openModel` 句柄不会互相打架，
     * 最后一个关闭时才真正释放（见 [SharedLockRegistry]）。
     */
    fun tryShared(digest: String): LockHandle? {
        val lockFile = lockFileFor(digest)
        return SharedLockRegistry.acquire(lockFile.sharedKey()) { lockFile.tryShared() }
    }

    fun sharedOrBusy(digest: String): LockHandle = tryShared(digest)
        ?: throw LibraryException(LibraryError.of(ErrorCode.BUSY, "包正在被写入或删除"))

    private fun lockFileFor(digest: String): LockFile {
        val path = LibraryLayout.lockFile(digest)
        if (!store.exists(path)) {
            try {
                store.createFile(path)
            } catch (error: LibraryException) {
                // 另一进程刚好创建成功：以「文件已存在」为准继续，不把竞态当失败
                if (!store.exists(path)) throw error
            }
        }
        return LockFile(store, path)
    }
}

/** 清单 JSON ↔ 领域对象。 */
internal object ManifestCodec {

    fun parse(json: JSONObject): PackageManifest {
        val filesJson = json.optJSONArray("files") ?: JSONArray()
        val files = ArrayList<ModelFile>(filesJson.length())
        for (index in 0 until filesJson.length()) {
            val item = filesJson.getJSONObject(index)
            val urls = item.optJSONArray("urls")?.let { array ->
                (0 until array.length()).mapNotNull { index -> array.optString(index).takeIf { it.isNotBlank() } }
            } ?: emptyList()
            files += ModelFile(
                path = item.getString("path"),
                size = item.getLong("size"),
                sha256 = item.getString("sha256"),
                url = item.optString("url").takeIf { it.isNotBlank() },
                urls = urls,
            )
        }
        val engineJson = json.optJSONObject("engine")
        val engine = engineJson?.let {
            com.modelshelf.core.EngineInfo(
                name = it.getString("name"),
                version = it.getString("version"),
                requiredAbis = buildList {
                    val abis = it.optJSONArray("requiredAbis") ?: JSONArray()
                    for (index in 0 until abis.length()) add(abis.getString(index))
                },
            )
        }
        return PackageManifest(
            modelId = json.getString("modelId"),
            compatVersion = json.getInt("compatVersion"),
            entry = json.getString("entry"),
            files = files,
            engine = engine,
            schemaVersion = json.optInt("schemaVersion", SdkContract.PACKAGE_SCHEMA_VERSION),
        )
    }

    fun toJson(manifest: PackageManifest, contentId: String): JSONObject {
        val files = JSONArray()
        manifest.files.sortedBy { it.path }.forEach { file ->
            val item = JSONObject()
                .put("path", file.path)
                .put("size", file.size)
                .put("sha256", file.sha256)
            if (file.urls.isNotEmpty()) item.put("urls", JSONArray(file.urls))
            else file.url?.let { item.put("url", it) }
            files.put(item)
        }
        val json = JSONObject()
            .put("schemaVersion", manifest.schemaVersion)
            .put("modelId", manifest.modelId)
            .put("compatVersion", manifest.compatVersion)
            .put("entry", manifest.entry)
            .put("contentId", contentId)
            .put("totalBytes", manifest.totalBytes)
            .put("files", files)
        manifest.engine?.let { engine ->
            json.put(
                "engine",
                JSONObject()
                    .put("name", engine.name)
                    .put("version", engine.version)
                    .put("requiredAbis", JSONArray(engine.requiredAbis)),
            )
        }
        return json
    }
}
