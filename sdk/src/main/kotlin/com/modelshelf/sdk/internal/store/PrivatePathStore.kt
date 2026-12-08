package com.modelshelf.sdk.internal.store

import android.os.ParcelFileDescriptor
import com.modelshelf.core.Sha256
import com.modelshelf.core.StorageKind
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

/** App 私有目录实现：与 SAF 版共享同一套路径语义，便于把私有路径当作对照组。 */
class PrivatePathStore(
    root: File,
    override val kind: StorageKind = StorageKind.APP_PRIVATE,
    override val displayName: String = "AppPrivate",
    opaqueSeed: String = "private:${root.absolutePath}",
) : PathStore {

    private val rootDir: File = root

    override val opaqueRootId: String = Sha256.ofUtf8(opaqueSeed).take(16)

    init {
        require(root.isDirectory || root.mkdirs()) { "无法创建私有库目录：$root" }
    }

    private fun resolve(path: String): File = File(rootDir, path)

    override fun list(dir: String): List<PathStore.Entry> {
        val files = resolve(dir).listFiles() ?: return emptyList()
        return files.map { file ->
            PathStore.Entry(
                name = file.name,
                isDirectory = file.isDirectory,
                sizeBytes = if (file.isDirectory) 0 else file.length(),
                lastModifiedMillis = file.lastModified(),
            )
        }
    }

    override fun stat(path: String): PathStore.Entry? {
        val file = resolve(path)
        if (!file.exists()) return null
        return PathStore.Entry(
            name = file.name,
            isDirectory = file.isDirectory,
            sizeBytes = if (file.isDirectory) 0 else file.length(),
            lastModifiedMillis = file.lastModified(),
        )
    }

    override fun ensureDir(path: String) {
        val dir = resolve(path)
        if (dir.isDirectory) return
        require(dir.mkdirs() || dir.isDirectory) { "无法创建目录：$path" }
    }

    override fun createFile(path: String, replace: Boolean): PathStore.Entry {
        val file = resolve(path)
        file.parentFile?.let { if (!it.isDirectory) require(it.mkdirs() || it.isDirectory) }
        if (!replace && file.exists()) return statOrFail(path)
        if (!file.exists()) require(file.createNewFile()) { "无法创建文件：$path" }
        return statOrFail(path)
    }

    private fun statOrFail(path: String): PathStore.Entry =
        stat(path) ?: throw com.modelshelf.core.LibraryException(
            com.modelshelf.core.LibraryError.of(
                com.modelshelf.core.ErrorCode.IO_ERROR,
                "文件刚创建就消失了：$path",
            ),
        )

    override fun openInput(path: String): InputStream = FileInputStream(resolve(path))

    override fun openOutput(path: String, append: Boolean): OutputStream = FileOutputStream(resolve(path), append)

    override fun openFileDescriptor(path: String, mode: String): ParcelFileDescriptor =
        ParcelFileDescriptor.open(resolve(path), modeToFlag(mode))

    override fun readTextOrNull(path: String): String? {
        val file = resolve(path)
        if (!file.isFile) return null
        return file.readText()
    }

    override fun writeText(path: String, text: String) {
        val file = resolve(path)
        file.parentFile?.let { if (!it.isDirectory) require(it.mkdirs() || it.isDirectory) }
        file.writeText(text)
    }

    override fun rename(path: String, newName: String): String {
        val source = resolve(path)
        val target = File(source.parentFile, newName)
        if (target.exists()) require(target.delete()) { "重命名前无法覆盖目标：$newName" }
        require(source.renameTo(target)) { "重命名失败：$path -> $newName" }
        val parent = path.substringBeforeLast('/', "")
        return if (parent.isEmpty()) newName else "$parent/$newName"
    }

    override fun delete(path: String) {
        val file = resolve(path)
        if (file.exists() && !file.delete()) throw java.io.IOException("无法删除：$path")
    }

    override fun deleteTree(path: String): Boolean {
        val file = resolve(path)
        if (!file.exists()) return false
        return file.deleteRecursively()
    }

    override fun realPath(path: String): String = File(rootDir, path).absolutePath

    override fun availableBytes(): Long? = rootDir.usableSpace.takeIf { it > 0 }

    override fun close() = Unit

    private fun modeToFlag(mode: String): Int = when (mode) {
        "r" -> ParcelFileDescriptor.MODE_READ_ONLY
        "w", "wt" -> ParcelFileDescriptor.MODE_WRITE_ONLY or ParcelFileDescriptor.MODE_CREATE or
            ParcelFileDescriptor.MODE_TRUNCATE
        "rw" -> ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE
        "rwt" -> ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE or
            ParcelFileDescriptor.MODE_TRUNCATE
        else -> throw IllegalArgumentException("未知打开模式：$mode")
    }
}
