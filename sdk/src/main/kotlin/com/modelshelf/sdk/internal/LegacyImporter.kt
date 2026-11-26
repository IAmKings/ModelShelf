package com.modelshelf.sdk.internal

import android.content.Context
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.ImportResult
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.FilesFingerprint
import com.modelshelf.core.ModelRef
import com.modelshelf.core.PackageManifest
import com.modelshelf.core.PackageState
import com.modelshelf.core.SdkContract
import com.modelshelf.sdk.LegacySource
import com.modelshelf.sdk.internal.store.PathStore
import com.modelshelf.sdk.internal.store.PrivatePathStore
import com.modelshelf.sdk.internal.store.SafPathStore
import org.json.JSONObject
import java.io.File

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

    fun import(
        ref: ModelRef,
        source: LegacySource,
        deleteSourceAfterImport: Boolean = false,
    ): ImportResult {
        val sourceStore: PathStore
        val privateSourceRoot: File?
        when (source) {
            is LegacySource.SharedTree -> {
                val treeUri = source.treeUri
                val granted = context.contentResolver.persistedUriPermissions.any {
                    it.uri.toString() == treeUri && it.isReadPermission
                }
                if (!granted) {
                    return ImportResult.Rejected(
                        ref,
                        LibraryError.of(ErrorCode.DIRECTORY_AUTH_REQUIRED, "导入来源缺少读授权"),
                    )
                }
                sourceStore = try {
                    SafPathStore(context, android.net.Uri.parse(treeUri))
                } catch (error: Exception) {
                    return ImportResult.Rejected(
                        ref,
                        LibraryError.of(ErrorCode.DIRECTORY_UNAVAILABLE, "导入来源不可达", error),
                    )
                }
                privateSourceRoot = null
            }
            is LegacySource.AppPrivate -> {
                val relative = source.relativePath
                if (relative.isBlank() || ".." in relative || relative.startsWith("/") || '\\' in relative) {
                    return ImportResult.Rejected(
                        ref,
                        LibraryError.of(ErrorCode.MODEL_MISSING, "私有来源路径不合法：$relative"),
                    )
                }
                val root = File(context.filesDir, relative)
                if (!root.isDirectory) {
                    return ImportResult.Rejected(
                        ref,
                        LibraryError.of(ErrorCode.MODEL_MISSING, "私有来源不存在：$relative"),
                    )
                }
                sourceStore = PrivatePathStore(root)
                privateSourceRoot = root
            }
        }

        return try {
            val located = locateManifest(sourceStore)
                ?: return ImportResult.Rejected(
                    ref,
                    LibraryError.of(ErrorCode.MODEL_MISSING, "来源目录里找不到 manifest.json"),
                )
            val manifest = located.manifest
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
                // 先整体校验来源再判断「已最新」：否则篡改过的来源会被误报为已最新
                // （A17 实测）；代价是显式导入时多读一遍来源，可接受。
                for (file in manifest.files) {
                    val sourcePath = located.rootPrefix + file.path
                    val stat = sourceStore.stat(sourcePath)
                        ?: return ImportResult.Rejected(
                            ref,
                            LibraryError.of(ErrorCode.MODEL_MISSING, "来源缺少文件：${file.path}"),
                        )
                    if (stat.sizeBytes != file.size) {
                        return ImportResult.Rejected(
                            ref,
                            LibraryError.of(ErrorCode.HASH_MISMATCH, "来源文件大小不符：${file.path}"),
                        )
                    }
                    val actual = sourceStore.openInput(sourcePath).use { DigestHelpers.sha256(it) }
                    if (actual != file.sha256) {
                        return ImportResult.Rejected(
                            ref,
                            LibraryError.of(ErrorCode.HASH_MISMATCH, "来源文件摘要不符：${file.path}"),
                        )
                    }
                }

                when (existingState(ref)) {
                    is PackageState.Ready -> return ImportResult.AlreadyCurrent(ref)
                    else -> Unit
                }

                var bytes = 0L
                store.ensureDir(LibraryLayout.stagingPayload(ref.packageDigest))
                for (file in manifest.files) {
                    val sourcePath = located.rootPrefix + file.path
                    val stat = sourceStore.stat(sourcePath)
                        ?: return ImportResult.Rejected(
                            ref,
                            LibraryError.of(ErrorCode.MODEL_MISSING, "来源缺少文件：${file.path}"),
                        )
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
                if (deleteSourceAfterImport && privateSourceRoot != null) {
                    deletePrivateSource(privateSourceRoot)
                }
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

    /** 迁移成功后删掉私有旧副本。只允许删 `filesDir` 下的目录，避免路径穿越误删。 */
    private fun deletePrivateSource(root: File) {
        val base = context.filesDir.canonicalFile
        val target = root.canonicalFile
        if (!target.path.startsWith(base.path + File.separator)) return
        target.deleteRecursively()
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
        val now = System.currentTimeMillis()
        val ready = JSONObject()
            .put("schemaVersion", SdkContract.PACKAGE_SCHEMA_VERSION)
            .put("contentId", manifest.contentId())
            .put("totalBytes", manifest.totalBytes)
            .put("publishedAtMillis", now)
            .put("verifiedAtMillis", now)
        val lastModified = LinkedHashMap<String, Long>(manifest.files.size)
        manifest.files.forEach { file ->
            store.stat(LibraryLayout.packageEntry(digest, file.path))?.let {
                lastModified[file.path] = it.lastModifiedMillis
            }
        }
        FilesFingerprint.ofFiles(manifest.files, lastModified)?.let { ready.put("filesFingerprint", it) }
        JsonDocuments.writeAtomic(store, LibraryLayout.packageReady(digest), ready)
        store.deleteTree(LibraryLayout.stagingDir(digest))
    }

    /**
     * 清单所在目录即包根（A17 约定）：文件路径一律相对清单所在目录解析。
     *
     * 旧版本可能把三个文件直接放在根，也可能放在 `model/` 下，因此先找根、再找一级目录，
     * 找到后把该前缀带回去，供后面逐个文件拼路径。
     */
    private fun locateManifest(source: PathStore): LocatedManifest? {
        fileNameCandidates().forEach { candidate ->
            val json = runCatching { JsonDocuments.read(source, candidate) }.getOrNull()
            val parsed = json?.let { runCatching { ManifestCodec.parse(it) }.getOrNull() }
            if (parsed != null) {
                return LocatedManifest(candidate.removeSuffix(LibraryLayout.MANIFEST_JSON), parsed)
            }
        }
        // 兜底：在根下找任意一层里的 manifest.json（旧版本可能多包一层）
        source.list("").filter { it.isDirectory }.forEach { dir ->
            val candidate = "${dir.name}/${LibraryLayout.MANIFEST_JSON}"
            val json = runCatching { JsonDocuments.read(source, candidate) }.getOrNull()
            val parsed = json?.let { runCatching { ManifestCodec.parse(it) }.getOrNull() }
            if (parsed != null) return LocatedManifest("${dir.name}/", parsed)
        }
        return null
    }

    private fun fileNameCandidates(): List<String> = listOf(
        LibraryLayout.MANIFEST_JSON,
        "$PAYLOAD_PARENT/${LibraryLayout.MANIFEST_JSON}",
    )

    private data class LocatedManifest(val rootPrefix: String, val manifest: PackageManifest)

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
