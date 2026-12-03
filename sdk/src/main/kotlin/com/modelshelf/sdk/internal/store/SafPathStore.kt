package com.modelshelf.sdk.internal.store

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.StatFs
import android.provider.DocumentsContract
import com.modelshelf.core.AllFilesPath
import com.modelshelf.core.LibraryError
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.LibraryException
import com.modelshelf.core.Sha256
import com.modelshelf.core.StorageKind
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * SAF 树存储实现。
 *
 * 刻意不假设 documentId 的格式（`primary:Documents/...` 只是 AOSP 外部存储提供方的约定），
 * 一律从 tree 的根 docId 开始按 display name 逐级查找。这样在同一套代码下，
 * 本地存储、云盘、第三方文件管理器（A15）走的是同一条路径。
 */
class SafPathStore(
    context: Context,
    private val treeUri: Uri,
    /** 仅在调用方显式开启且已拿到 MANAGE_EXTERNAL_STORAGE 时才为 true（P4）。 */
    private val allowAllFilesPath: Boolean = false,
) : PathStore {

    private val resolver: ContentResolver = context.contentResolver
    private val rootDocId: String = DocumentsContract.getTreeDocumentId(treeUri)

    /** 相对路径 → docId。命中率极高（每次操作都要先定位父目录），失效时回退重新遍历。 */
    private val dirIdCache = HashMap<String, String>()

    override val kind: StorageKind = StorageKind.SHARED_TREE

    override val displayName: String = runCatching {
        treeUri.pathSegments.lastOrNull()?.substringAfterLast("%2F")?.substringAfterLast('/')
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: "共享目录"

    override val opaqueRootId: String = Sha256.ofUtf8("saf:$treeUri").take(16)

    override fun list(dir: String): List<PathStore.Entry> {
        val dirId = resolveDirId(dir) ?: return emptyList()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, dirId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
        val result = ArrayList<PathStore.Entry>()
        queryOrNull(childrenUri, projection)?.use { cursor ->
            while (cursor.moveToNext()) {
                val mime = cursor.getString(2)
                result += PathStore.Entry(
                    name = cursor.getString(1) ?: continue,
                    isDirectory = mime == DocumentsContract.Document.MIME_TYPE_DIR,
                    sizeBytes = if (cursor.isNull(3)) 0 else cursor.getLong(3),
                    lastModifiedMillis = if (cursor.isNull(4)) 0 else cursor.getLong(4),
                )
            }
        } ?: throw LibraryException(LibraryError.of(ErrorCode.DIRECTORY_UNAVAILABLE, "无法读取目录：$dir"))
        return result
    }

    /**
     * `primary:` 树的 docId → 共享存储里的真实路径（A55）。
     *
     * 只做三件事：映射、canonical 前缀校验、`canRead()` 实测。任何一步不成立就返回 null，
     * 让调用方回落到 fd/stream 或 cache——「以为能读、其实读到别的目录」比读不到更危险。
     */
    override fun realPath(path: String): String? {
        if (!allowAllFilesPath) return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) return null
        val relativeRoot = AllFilesPath.relativeRootOf(rootDocId) ?: return null
        val resolved = AllFilesPath.resolve(relativeRoot, path, Environment.getExternalStorageDirectory())
        return resolved?.absolutePath
    }

    override fun stat(path: String): PathStore.Entry? {
        if (path.isEmpty()) {
            return PathStore.Entry(displayName, isDirectory = true, sizeBytes = 0, lastModifiedMillis = 0)
        }
        val parent = path.substringBeforeLast('/', "")
        val name = path.substringAfterLast('/')
        return list(parent).firstOrNull { it.name == name }
    }

    override fun ensureDir(path: String) {
        if (path.isEmpty()) return
        var current = ""
        for (segment in path.split('/')) {
            val next = if (current.isEmpty()) segment else "$current/$segment"
            val existing = dirIdCache[next] ?: locateChild(current, segment, wantDirectory = true)
            if (existing == null) {
                val created = createDocument(current, DocumentsContract.Document.MIME_TYPE_DIR, segment)
                    ?: throw LibraryException(
                        LibraryError.of(ErrorCode.READ_ONLY_DIRECTORY, "无法创建目录：$next"),
                    )
                dirIdCache[next] = created
            } else {
                dirIdCache[next] = existing
            }
            current = next
        }
    }

    override fun createFile(path: String, replace: Boolean): PathStore.Entry {
        val parent = path.substringBeforeLast('/', "")
        val name = path.substringAfterLast('/')
        ensureDir(parent)
        val existing = locateChild(parent, name, wantDirectory = false)
        when {
            existing == null -> createDocument(parent, OCTET_STREAM, name)
                ?: throw LibraryException(LibraryError.of(ErrorCode.READ_ONLY_DIRECTORY, "无法创建文件：$path"))
            replace -> openFileDescriptor(path, "wt").use { /* 截断即完成 */ }
            else -> Unit
        }
        return stat(path) ?: throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "创建后读不到：$path"))
    }

    override fun openInput(path: String): InputStream {
        val uri = documentUri(path)
        return resolver.openInputStream(uri)
            ?: throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "无法读取：$path"))
    }

    override fun openOutput(path: String, append: Boolean): OutputStream {
        // 「以写方式打开」在 java.io 语义里意味着「不存在就创建」。
        // SAF 的 documentUri() 只认已存在的文档，所以这里必须显式补一次创建。
        if (stat(path) == null) createFile(path)
        val uri = documentUri(path)
        val mode = if (append) "wa" else "wt"
        return resolver.openOutputStream(uri, mode)
            ?: throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "无法写入：$path"))
    }

    override fun openFileDescriptor(path: String, mode: String): ParcelFileDescriptor {
        val uri = documentUri(path)
        return try {
            resolver.openFileDescriptor(uri, mode)
                ?: throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "无法打开：$path"))
        } catch (error: java.io.FileNotFoundException) {
            // 提供方可能不支持某种模式（例如只读挂载上的 "rw"）
            throw LibraryException(
                LibraryError.of(ErrorCode.READ_ONLY_DIRECTORY, "提供方拒绝以 $mode 打开 $path", error),
            )
        }
    }

    override fun readTextOrNull(path: String): String? {
        if (stat(path) == null) return null
        return try {
            openInput(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (error: IOException) {
            null
        }
    }

    override fun writeText(path: String, text: String) {
        openOutput(path, append = false).bufferedWriter(Charsets.UTF_8).use { it.write(text) }
    }

    override fun rename(path: String, newName: String): String {
        val sourceUri = documentUri(path)
        val parent = path.substringBeforeLast('/', "")
        // 目标已存在时提供方通常直接失败；先删掉目标，再用一次 "wt" 保证语义一致。
        locateChild(parent, newName, wantDirectory = null)?.let { existingId ->
            runCatching { DocumentsContract.deleteDocument(resolver, DocumentsContract.buildDocumentUriUsingTree(treeUri, existingId)) }
        }
        val renamed = try {
            DocumentsContract.renameDocument(resolver, sourceUri, newName)
        } catch (error: Exception) {
            throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "重命名失败：$path -> $newName", error))
        } ?: throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "提供方不支持重命名：$path"))

        val actual = queryDisplayName(renamed)
        if (actual != null && actual != newName) {
            throw LibraryException(
                LibraryError.of(ErrorCode.IO_ERROR, "提供方把 $newName 改名为 $actual，提交中止"),
            )
        }
        pruneCache(path)
        return if (parent.isEmpty()) newName else "$parent/$newName"
    }

    override fun delete(path: String) {
        val docUri = documentUriOrNull(path)
            ?: throw LibraryException(LibraryError.of(ErrorCode.MODEL_MISSING, "要删除的条目不存在：$path"))
        val deleted = try {
            DocumentsContract.deleteDocument(resolver, docUri)
        } catch (error: Exception) {
            throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "删除失败：$path", error))
        }
        if (!deleted) throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "删除被拒绝：$path"))
        pruneCache(path)
    }

    override fun deleteTree(path: String): Boolean {
        if (stat(path) == null) return false
        val parent = path.substringBeforeLast('/', "")
        val name = path.substringAfterLast('/')
        val dirId = locateChild(parent, name, wantDirectory = true)
        if (dirId != null) {
            // 先递归删子项：部分提供方不支持目录递归删除
            list(path).forEach { entry ->
                val child = if (path.isEmpty()) entry.name else "$path/${entry.name}"
                deleteTree(child)
            }
        }
        delete(path)
        pruneCache(path)
        return true
    }

    override fun availableBytes(): Long? = runCatching {
        val stat = StatFs(Environment.getExternalStorageDirectory().absolutePath)
        stat.availableBytes
    }.getOrNull()?.takeIf { it > 0 }

    override fun close() {
        dirIdCache.clear()
    }

    private fun documentUri(path: String): Uri =
        documentUriOrNull(path) ?: throw LibraryException(
            LibraryError.of(ErrorCode.MODEL_MISSING, "条目不存在：$path"),
        )

    private fun documentUriOrNull(path: String): Uri? {
        val parent = path.substringBeforeLast('/', "")
        val name = path.substringAfterLast('/')
        val docId = locateChild(parent, name, wantDirectory = null) ?: return null
        return DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
    }

    private fun resolveDirId(path: String): String? {
        if (path.isEmpty()) return rootDocId
        dirIdCache[path]?.let { return it }
        var currentId = rootDocId
        var currentPath = ""
        for (segment in path.split('/')) {
            val nextPath = if (currentPath.isEmpty()) segment else "$currentPath/$segment"
            val cached = dirIdCache[nextPath]
            if (cached != null) {
                currentId = cached
                currentPath = nextPath
                continue
            }
            val found = queryChild(currentId, segment, wantDirectory = true) ?: return null
            dirIdCache[nextPath] = found
            currentId = found
            currentPath = nextPath
        }
        return currentId
    }

    private fun locateChild(parentPath: String, name: String, wantDirectory: Boolean?): String? {
        val parentId = resolveDirId(parentPath) ?: return null
        return queryChild(parentId, name, wantDirectory)
    }

    /**
     * 外部（adb、别的 App、文件管理器）删掉目录后，提供方的 `isChildDocument` 会抛
     * `IllegalArgumentException: Missing file for ...`，而不是返回空。对 SDK 来说这等价于
     * 「路径不存在」，不能让一次查询炸掉整个会话（A18/A54）。
     */
    private fun queryOrNull(uri: Uri, projection: Array<String>): android.database.Cursor? = try {
        resolver.query(uri, projection, null, null, null)
    } catch (error: IllegalArgumentException) {
        null
    } catch (error: java.io.FileNotFoundException) {
        null
    }

    private fun queryChild(parentDocId: String, name: String, wantDirectory: Boolean?): String? {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
        )
        queryOrNull(childrenUri, projection)?.use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(1) != name) continue
                val isDir = cursor.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR
                if (wantDirectory != null && wantDirectory != isDir) return null
                return cursor.getString(0)
            }
        }
        return null
    }

    /**
     * 创建文档并核对最终名字。
     *
     * `createDocument` 在重名时可能静默改名（`x (1).lock`）。对锁文件与清单文件来说，
     * 静默改名等于「以为写进了同一份，其实写了两份」，必须当场发现并撤销。
     */
    private fun createDocument(parentPath: String, mimeType: String, displayName: String): String? {
        val parentId = resolveDirId(parentPath) ?: return null
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
        val created = DocumentsContract.createDocument(resolver, parentUri, mimeType, displayName) ?: return null
        val createdDocId = DocumentsContract.getDocumentId(created)
        val actualName = queryDisplayName(created)
        if (actualName != null && actualName != displayName) {
            // 撤销被改名的产物，让上层看到明确失败而不是两个同名实体
            runCatching { DocumentsContract.deleteDocument(resolver, created) }
            throw LibraryException(
                LibraryError.of(ErrorCode.IO_ERROR, "提供方把 $displayName 改名为 $actualName，已撤销"),
            )
        }
        return createdDocId
    }

    private fun queryDisplayName(uri: Uri): String? {
        val projection = arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        queryOrNull(uri, projection)?.use { cursor ->
            if (cursor.moveToFirst()) return cursor.getString(0)
        }
        return null
    }

    private fun pruneCache(path: String) {
        dirIdCache.keys.removeAll { it == path || it.startsWith("$path/") }
    }

    private companion object {
        const val OCTET_STREAM = "application/octet-stream"
    }
}
