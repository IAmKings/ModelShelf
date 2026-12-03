package com.modelshelf.core

import java.io.File

/**
 * 全盘权限下的 docId → 真实路径映射（P4）。
 *
 * 只做纯计算：把 `relativeRoot`（tree 根相对共享存储的路径）与包内 `path` 拼到 `base`
 * 上，再用 canonical 路径做两道边界检查。文件是否存在、是否可读由调用方实测——
 * 这里不做 IO，便于在 JVM 单测里覆盖边界。
 */
object AllFilesPath {

    /** `path` 是否落在 `base` 内且不在 `Android/data` 下。返回 canonical 文件。 */
    fun resolve(relativeRoot: String, path: String, base: File): File? = try {
        val baseCanonical = base.canonicalFile
        val target = File(baseCanonical, if (relativeRoot.isEmpty()) path else "$relativeRoot/$path")
        val canonical = target.canonicalFile
        val separator = File.separator
        val inside = canonical.path == baseCanonical.path ||
            canonical.path.startsWith(baseCanonical.path + separator)
        val inAndroidData = canonical.path.contains("${separator}Android${separator}data")
        if (inside && !inAndroidData && canonical.isFile && canonical.canRead()) canonical else null
    } catch (error: java.io.IOException) {
        null
    }

    /** 从 SAF 树 docId 取 `primary:` 之后的相对根；不是 `primary:` 树返回 null。 */
    fun relativeRootOf(treeDocId: String): String? =
        if (treeDocId.startsWith("primary:")) treeDocId.removePrefix("primary:") else null
}
