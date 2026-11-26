package com.modelshelf.core

/**
 * 等待下载的一项。队列是「用户意图」的记录，不是调度器：
 * SDK 仍然只保证「同一时刻一次传输」，队列由调用方（中心 App）持有与驱动。
 */
data class QueuedDownload(
    val ref: ModelRef,
    val manifestUrl: String,
    val enqueuedAtMillis: Long,
    val bytes: Long = 0L,
)

/**
 * 队列的纯逻辑：去重、上限、取出下一项、序列化。
 *
 * 不去重会出现「同一个 440MB 包排了三次」，用户看到的队列长度与实际工作量不一致；
 * 上限存在的意义是防止误触把磁盘塞满。
 */
object DownloadQueue {

    const val MAX_ITEMS: Int = 16

    /** 同一 `packageDigest` 只保留一项；新加入的排到队尾。 */
    fun add(existing: List<QueuedDownload>, item: QueuedDownload): List<QueuedDownload> {
        val deduped = existing.filterNot { it.ref.packageDigest == item.ref.packageDigest }
        return (deduped + item).takeLast(MAX_ITEMS)
    }

    fun remove(existing: List<QueuedDownload>, packageDigest: String): List<QueuedDownload> =
        existing.filterNot { it.ref.packageDigest == packageDigest }

    /** 下一项永远是队头；调用方负责在开始后把它移出队列。 */
    fun next(existing: List<QueuedDownload>): QueuedDownload? = existing.firstOrNull()

}
