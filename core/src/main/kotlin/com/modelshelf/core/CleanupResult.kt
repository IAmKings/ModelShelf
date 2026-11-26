package com.modelshelf.core

/**
 * 残留清理的结果。
 *
 * 只清「确定属于本库、且确定是残留」的东西：中断的下载（staging）、删到一半的包
 * （`delete.pending`）。共享目录里的其他文件一律不碰（A18）。
 */
data class CleanupResult(
    val freedBytes: Long,
    val removedStaging: Int,
    val completedDeletions: Int,
    val skipped: List<String>,
) {
    val didSomething: Boolean get() = removedStaging > 0 || completedDeletions > 0

    fun toJsonMap(): Map<String, Any> = mapOf(
        "freedBytes" to freedBytes,
        "removedStaging" to removedStaging,
        "completedDeletions" to completedDeletions,
        "skipped" to skipped,
    )

    companion object {
        val None = CleanupResult(freedBytes = 0, removedStaging = 0, completedDeletions = 0, skipped = emptyList())
    }
}
