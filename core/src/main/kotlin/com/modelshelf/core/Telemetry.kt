package com.modelshelf.core

/**
 * 一条匿名遥测。
 *
 * 刻意不含：包名、URI、模型名、文件路径、设备标识。只有摘要前缀、字节数、
 * 耗时与稳定错误码 —— 够用于判断失败分布，不足以反推用户内容。
 */
data class TelemetryEvent(
    val taskId: String,
    val op: String,
    val digestPrefix: String,
    val bytes: Long,
    val durationMs: Long,
    val phase: String,
    val code: String,
    val sdkVersion: String,
    val apiLevel: Int,
    val occurredAtMillis: Long,
) {
    companion object {
        const val PREVIEW_CHARS = 12
    }
}

/** 遥测策略：默认关闭，本地环形缓冲最多 [maxEvents] 条，不外发。 */
data class TelemetryPolicy(
    val enabled: Boolean = false,
    val maxEvents: Int = 200,
) {
    init {
        require(maxEvents in 1..10_000) { "maxEvents 必须在 1..10000 之间：$maxEvents" }
    }

    companion object {
        @JvmField
        val Disabled = TelemetryPolicy()
    }
}
