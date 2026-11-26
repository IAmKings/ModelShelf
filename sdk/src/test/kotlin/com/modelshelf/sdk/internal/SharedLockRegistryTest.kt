package com.modelshelf.sdk.internal

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 进程内共享锁引用计数。
 *
 * 这里只验证「登记与释放」这一层纯逻辑：底层 `FileLock` 的跨进程语义由 T1 真机探针与
 * A07/A12/A14 证明，不在 JVM 里模拟（见 AGENTS.md 的证据要求）。
 */
class SharedLockRegistryTest {

    private class FakeHandle(
        override val path: String,
        override val isShared: Boolean = true,
    ) : LockHandle {
        var closed = false
        override val isHeld: Boolean get() = !closed
        override fun close() {
            closed = true
        }
    }

    @After
    fun tearDown() {
        SharedLockRegistry.resetForTest()
    }

    @Test
    fun `同键第二次取锁复用底层锁并按引用计数累加`() {
        val backing = FakeHandle("locks/a.lock")
        var opens = 0

        val first = SharedLockRegistry.acquire("root|locks/a.lock") {
            opens += 1
            backing
        }
        val second = SharedLockRegistry.acquire("root|locks/a.lock") {
            opens += 1
            FakeHandle("locks/a.lock")
        }

        assertNotNull(first)
        assertNotNull(second)
        assertEquals("底层锁只应打开一次", 1, opens)
        assertEquals(2, SharedLockRegistry.refCountForTest("root|locks/a.lock"))
        assertEquals(1, SharedLockRegistry.backingCountForTest())
        assertFalse("第一个引用关闭前不得释放底层锁", backing.closed)
    }

    @Test
    fun `最后一个引用关闭才释放底层锁`() {
        val backing = FakeHandle("locks/a.lock")
        val first = SharedLockRegistry.acquire("k") { backing }
        val second = SharedLockRegistry.acquire("k") { FakeHandle("locks/a.lock") }

        first!!.close()
        assertEquals(1, SharedLockRegistry.refCountForTest("k"))
        assertFalse(backing.closed)
        assertTrue("未关闭的引用仍算持有", second!!.isHeld)

        second.close()
        assertEquals(0, SharedLockRegistry.refCountForTest("k"))
        assertEquals(0, SharedLockRegistry.backingCountForTest())
        assertTrue("最后一个引用关闭后底层锁应释放", backing.closed)
    }

    @Test
    fun `重复关闭同一个引用不会多减计数`() {
        val backing = FakeHandle("locks/a.lock")
        val first = SharedLockRegistry.acquire("k") { backing }
        val second = SharedLockRegistry.acquire("k") { FakeHandle("locks/a.lock") }

        first!!.close()
        first.close()
        second!!.close()
        second.close()

        assertEquals(0, SharedLockRegistry.refCountForTest("k"))
        assertTrue(backing.closed)
    }

    @Test
    fun `不同键各自维护一把锁`() {
        val a = FakeHandle("locks/a.lock")
        val b = FakeHandle("locks/b.lock")

        SharedLockRegistry.acquire("root|locks/a.lock") { a }
        SharedLockRegistry.acquire("root|locks/b.lock") { b }

        assertEquals(2, SharedLockRegistry.backingCountForTest())
        assertEquals(1, SharedLockRegistry.refCountForTest("root|locks/a.lock"))
        assertEquals(1, SharedLockRegistry.refCountForTest("root|locks/b.lock"))
    }

    @Test
    fun `底层取不到锁时返回空且不留下登记`() {
        assertNull(SharedLockRegistry.acquire("k") { null })
        assertEquals(0, SharedLockRegistry.backingCountForTest())
    }

    @Test
    fun `底层锁意外失效后重新争取`() {
        val first = FakeHandle("locks/a.lock")
        SharedLockRegistry.acquire("k") { first }
        first.closed = true

        val replacement = FakeHandle("locks/a.lock")
        var opens = 0
        val handle = SharedLockRegistry.acquire("k") {
            opens += 1
            replacement
        }

        assertNotNull(handle)
        assertEquals(1, opens)
        assertEquals(1, SharedLockRegistry.refCountForTest("k"))
    }
}
