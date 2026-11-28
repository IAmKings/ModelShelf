package com.modelshelf.core

import org.junit.Assert.assertEquals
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


    @Test
    fun `小模型不默认缓存`() {
        val mib = 1024L * 1024
        assertFalse(CachePolicy.forModel(1 * mib, 10_000 * mib).enabled)
        assertFalse(CachePolicy.forModel(64 * mib, 10_000 * mib).enabled)
        assertTrue(CachePolicy.forModel(64 * mib + 1, 10_000 * mib).enabled)
    }

    @Test
    fun `上限取模型两倍与可用空间十分之一的较小者`() {
        val mib = 1024L * 1024
        val policy = CachePolicy.forModel(239 * mib, 100_000 * mib)
        assertTrue(policy.enabled)
        assertEquals(239 * mib * 2, policy.maxBytes)
        assertEquals(CachePolicy.DEFAULT_TTL_MILLIS, policy.ttlMillis)

        val tight = CachePolicy.forModel(239 * mib, 3_000 * mib)
        assertTrue(tight.enabled)
        assertEquals(300 * mib, tight.maxBytes)
    }

    @Test
    fun `可用空间不足一个模型时关闭而非半途失败`() {
        val mib = 1024L * 1024
        assertFalse(CachePolicy.forModel(239 * mib, 2_000 * mib).enabled)
        assertFalse(CachePolicy.forModel(239 * mib, 0).enabled)
    }
}
