package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadQueueTest {

    private fun item(modelId: String, digest: Char): QueuedDownload = QueuedDownload(
        ref = ModelRef(modelId, 1, digest.toString().repeat(64)),
        manifestUrl = "http://127.0.0.1:8080/models/$modelId/1/manifest.json",
        enqueuedAtMillis = 1000L,
    )

    @Test
    fun `按加入顺序出队`() {
        val first = item("a", 'a')
        val second = item("b", 'b')
        val queue = DownloadQueue.add(DownloadQueue.add(emptyList(), first), second)
        assertEquals(first, DownloadQueue.next(queue))
        val afterRemoval = DownloadQueue.remove(queue, first.ref.packageDigest)
        assertEquals(second, DownloadQueue.next(afterRemoval))
    }

    @Test
    fun `同一个包重复加入只保留一项并排到队尾`() {
        val first = item("a", 'a')
        val second = item("b", 'b')
        val queue = DownloadQueue.add(DownloadQueue.add(emptyList(), first), second)
        val again = queue.let { DownloadQueue.add(it, first.copy(enqueuedAtMillis = 2000L)) }
        assertEquals(2, again.size)
        assertEquals("b", DownloadQueue.next(again)?.ref?.modelId)
        assertEquals(2000L, again.last().enqueuedAtMillis)
    }

    @Test
    fun `队列长度有上限`() {
        var queue = emptyList<QueuedDownload>()
        repeat(DownloadQueue.MAX_ITEMS + 3) { index ->
            val unique = String.format("%064x", index + 1)
            queue = DownloadQueue.add(queue, item("m$index", 'a').copy(ref = ModelRef("m$index", 1, unique)))
        }
        assertEquals(DownloadQueue.MAX_ITEMS, queue.size)
        assertEquals("m3", queue.first().ref.modelId)
    }

    @Test
    fun `空队列没有下一项且原列表不被修改`() {
        assertNull(DownloadQueue.next(emptyList()))
        val queue = listOf(item("a", 'a'))
        DownloadQueue.add(queue, item("b", 'b'))
        assertEquals(1, queue.size)
        assertEquals("a", queue.first().ref.modelId)
    }

    @Test
    fun `删除不存在的项是空操作`() {
        val queue = listOf(item("a", 'a'))
        assertEquals(queue, DownloadQueue.remove(queue, "f".repeat(64)))
    }
}
