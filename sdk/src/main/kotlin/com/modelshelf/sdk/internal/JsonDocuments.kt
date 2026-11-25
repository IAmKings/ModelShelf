package com.modelshelf.sdk.internal

import com.modelshelf.core.ErrorCode
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import com.modelshelf.sdk.internal.store.PathStore
import org.json.JSONException
import org.json.JSONObject
import java.io.FileOutputStream

/** 库内 JSON 文档的读写。写一律「临时文件 + 重命名」，避免半截文件被读成有效文档。 */
internal object JsonDocuments {

    const val TMP_SUFFIX: String = ".tmp"

    fun read(store: PathStore, path: String): JSONObject? {
        val text = store.readTextOrNull(path) ?: return null
        return try {
            JSONObject(text)
        } catch (error: JSONException) {
            throw LibraryException(
                LibraryError.of(ErrorCode.IO_ERROR, "JSON 解析失败：$path", error),
            )
        }
    }

    /** 原子写：`<path>.tmp` 落盘并 fsync，再重命名为目标名。 */
    fun writeAtomic(store: PathStore, path: String, json: JSONObject) {
        val tmp = path + TMP_SUFFIX
        val text = json.toString()
        store.writeText(tmp, text)
        sync(store, tmp)
        val name = path.substringAfterLast('/')
        try {
            store.rename(tmp, name)
        } catch (error: LibraryException) {
            // 重命名不支持时退化为「直接覆盖」是危险的，但比丢弃已校验内容更糟：
            // 这里选择让调用方看到失败，由上层按 CLEANUP_PENDING 处理。
            runCatching { store.delete(tmp) }
            throw error
        }
    }

    fun deleteIfExists(store: PathStore, path: String) {
        if (store.exists(path)) {
            runCatching { store.delete(path) }
        }
    }

    /** 尽力 fsync；提供方不支持时忽略（rename 仍然是原子的）。 */
    private fun sync(store: PathStore, path: String) {
        runCatching {
            store.openFileDescriptor(path, "rw").use { pfd ->
                FileOutputStream(pfd.fileDescriptor).use { it.flush() }
                runCatching { pfd.fileDescriptor.sync() }
            }
        }
    }
}
