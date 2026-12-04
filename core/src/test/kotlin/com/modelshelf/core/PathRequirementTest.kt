package com.modelshelf.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PathRequirementTest {

    @Test
    fun `全盘可用时不复制`() {
        val requirement = PathRequirement(bytes = 1_000, files = 1, allFilesAvailable = true, cacheReady = false)
        assertFalse(requirement.wouldCopy)
    }

    @Test
    fun `已有缓存时不复制`() {
        val requirement = PathRequirement(bytes = 1_000, files = 2, allFilesAvailable = false, cacheReady = true)
        assertFalse(requirement.wouldCopy)
    }

    @Test
    fun `既没有权限也没有缓存时需要复制`() {
        val requirement = PathRequirement(bytes = 1_000, files = 2, allFilesAvailable = false, cacheReady = false)
        assertTrue(requirement.wouldCopy)
    }
}
