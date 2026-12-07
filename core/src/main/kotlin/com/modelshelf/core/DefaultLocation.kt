package com.modelshelf.core

/**
 * 默认共享位置的公开约定。
 *
 * 只覆盖「主存储 + Documents」这一种最常见的摆放方式：
 * - 有 SAF 的接入方拿 [treeUri] 让系统选择器直接落在目标目录；
 * - 只有全盘权限的接入方拿 [filePath] 直接打开，不必自己拼路径。
 *
 * 这里刻意不猜 SD 卡、工作资料或其它卷：那些必须由调用方显式传 `volume`。
 * `Documents` 由系统 DocumentsUI 创建，用户可能改名或删除，用前要校验存在与可写。
 */
object DefaultLocation {

    /** 目录名，与 [SdkContract.DEFAULT_BRAND_DIR] 同值。 */
    const val BRAND_DIR: String = SdkContract.DEFAULT_BRAND_DIR

    /** 卷内相对路径，例如 `Documents/ModelLibrary`。 */
    const val RELATIVE_DIR: String = "Documents/$BRAND_DIR"

    /** `DocumentsProvider` 的 tree URI；`volume` 是存储卷 ID（主存储为 `primary`）。 */
    fun treeUri(volume: String = "primary"): String {
        val docId = "${volume}%3A" + RELATIVE_DIR.replace("/", "%2F")
        return "content://com.android.externalstorage.documents/tree/$docId"
    }

    /** 文件系统路径；只有拿到 `MANAGE_EXTERNAL_STORAGE` 的进程才能真正读写。 */
    fun filePath(volume: String = "primary"): String =
        if (volume == "primary") {
            "/storage/emulated/0/$RELATIVE_DIR"
        } else {
            "/storage/$volume/$RELATIVE_DIR"
        }

    /** 供诊断/日志展示的相对描述，不含真实绝对路径。 */
    fun describe(volume: String = "primary"): String = "$volume:$RELATIVE_DIR"
}
