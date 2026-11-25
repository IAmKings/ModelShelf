package com.modelshelf.sdk.internal

import android.content.Context
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.ImportResult
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.ModelFile
import com.modelshelf.core.ModelRef
import com.modelshelf.core.PackageManifest
import com.modelshelf.core.PackageState
import com.modelshelf.core.SdkContract
import com.modelshelf.sdk.LegacySource
import com.modelshelf.sdk.internal.store.PathStore
import com.modelshelf.sdk.internal.store.SafPathStore
import org.json.JSONObject

/**
 * 旧版本私有目录导入。
 *
 * 三态（A17）：目标已是最新 → `AlreadyCurrent`（一字节不写）；来源完整 → `Imported`；
 * 来源不符 → `Rejected`，且**源目录不留下任何改动**（A18 要求无关文件不动）。
 *
 * 导入走与下载相同的提交序列：staging → 校验 → manifest → ready.json 最后写。
 */
internal class LegacyImporter(
    private val store: PathStore,
    private val context: Context,
    private val locks: LockFiles,
) {

    fun import(ref: ModelRef, source: LegacySource): ImportResult {
        val treeUri = source.treeUri
            ?: return ImportResult.Rejected(ref, LibraryError.of(ErrorCode.MODEL_MISSING, "未指定导入来源"))
        val granted = context.contentResolver.persistedUriPermissions.any {
            it.uri.toString() == treeUri && it.isReadPermission
        }
        if (!granted) {
            return ImportResult.Rejected(ref, LibraryError.of(ErrorCode.DIRECTORY_AUTH_REQUIRED, "导入来源缺少读授权"))
        }

        val sourceStore = try {
            SafPathStore(context, android.net.Uri.parse(treeUri))
        } catch (error: Exception) {
            return ImportResult.Rejected(ref, LibraryError.of(ErrorCode.DIRECTORY_UNAVAILABLE, "导入来源不可达", error))
        }

        return try {
            val manifest = locateManifest(sourceStore)
                ?: return ImportResult.Rejected(
                    ref,
                    LibraryError.of(ErrorCode.MODEL_MISSING, "来源目录里找不到 manifest.json"),
                )
            val contentId = manifest.contentId()
            if (contentId != ref.packageDigest) {
                return ImportResult.Rejected(
                    ref,
                    LibraryError.of(
                        ErrorCode.HASH_MISMATCH,
                        "来源内容标识 $contentId 与期望 ${ref.packageDigest} 不符",
                    ),
                )
            }

            val exclusive = locks.tryExclusive(ref.packageDigest)
                ?: return ImportResult.Rejected(ref, LibraryError.of(ErrorCode.BUSY, "包正在被写入或删除"))
            try {
                when (val existing = existingState(ref)) {
                    is PackageState.Ready -> return ImportResult.AlreadyCurrent(ref)
                    else -> Unit
                }

                var bytes = 0L
                store.ensureDir(LibraryLayout.stagingPayload(ref.packageDigest))
                for (file in manifest.files) {
                    val sourcePath = sourcePathFor(manifest, file)
                    val stat = sourceStore.stat(sourcePath)
                        ?: return ImportResult.Rejected(
                            ref,
                            LibraryError.of(ErrorCode.MODEL_MISSING, "来源缺少文件：${file.path}"),
                        )
                    if (stat.sizeBytes != file.size) {
                        return ImportResult.Rejected(
                            ref,
                            LibraryError.of(
                                ErrorCode.HASH_MISMATCH,
                                "来源文件大小不符：${file.path}",
                            ),
                        )
                    }
                    val actual = sourceStore.openInput(sourcePath).use { DigestHelpers.sha256(it) }
                    if (actual != file.sha256) {
                        return ImportResult.Rejected(
                            ref,
                            LibraryError.of(ErrorCode.HASH_MISMATCH, "来源文件摘要不符：${file.path}"),
                        )
                    }
                    val target = LibraryLayout.stagingEntry(ref.packageDigest, file.path)
                    store.ensureDir(target.substringBeforeLast('/'))
                    if (!store.exists(target)) store.createFile(target)
                    sourceStore.openInput(sourcePath).use { input ->
                        store.openOutput(target, append = false).use { output ->
                            input.copyTo(output, 128 * 1024)
                        }
                    }
                    bytes += stat.sizeBytes
                }

                commit(ref, manifest)
                ImportResult.Imported(ref, bytes)
            } finally {
                exclusive.close()
            }
        } catch (error: LibraryException) {
            ImportResult.Rejected(ref, error.error)
        } catch (error: Exception) {
            ImportResult.Rejected(ref, LibraryError.of(ErrorCode.IO_ERROR, "导入失败：${error.message}", error))
        } finally {
            runCatching { sourceStore.close() }
        }
    }

    private fun commit(ref: ModelRef, manifest: PackageManifest) {
        val digest = ref.packageDigest
        val packageDir = LibraryLayout.packageDir(digest)
        if (store.exists(packageDir) && store.list(packageDir).isNotEmpty()) {
            store.deleteTree(packageDir)
        }
        store.ensureDir(LibraryLayout.packagePayload(digest))
        manifest.files.forEach { file ->
            val from = LibraryLayout.stagingEntry(digest, file.path)
            val to = LibraryLayout.packageEntry(digest, file.path)
            store.ensureDir(to.substringBeforeLast('/'))
            store.openInput(from).use { input ->
                store.openOutput(to, append = false).use { output -> input.copyTo(output, 128 * 1024) }
            }
        }
        JsonDocuments.writeAtomic(
            store,
            LibraryLayout.packageManifest(digest),
            ManifestCodec.toJson(manifest, manifest.contentId()),
        )
        val ready = JSONObject()
            .put("schemaVersion", SdkContract.PACKAGE_SCHEMA_VERSION)
            .put("contentId", manifest.contentId())
            .put("totalBytes", manifest.totalBytes)
            .put("publishedAtMillis", System.currentTimeMillis())
        JsonDocuments.writeAtomic(store, LibraryLayout.packageReady(digest), ready)
        store.deleteTree(LibraryLayout.stagingDir(digest))
    }

    /** 来源可能是「包目录本身」或「包目录的父目录」，两处各找一次。 */
    private fun locateManifest(source: PathStore): PackageManifest? {
        val candidates = listOf(
            LibraryLayout.MANIFEST_JSON,
            "$PAYLOAD_PARENT/${LibraryLayout.MANIFEST_JSON}",
        )
        for (candidate in candidates) {
            val json = runCatching { JsonDocuments.read(source, candidate) }.getOrNull() ?: continue
            return runCatching { ManifestCodec.parse(json) }.getOrNull()
        }
        // 兜底：在根下找任意一层里的 manifest.json
        source.list("").filter { it.isDirectory }.forEach { dir ->
            val json = runCatching {
                JsonDocuments.read(source, "${dir.name}/${LibraryLayout.MANIFEST_JSON}")
            }.getOrNull()
            if (json != null) {
                return runCatching { ManifestCodec.parse(json) }.getOrNull()
            }
        }
        return null
    }

    /** 来源里文件的实际相对路径：清单在根目录时就是 file.path，在 payload 同级时带前缀。 */
    private fun sourcePathFor(manifest: PackageManifest, file: ModelFile): String = file.path

    private fun existingState(ref: ModelRef): PackageState {
        val digest = ref.packageDigest
        val ready = store.exists(LibraryLayout.packageReady(digest))
        val manifest = runCatching {
            JsonDocuments.read(store, LibraryLayout.packageManifest(digest))?.let { ManifestCodec.parse(it) }
        }.getOrNull()
        return if (ready && manifest?.contentId() == digest) {
            PackageState.Ready(ref, manifest.totalBytes, 0)
        } else {
            PackageState.Missing(ref)
        }
    }

    private companion object {
        const val PAYLOAD_PARENT = "model"
    }
}
