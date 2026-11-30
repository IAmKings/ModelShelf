package com.modelshelf.core

/**
 * 传输重试的退避曲线。
 *
 * 为什么要指数退避：440MB 的包在移动网络上很常见地遇到瞬断，固定间隔重试会把
 * 「服务端已经过载」变成「客户端持续加压」。这里只做客户端节流，不假设服务端有配额。
 *
 * 不可重试的错误（`LibraryError.retryable == false`）不会消耗这里的次数。
 */
data class RetryPolicy(
    /** 第一次失败后等待多久；此后按 [multiplier] 递增。 */
    val initialDelayMillis: Long = 1_000L,
    val multiplier: Double = 2.0,
    /** 单次等待上限，避免第 6 次重试要等几分钟。 */
    val maxDelayMillis: Long = 30_000L,
    /** 含首次在内的总尝试次数。 */
    val maxAttempts: Int = 5,
) {
    init {
        require(initialDelayMillis > 0) { "initialDelayMillis 必须为正数" }
        require(multiplier >= 1.0) { "multiplier 不能小于 1" }
        require(maxDelayMillis >= initialDelayMillis) { "maxDelayMillis 不能小于 initialDelayMillis" }
        require(maxAttempts >= 1) { "maxAttempts 至少为 1" }
    }

    /**
     * 第 [failure] 次失败（从 1 开始）之后应等待的毫秒数。
     * 第 1 次失败返回 [initialDelayMillis]，到 [maxDelayMillis] 后不再增长。
     */
    fun delayAfterFailure(failure: Int): Long {
        if (failure <= 0) return 0L
        var delay = initialDelayMillis.toDouble()
        repeat(failure - 1) {
            delay *= multiplier
            if (delay >= maxDelayMillis) return maxDelayMillis
        }
        return delay.toLong().coerceAtMost(maxDelayMillis)
    }

    /** 是否还值得再试一次。 */
    fun allowsAttempt(attempt: Int): Boolean = attempt <= maxAttempts
}

/** 一次暂停请求的落点：已写入多少、总量多少，供 UI 显示与下次续传。 */
data class TransferProgress(
    val ref: ModelRef,
    val bytesWritten: Long,
    val totalBytes: Long,
    /** 检查点最后写入时间；跨进程观察时用它判断这条进度是否还新鲜。 */
    val updatedAtMillis: Long = 0L,
    /** 当前正在试的源序号（从 1 开始；单源恒为 1）。 */
    val sourceIndex: Int = 1,
    /** 该文件的候选源总数。 */
    val sourceCount: Int = 1,
) {
    val fraction: Float
        get() = if (totalBytes <= 0L) 0f else (bytesWritten.toDouble() / totalBytes).toFloat().coerceIn(0f, 1f)
}
