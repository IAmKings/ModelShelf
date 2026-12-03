package com.modelshelf.sdk.internal.store

import android.os.ParcelFileDescriptor
import java.io.InputStream
import java.io.OutputStream

/**
 * 库根目录的抽象：同一套路径语义（`/` 分隔的相对路径）既能落到 SAF 树，
 * 也能落到 App 私有目录。
 *
 * 抽象的目的不是「可替换存储后端」这种泛化，而是：验收需要在两种位置上跑同一套
 * 提交/锁/校验逻辑（A01 私有 + 飞行模式，A02 共享树），若两套代码各写一遍，
 * 私有路径就不可能作为共享路径的对照证据。
 */
interface PathStore {

    /** 存储类型，用于诊断报告与「不许静默降级」的判断。 */
    val kind: com.modelshelf.core.StorageKind

    /** 便于诊断展示的位置名，例如 `Documents/ModelLibrary` 或 `AppPrivate`。 */
    val displayName: String

    /** 不透明根标识，禁止放原始 URI。 */
    val opaqueRootId: String

    fun list(dir: String): List<Entry>

    fun stat(path: String): Entry?

    fun exists(path: String): Boolean = stat(path) != null

    /** 逐级创建目录；已存在视为成功。 */
    fun ensureDir(path: String)

    /** 创建（或截断）文件，返回其大小之前的条目信息。 */
    fun createFile(path: String, replace: Boolean = true): Entry

    fun openInput(path: String): InputStream

    fun openOutput(path: String, append: Boolean = false): OutputStream

    fun openFileDescriptor(path: String, mode: String): ParcelFileDescriptor

    fun readTextOrNull(path: String): String?

    fun writeText(path: String, text: String)

    fun delete(path: String)

    /** 在同一目录内重命名，返回新的相对路径。提供方不支持时抛出 IO_ERROR。 */
    fun rename(path: String, newName: String): String

    /** 递归删除目录内容；目录不存在返回 false。 */
    fun deleteTree(path: String): Boolean

    /** 剩余可用字节；拿不到时返回 null（绝不编造 0 或无穷大）。 */
    /**
     * 全盘权限下可直接给出真实文件路径；没有该能力时返回 null。
     * 调用方必须把它当作「可能为空」的能力，而不是主路径。
     */
    fun realPath(path: String): String? = null

    fun availableBytes(): Long?

    fun close()

    data class Entry(
        val name: String,
        val isDirectory: Boolean,
        val sizeBytes: Long,
        val lastModifiedMillis: Long,
    )
}
