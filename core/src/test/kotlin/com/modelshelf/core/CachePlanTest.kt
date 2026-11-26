package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CachePlanTest {

    private fun entry(digest: String, bytes: Long, used: Long) = CacheEntry(digest, bytes, used)

    @Test
    fun `总量不超上限时不淘汰`() {
        val entries = listOf(entry("a", 100, 1), entry("b", 100, 2))
        assertTrue(CachePlan.evictions(entries, 500).isEmpty())
    }

    @Test
    fun `先淘汰最久未使用的条目`() {
        val entries = listOf(entry("old", 300, 1), entry("mid", 300, 5), entry("new", 300, 9))
        val victims = CachePlan.evictions(entries, 400)
        assertEquals(listOf("old", "mid"), victims.map { it.packageDigest })
    }

    @Test
    fun `淘汰到总量落在上限内即停止`() {
        val entries = listOf(entry("a", 200, 1), entry("b", 200, 2), entry("c", 200, 3))
        assertEquals(1, CachePlan.evictions(entries, 450).size)
    }

    @Test
    fun `单条就超上限时淘汰它`() {
        assertEquals(listOf("huge"), CachePlan.evictions(listOf(entry("huge", 900, 1)), 100).map { it.packageDigest })
    }

    @Test
    fun `空列表与零字节条目不产生淘汰`() {
        assertTrue(CachePlan.evictions(emptyList(), 0).isEmpty())
        assertTrue(CachePlan.evictions(listOf(entry("z", 0, 1)), 0).isEmpty())
    }
}
