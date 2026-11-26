package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetryPolicyTest {

    @Test
    fun `默认曲线是 1s 起的指数退避并在 30s 封顶`() {
        val policy = RetryPolicy()
        assertEquals(1_000L, policy.delayAfterFailure(1))
        assertEquals(2_000L, policy.delayAfterFailure(2))
        assertEquals(4_000L, policy.delayAfterFailure(3))
        assertEquals(8_000L, policy.delayAfterFailure(4))
        assertEquals(16_000L, policy.delayAfterFailure(5))
        assertEquals(30_000L, policy.delayAfterFailure(6))
        assertEquals(30_000L, policy.delayAfterFailure(20))
    }

    @Test
    fun `倍率为 1 时是固定间隔`() {
        val policy = RetryPolicy(initialDelayMillis = 500, multiplier = 1.0, maxDelayMillis = 5_000)
        assertEquals(500L, policy.delayAfterFailure(1))
        assertEquals(500L, policy.delayAfterFailure(9))
    }

    @Test
    fun `失败次数非正时不需要等待`() {
        assertEquals(0L, RetryPolicy().delayAfterFailure(0))
        assertEquals(0L, RetryPolicy().delayAfterFailure(-3))
    }

    @Test
    fun `maxAttempts 控制是否还值得再试`() {
        val policy = RetryPolicy(maxAttempts = 3)
        assertTrue(policy.allowsAttempt(1))
        assertTrue(policy.allowsAttempt(3))
        assertFalse(policy.allowsAttempt(4))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `初始延迟必须为正`() {
        RetryPolicy(initialDelayMillis = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `封顶值不能小于初始值`() {
        RetryPolicy(initialDelayMillis = 2_000, maxDelayMillis = 1_000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `倍率不能小于 1`() {
        RetryPolicy(multiplier = 0.5)
    }

    @Test
    fun `传输策略默认带上退避曲线`() {
        assertEquals(RetryPolicy(), TransferPolicy().retry)
    }

    @Test
    fun `进度比例被夹在 0 与 1 之间`() {
        val ref = ModelRef("m", 1, "a".repeat(64))
        assertEquals(0.5f, TransferProgress(ref, 50, 100).fraction, 0.0001f)
        assertEquals(0f, TransferProgress(ref, 0, 0).fraction, 0.0001f)
        assertEquals(1f, TransferProgress(ref, 200, 100).fraction, 0.0001f)
    }
}
