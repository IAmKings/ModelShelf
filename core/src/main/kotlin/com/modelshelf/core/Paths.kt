package com.modelshelf.core

/**
 * 「引擎只认绝对路径」时的能力面。
 *
 * 有全盘访问权限时走 [PathResult.Shared]（零拷贝）；否则按需要的文件子集复制到本 App
 * 私有目录，空间不足时返回 [PathResult.NeedsSpace]，交给界面提示用户，而不是抛异常。
 */
sealed interface PathResult {
    /** 直接指向共享目录里的实体，没有复制。 */
    data class Shared(val path: String, val bytes: Long) : PathResult

    /** 已复制到本 App 私有目录；[reused] 表示命中既有副本。 */
    data class Copied(val path: String, val bytes: Long, val reused: Boolean) : PathResult

    /** 私有目录空间不够，调用方应提示用户清理或授予全盘访问权限。 */
    data class NeedsSpace(val requiredBytes: Long, val availableBytes: Long) : PathResult

    /** 模型不存在、未就绪或清单里没有请求的文件。 */
    data class Unavailable(val error: LibraryError) : PathResult

    /** 调用方没有打开库或请求为空。 */
    data class Disabled(val reason: String) : PathResult
}

/**
 * 复制前的预估，用来在用户点「加载模型」之前就把话说清楚。
 *
 * [allFilesAvailable] 为真时不需要复制；[cacheReady] 为真时已有可用副本。
 */
data class PathRequirement(
    val bytes: Long,
    val files: Int,
    val allFilesAvailable: Boolean,
    val cacheReady: Boolean,
) {
    val wouldCopy: Boolean get() = !allFilesAvailable && !cacheReady
}
