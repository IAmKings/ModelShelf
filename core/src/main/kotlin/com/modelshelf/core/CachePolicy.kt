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

        /** 小于这个体积的模型不复制：测量表显示小模型的直读与缓存同量级。 */
        const val DEFAULT_MIN_CACHEABLE_BYTES: Long = 64L * 1024 * 1024

        /** 最多占用可用空间的十分之一。 */
        const val DEFAULT_AVAILABLE_SHARE: Double = 0.1

        val Disabled: CachePolicy = CachePolicy(enabled = false)

        /**
         * 按体积给出默认策略（对应 `docs/engine_measurement_v0.1.0.md` 的结论）：
         * - 模型大于 [DEFAULT_MIN_CACHEABLE_BYTES]（默认 64 MiB）才开启；
         * - 上限 = `min(2 × 模型字节, 可用空间 × 10%)`，且不得小于一个模型；
         * - TTL 7 天。
         *
         * 空间不足一个模型时返回 [Disabled]，宁可不缓存也不做「复制到一半失败」。
         */
        fun forModel(
            modelBytes: Long,
            availableBytes: Long,
            ttlMillis: Long = DEFAULT_TTL_MILLIS,
        ): CachePolicy {
            if (modelBytes <= DEFAULT_MIN_CACHEABLE_BYTES || availableBytes <= 0) return Disabled
            val share = (availableBytes * DEFAULT_AVAILABLE_SHARE).toLong()
            val cap = minOf(modelBytes * 2, share)
            if (cap < modelBytes) return Disabled
            return CachePolicy(enabled = true, maxBytes = cap, ttlMillis = ttlMillis)
        }
    }
}

/** [ModelLibrary.cache] 的结果。路径只在本 App 私有目录内，可以安全返回。 */
sealed interface CacheResult {

    /** 策略未开启：一个字节都没写。 */
    data object Disabled : CacheResult

    data class Ready(
        /** 缓存包目录（不是模型文件）。取文件用 [file]。 */
        val path: String,
        val bytes: Long,
        val reused: Boolean,
    ) : CacheResult {

        /**
         * 缓存目录下的具体文件（issue #2）：`payload/<relativePath>`。
         *
         * 保留 [path] 为目录，是因为调用方可能还要读 `state.json`；
         * 但直接把目录喂给引擎会失败，所以这里给出明确的取文件入口。
         */
        fun file(relativePath: String): java.io.File = java.io.File(path, "payload/$relativePath")
    }

    data class Failed(val error: LibraryError) : CacheResult
}
