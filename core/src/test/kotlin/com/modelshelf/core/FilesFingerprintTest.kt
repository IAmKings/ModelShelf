package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FilesFingerprintTest {

    private fun stamp(path: String, size: Long = 10, mtime: Long = 1_700_000_000_000) = FileStamp(path, size, mtime)

    @Test
    fun `顺序无关且对内容敏感`() {
        val a = FilesFingerprint.of(listOf(stamp("a"), stamp("b", size = 20)))
        val b = FilesFingerprint.of(listOf(stamp("b", size = 20), stamp("a")))
        assertEquals(a, b)
        assertNotEquals(a, FilesFingerprint.of(listOf(stamp("a", size = 11), stamp("b", size = 20))))
    }

    @Test
    fun `修改时间变化会改变指纹`() {
        assertNotEquals(
            FilesFingerprint.of(listOf(stamp("a"))),
            FilesFingerprint.of(listOf(stamp("a", mtime = 1_700_000_000_001))),
        )
    }

    @Test
    fun `缺失 mtime 时返回空而不是编一个`() {
        val files = listOf(ModelFile("a", 10, "a".repeat(64)), ModelFile("b", 20, "b".repeat(64)))
        assertNull(FilesFingerprint.ofFiles(files, mapOf("a" to 1L)))
        assertEquals(
            FilesFingerprint.of(listOf(FileStamp("a", 10, 1), FileStamp("b", 20, 2))),
            FilesFingerprint.ofFiles(files, mapOf("a" to 1L, "b" to 2L)),
        )
    }

    @Test
    fun `空清单有稳定指纹`() {
        assertEquals(FilesFingerprint.of(emptyList()), FilesFingerprint.of(emptyList()))
    }
}
