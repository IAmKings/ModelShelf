package com.modelshelf.core

/** 缓存条目的候选信息，只描述淘汰需要的最小字段。 */
data class CacheEntry(
    val packageDigest: String,
    val bytes: Long,
    val lastUsedAtMillis: Long,
)

/**
 * 纯逻辑的淘汰计划：按最近使用时间从旧到新删，直到总量不超过上限。
 *
 * 放在 `:core` 是为了能在 JVM 上直接测——真机只负责照计划删目录。
 */
object CachePlan {

    fun evictions(entries: List<CacheEntry>, maxBytes: Long): List<CacheEntry> {
        val total = entries.sumOf { it.bytes }
        if (total <= maxBytes) return emptyList()
        var remaining = total
        val victims = mutableListOf<CacheEntry>()
        for (entry in entries.sortedBy { it.lastUsedAtMillis }) {
            if (remaining <= maxBytes) break
            victims += entry
            remaining -= entry.bytes
        }
        return victims
    }
}
