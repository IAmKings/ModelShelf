package com.modelshelf.core

/**
 * 提交阶段的峰值空间估算（PRD §5.2）。
 *
 * 现在的提交顺序是「staging 写完 → 复制到 `packages/<digest>/payload` → 写清单和 ready → 删 staging」，
 * 所以峰值不是包体本身，而是：
 *
 * `已下载字节 + 包体 + 最大单文件`（复制阶段最大文件会短暂存在两份）
 *
 * 之前只比「剩余空间 ≥ 包体」，在包体接近可用空间时会在提交阶段失败，此时 staging 已经下完，
 * 失败代价是一次完整重下。这里把峰值提前算清。
 */
object SpacePlan {

    fun peakBytes(
        totalBytes: Long,
        largestFileBytes: Long,
        alreadyStagedBytes: Long = 0L,
    ): Long {
        require(totalBytes >= 0) { "totalBytes 不能为负" }
        require(largestFileBytes >= 0) { "largestFileBytes 不能为负" }
        require(alreadyStagedBytes >= 0) { "alreadyStagedBytes 不能为负" }
        return alreadyStagedBytes + totalBytes + largestFileBytes
    }

    fun peakFor(manifest: PackageManifest): Long = peakBytes(
        totalBytes = manifest.totalBytes,
        largestFileBytes = manifest.files.maxOfOrNull { it.size } ?: 0L,
    )

    /** 返回 null 表示够用；否则返回可直接抛给调用方的错误。 */
    fun errorOrNull(peakBytes: Long, availableBytes: Long): LibraryError? =
        if (peakBytes <= availableBytes) {
            null
        } else {
            LibraryError(
                ErrorCode.INSUFFICIENT_SPACE,
                "空间不足：峰值需要 $peakBytes 字节（含提交副本），可用 $availableBytes 字节",
            )
        }
}
