package com.modelshelf.sdk.internal

import com.modelshelf.core.ErrorCode
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.ModelRef
import com.modelshelf.core.SdkContract
import com.modelshelf.sdk.internal.store.PathStore
import org.json.JSONObject

/**
 * 下载检查点。**双槽写入**：每次提交交替写 `download.json` 与 `download.json.bak`，
 * 读取时取 generation 较大且能解析的那一份。
 *
 * 单槽的问题在 A10 里很具体：进程被杀时正在写的 JSON 可能只有半个，
 * 恢复时既不能当有效检查点（会从错误位置续传），也不该丢掉全部进度（等于重下 440MB）。
 */
internal data class DownloadCheckpoint(
    val ref: ModelRef,
    val totalBytes: Long,
    val completedFiles: Int,
    val currentFile: String?,
    val currentFileBytes: Long,
    val etag: String?,
    val updatedAtMillis: Long,
    val generation: Long,
    /** 已完成文件的字节合计；跨进程看进度时不必再读清单。 */
    val completedBytes: Long = 0L,
) {

    /**
     * 当前文件已写入的字节数。已完成文件只记个数，不回收各自大小——
     * 需要总量时由调用方用清单重算（见 TransferEngine.completedBytes）。
     */
    val bytesWritten: Long
        get() = currentFileBytes

    fun toJson(): JSONObject = JSONObject()
        .put("schemaVersion", SdkContract.DOWNLOAD_SCHEMA_VERSION)
        .put("modelId", ref.modelId)
        .put("compatVersion", ref.compatVersion)
        .put("packageDigest", ref.packageDigest)
        .put("totalBytes", totalBytes)
        .put("completedFiles", completedFiles)
        .put("currentFile", currentFile ?: JSONObject.NULL)
        .put("currentFileBytes", currentFileBytes)
        .put("etag", etag ?: JSONObject.NULL)
        .put("updatedAtMillis", updatedAtMillis)
        .put("generation", generation)
        .put("completedBytes", completedBytes)

    fun write(store: PathStore) {
        val primary = LibraryLayout.stagingDownload(ref.packageDigest)
        val secondary = primary + BACKUP_SUFFIX
        // 交替写入：偶数代写主槽，奇数代写备槽，保证任一时刻至少一份完整可读
        val target = if (generation % 2 == 0L) primary else secondary
        val other = if (generation % 2 == 0L) secondary else primary
        JsonDocuments.writeAtomic(store, target, toJson())
        // 清掉另一份里更老的代，避免恢复时被旧槽误导
        runCatching {
            val stale = JsonDocuments.read(store, other) ?: return@runCatching
            if (stale.optLong("generation", -1) < generation) {
                JsonDocuments.deleteIfExists(store, other)
            }
        }
    }

    companion object {
        const val BACKUP_SUFFIX: String = ".bak"

        fun read(store: PathStore, digest: String): DownloadCheckpoint? {
            val primary = LibraryLayout.stagingDownload(digest)
            val secondary = primary + BACKUP_SUFFIX
            val candidates = listOfNotNull(
                runCatching { JsonDocuments.read(store, primary) }.getOrNull(),
                runCatching { JsonDocuments.read(store, secondary) }.getOrNull(),
            )
            return candidates
                .mapNotNull { json -> runCatching { parse(json) }.getOrNull() }
                .maxByOrNull { it.generation }
        }

        private fun parse(json: JSONObject): DownloadCheckpoint {
            val digest = json.getString("packageDigest")
            val ref = ModelRef(
                modelId = json.getString("modelId"),
                compatVersion = json.getInt("compatVersion"),
                packageDigest = digest,
            )
            return DownloadCheckpoint(
                ref = ref,
                totalBytes = json.getLong("totalBytes"),
                completedFiles = json.optInt("completedFiles", 0),
                currentFile = json.optString("currentFile").takeIf { it.isNotEmpty() && it != "null" },
                currentFileBytes = json.optLong("currentFileBytes", 0),
                etag = json.optString("etag").takeIf { it.isNotEmpty() && it != "null" },
                updatedAtMillis = json.optLong("updatedAtMillis", 0),
                generation = json.optLong("generation", 0),
                completedBytes = json.optLong("completedBytes", 0),
            )
        }
    }
}

/** 传输层对外的稳定异常：内部一律转成 [LibraryException]。 */
internal fun transferError(code: ErrorCode, message: String, cause: Throwable? = null): LibraryException =
    LibraryException(LibraryError.of(code, message, cause))
