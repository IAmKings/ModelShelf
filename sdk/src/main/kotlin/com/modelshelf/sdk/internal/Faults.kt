package com.modelshelf.sdk.internal

/**
 * 验收用的故障注入开关。
 *
 * 只被 `:testing` 里的夹具调用。放在 `internal` 包里、不参与 API 基线；它不是契约面，
 * 业务 App 不应依赖。
 * 目的是让「空间不足」「删除中途失败」这两类只能靠环境制造的故障，可以在真机上稳定复现，
 * 而不是靠碰运气把设备写满。
 */
object Faults {

    /** 让「可用空间」看起来少了这么多字节。 */
    @Volatile
    var spaceShortfallBytes: Long = 0

    /** 下一次删除在写完 `delete.pending` 后抛一次 I/O 错误。 */
    @Volatile
    var failNextDeletion: Boolean = false

    fun availableBytes(raw: Long): Long = (raw - spaceShortfallBytes).coerceAtLeast(0)

    fun consumeDeletionFailure(): Boolean {
        if (!failNextDeletion) return false
        failNextDeletion = false
        return true
    }
}
