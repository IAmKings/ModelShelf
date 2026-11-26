package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskStateTest {

    private val ref = ModelRef("embedding-large", 1, "a".repeat(64))

    @Test
    fun `十一态与 PRD 一一对应且不重复`() {
        assertEquals(
            listOf(
                "QUEUED", "DOWNLOADING", "PAUSED", "VERIFYING", "READY", "INCOMPATIBLE",
                "ACCESS_LOST", "MISSING", "DELETING", "BROKEN", "FAILED",
            ),
            TaskState.codes,
        )
        assertEquals(TaskState.codes.size, TaskState.codes.toSet().size)
    }

    @Test
    fun `每个状态实例的 code 都在清单里`() {
        val states = listOf(
            TaskState.Queued(ref),
            TaskState.Downloading(ref, 1, 2),
            TaskState.Paused(ref, 1, 2),
            TaskState.Verifying(ref, 1, 2),
            TaskState.Ready(ref, 10),
            TaskState.Incompatible(ref, "abi"),
            TaskState.AccessLost(ref),
            TaskState.Missing(ref),
            TaskState.Deleting(ref),
            TaskState.Broken(ref, LibraryError(ErrorCode.IO_ERROR, "broken")),
            TaskState.Failed(ref, LibraryError(ErrorCode.TRANSFER_FAILED, "failed")),
        )
        assertEquals(TaskState.codes, states.map { it.code })
    }

    @Test
    fun `磁盘态到任务态的映射不丢事实`() {
        assertTrue(PackageState.Ready(ref, 100, 5).toTaskState() is TaskState.Ready)

        val partial = PackageState.Partial(ref, 30, 100).toTaskState()
        assertTrue(partial is TaskState.Paused)
        assertEquals(30L, (partial as TaskState.Paused).bytesWritten)
        assertEquals(100L, partial.totalBytes)

        assertTrue(PackageState.Missing(ref).toTaskState() is TaskState.Missing)
        assertTrue(PackageState.Deleting(ref).toTaskState() is TaskState.Deleting)

        val broken = PackageState.Broken(ref, LibraryError(ErrorCode.HASH_MISMATCH, "digest")).toTaskState()
        assertTrue(broken is TaskState.Broken)
        assertEquals(ErrorCode.HASH_MISMATCH, (broken as TaskState.Broken).error.code)
    }

    @Test
    fun `操作结果到任务态的映射区分成功暂停失败`() {
        assertTrue(EnsureResult.Ready(ref, 10, 0, 0).toTaskState() is TaskState.Ready)
        assertTrue(EnsureResult.Paused(ref, 5, 10).toTaskState() is TaskState.Paused)
        assertTrue(
            EnsureResult.Failed(ref, LibraryError(ErrorCode.TRANSFER_FAILED, "x")).toTaskState() is TaskState.Failed,
        )
    }

    @Test
    fun `JSON 含稳定码与规范引用`() {
        val json = CanonicalJson.encode(TaskState.Downloading(ref, 30, 100).toJson())
        assertTrue(json.startsWith("{\"bytesWritten\":30,\"code\":\"DOWNLOADING\",\"ref\":"))
        assertTrue(json.contains("\"totalBytes\":100"))

        val failed = CanonicalJson.encode(
            TaskState.Failed(ref, LibraryError(ErrorCode.NETWORK_DISALLOWED, "没网")).toJson(),
        )
        assertTrue(failed.contains("\"code\":\"FAILED\""))
        assertTrue(failed.contains("\"code\":\"NETWORK_DISALLOWED\""))
    }

    @Test
    fun `同一引用的不同状态永不相等`() {
        assertNotEquals(TaskState.Missing(ref) as Any, TaskState.Deleting(ref) as Any)
        assertNotEquals(TaskState.Queued(ref) as Any, TaskState.Paused(ref, 0, 1) as Any)
    }
}
