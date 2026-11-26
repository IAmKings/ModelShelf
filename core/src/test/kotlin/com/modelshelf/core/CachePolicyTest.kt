package com.modelshelf.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CachePolicyTest {

    private val policy = CachePolicy(enabled = true, ttlMillis = 7L * 24 * 3600 * 1000)

    @Test
    fun `保留期内命中`() {
        val now = 1_000_000_000L
        assertTrue(policy.isFresh(now - 1000, now))
        assertTrue(policy.isFresh(now - policy.ttlMillis, now))
    }

    @Test
    fun `过期即视为未命中`() {
        val now = 1_000_000_000L
        assertFalse(policy.isFresh(now - policy.ttlMillis - 1, now))
    }

    @Test
    fun `未来时间戳或零值不命中`() {
        val now = 1_000_000_000L
        assertFalse(policy.isFresh(0, now))
        assertFalse(policy.isFresh(now + 1, now))
    }

    @Test
    fun `禁用策略仍可计算新鲜度但默认不写盘`() {
        assertFalse(CachePolicy.Disabled.enabled)
        assertTrue(CachePolicy.Disabled.isFresh(1, 2))
    }
}
