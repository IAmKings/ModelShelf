package com.modelshelf.sdk.internal

import android.content.Context
import com.modelshelf.core.CacheEntry
import com.modelshelf.core.CachePlan
import com.modelshelf.core.CachePolicy
import com.modelshelf.core.CacheResult
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.FilesFingerprint
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.ModelRef
import com.modelshelf.core.PackageManifest
import com.modelshelf.sdk.internal.store.PathStore
import org.json.JSONObject
import java.io.File

/**
 * 兼容缓存：把已发布包复制到本 App 私有目录，给「只认文件路径」的引擎用。
 *
 * 缓存是**按 App** 的：每个 App 各自决定开不开，互不影响共享库里的那一份。
 * 默认关闭，打开后也受 [CachePolicy.maxBytes] 与 TTL 约束。
 */
internal class ModelCache(
    private val store: PathStore,
    private val context: Context,
) {

    fun root(): File = File(context.filesDir, ROOT)

    fun ensure(ref: ModelRef, manifest: PackageManifest, policy: CachePolicy): CacheResult {
        if (!policy.enabled) return CacheResult.Disabled
        return try {
            val dir = File(root(), ref.packageDigest)
            val complete = File(dir, COMPLETE)
            val state = File(dir, STATE)
            val existingState = if (state.isFile) runCatching { JSONObject(state.readText()) }.getOrNull() else null
            val reusable = complete.isFile && existingState != null &&
                existingState.optString("contentId") == ref.packageDigest &&
                policy.isFresh(existingState.optLong("lastUsedAtMillis", 0L), System.currentTimeMillis()) &&
                manifest.files.all { payloadOf(dir, it.path).length() == it.size }
            if (reusable) {
                touch(state)
                return CacheResult.Ready(dir.absolutePath, manifest.totalBytes, reused = true)
            }

            dir.deleteRecursively()
            val payload = File(dir, PAYLOAD).apply { mkdirs() }
            manifest.files.forEach { file ->
                val source = File(storePath(file.path))
                val target = File(payload, file.path)
                target.parentFile?.mkdirs()
                store.openInput(LibraryLayout.packageEntry(ref.packageDigest, file.path)).use { input ->
                    target.outputStream().use { output -> input.copyTo(output, 128 * 1024) }
                }
                if (target.length() != file.size) {
                    throw IllegalStateException("缓存复制后大小不符：${file.path}")
                }
            }
            val stamps = manifest.files.associate { it.path to File(payload, it.path).lastModified() }
            val stateJson = JSONObject()
                .put("schemaVersion", 1)
                .put("contentId", ref.packageDigest)
                .put("bytes", manifest.totalBytes)
                .put("files", manifest.files.size)
                .put("lastUsedAtMillis", System.currentTimeMillis())
            FilesFingerprint.ofFiles(manifest.files, stamps)?.let { stateJson.put("filesFingerprint", it) }
            state.writeText(stateJson.toString())
            complete.writeText("1")
            evictOthers(ref.packageDigest, policy)
            CacheResult.Ready(dir.absolutePath, manifest.totalBytes, reused = false)
        } catch (error: Exception) {
            CacheResult.Failed(LibraryError.of(ErrorCode.IO_ERROR, "写缓存失败：${error.message}", error))
        }
    }


    /** 指定子集是否已有完整、大小一致的副本。 */
    fun isReady(ref: ModelRef, files: List<com.modelshelf.core.ModelFile>): Boolean {
        val dir = File(root(), ref.packageDigest)
        if (!File(dir, COMPLETE).isFile) return false
        val state = runCatching { JSONObject(File(dir, STATE).readText()) }.getOrNull() ?: return false
        if (state.optString("contentId") != ref.packageDigest) return false
        if (state.optString("subset") != subsetKey(files)) return false
        return files.all { payloadOf(dir, it.path).length() == it.size }
    }

    /**
     * 只复制调用方需要的文件子集，用于「引擎只吃绝对路径」的场景。
     * [policy] 的 maxBytes 仍生效：复制前先按 LRU 淘汰其它条目。
     */
    fun ensureSubset(
        ref: ModelRef,
        files: List<com.modelshelf.core.ModelFile>,
        policy: CachePolicy,
        onProgress: ((Long, Long) -> Unit)? = null,
    ): CacheResult {
        if (!policy.enabled) return CacheResult.Disabled
        val total = files.sumOf { it.size }
        return try {
            val dir = File(root(), ref.packageDigest)
            val state = File(dir, STATE)
            val complete = File(dir, COMPLETE)
            if (isReady(ref, files)) {
                touch(state)
                return CacheResult.Ready(dir.absolutePath, total, reused = true)
            }
            evictOthers(ref.packageDigest, policy)
            dir.deleteRecursively()
            val payload = File(dir, PAYLOAD).apply { mkdirs() }
            var copied = 0L
            files.forEach { file ->
                val target = File(payload, file.path)
                target.parentFile?.mkdirs()
                store.openInput(LibraryLayout.packageEntry(ref.packageDigest, file.path)).use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(128 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            copied += read
                            onProgress?.invoke(copied, total)
                        }
                    }
                }
                if (target.length() != file.size) {
                    throw IllegalStateException("缓存复制后大小不符：${file.path}")
                }
            }
            val stateJson = JSONObject()
                .put("schemaVersion", 1)
                .put("contentId", ref.packageDigest)
                .put("subset", subsetKey(files))
                .put("bytes", total)
                .put("files", files.size)
                .put("lastUsedAtMillis", System.currentTimeMillis())
            state.writeText(stateJson.toString())
            complete.writeText("1")
            CacheResult.Ready(dir.absolutePath, total, reused = false)
        } catch (error: Exception) {
            CacheResult.Failed(LibraryError.of(ErrorCode.IO_ERROR, "写缓存失败：${error.message}", error))
        }
    }

    private fun subsetKey(files: List<com.modelshelf.core.ModelFile>): String =
        files.map { it.path }.sorted().joinToString("|")

    /** 清掉不再对应任何已发布包的缓存条目（包被删后调用）。 */
    fun purgeOrphans(liveDigests: Set<String>): Long {
        var freed = 0L
        root().listFiles()?.forEach { dir ->
            if (dir.name !in liveDigests) {
                freed += dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                dir.deleteRecursively()
            }
        }
        return freed
    }

    fun totalBytes(): Long =
        root().walkTopDown().filter { it.isFile }.sumOf { it.length() }

    private fun evictOthers(currentDigest: String, policy: CachePolicy) {
        val entries = mutableListOf<Pair<CacheEntry, File>>()
        root().listFiles()?.forEach { dir ->
            if (dir.isDirectory && dir.name != currentDigest) {
                val state = File(dir, STATE)
                if (state.isFile) {
                    val json = runCatching { JSONObject(state.readText()) }.getOrNull() ?: return@forEach
                    entries += CacheEntry(
                        packageDigest = dir.name,
                        bytes = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() },
                        lastUsedAtMillis = json.optLong("lastUsedAtMillis", 0L),
                    ) to dir
                }
            }
        }
        val victims = CachePlan.evictions(entries.map { it.first }, policy.maxBytes)
        victims.forEach { victim ->
            entries.firstOrNull { it.first.packageDigest == victim.packageDigest }?.second?.deleteRecursively()
        }
    }

    private fun payloadOf(dir: File, path: String): File = File(File(dir, PAYLOAD), path)

    private fun touch(state: File) {
        runCatching {
            val json = JSONObject(state.readText())
            json.put("lastUsedAtMillis", System.currentTimeMillis())
            state.writeText(json.toString())
        }
    }

    /** 供日志/诊断使用：缓存是否命中过由 `reused` 表达，这里只拼库内路径。 */
    private fun storePath(path: String) = path

    private companion object {
        const val ROOT = "model-cache"
        const val PAYLOAD = "payload"
        const val STATE = "state.json"
        const val COMPLETE = ".complete"
    }
}
