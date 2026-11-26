package com.modelshelf.core

/**
 * 兼容缓存策略。
 *
 * 只有「引擎无法直接读文件描述符、必须给一个真实路径」时才需要打开；默认关闭，
 * 因为多数情况 FD 直读已经够用，复制一份 440MB 纯属浪费。开关留给接入方，
 * 具体是否值得开由 `docs/inputs_request_v0.1.0.md` 的测量表决定。
 */
data class CachePolicy(
    val enabled: Boolean = false,
    val maxBytes: Long = DEFAULT_MAX_BYTES,
    val ttlMillis: Long = DEFAULT_TTL_MILLIS,
) {
    init {
        require(maxBytes > 0) { "maxBytes 必须为正" }
        require(ttlMillis > 0) { "ttlMillis 必须为正" }
    }

    /** 缓存条目是否还在保留期内；TTL 过后下次使用时重建，而不是直接信任旧副本。 */
    fun isFresh(lastUsedAtMillis: Long, nowMillis: Long): Boolean =
        lastUsedAtMillis > 0 && nowMillis - lastUsedAtMillis in 0..ttlMillis

    companion object {
        /** 默认上限 512 MiB：够放一个大模型，又不至于把用户空间吃满。 */
        const val DEFAULT_MAX_BYTES: Long = 512L * 1024 * 1024
        const val DEFAULT_TTL_MILLIS: Long = 7L * 24 * 60 * 60 * 1000

        val Disabled: CachePolicy = CachePolicy(enabled = false)
    }
}

/** [ModelLibrary.cache] 的结果。路径只在本 App 私有目录内，可以安全返回。 */
sealed interface CacheResult {

    /** 策略未开启：一个字节都没写。 */
    data object Disabled : CacheResult

    data class Ready(
        val path: String,
        val bytes: Long,
        val reused: Boolean,
    ) : CacheResult

    data class Failed(val error: LibraryError) : CacheResult
}
