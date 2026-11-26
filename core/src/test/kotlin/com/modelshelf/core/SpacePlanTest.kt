package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SpacePlanTest {

    @Test
    fun `峰值包含已下载与最大文件副本`() {
        assertEquals(1_300L, SpacePlan.peakBytes(totalBytes = 1_000, largestFileBytes = 300))
        assertEquals(1_500L, SpacePlan.peakBytes(1_000, 300, alreadyStagedBytes = 200))
    }

    @Test
    fun `按清单算峰值`() {
        val manifest = PackageManifest(
            modelId = "m",
            compatVersion = 1,
            entry = "b.bin",
            files = listOf(
                ModelFile("a.bin", 10, "a".repeat(64)),
                ModelFile("b.bin", 30, "b".repeat(64)),
            ),
            engine = EngineInfo("e", "1", emptyList()),
            schemaVersion = 1,
        )
        assertEquals(70L, SpacePlan.peakFor(manifest))
    }

    @Test
    fun `刚好等于可用空间算够用`() {
        assertNull(SpacePlan.errorOrNull(100, 100))
        val error = SpacePlan.errorOrNull(101, 100)
        assertNotNull(error)
        assertEquals(ErrorCode.INSUFFICIENT_SPACE, error!!.code)
        assertEquals(true, error.message.contains("峰值"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `负数参数被拒绝`() {
        SpacePlan.peakBytes(-1, 0)
    }
}
