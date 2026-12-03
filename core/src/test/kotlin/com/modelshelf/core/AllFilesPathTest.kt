package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class AllFilesPathTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `primary 树取相对根`() {
        assertEquals("Documents/ModelLibrary", AllFilesPath.relativeRootOf("primary:Documents/ModelLibrary"))
        assertNull(AllFilesPath.relativeRootOf("home:foo"))
    }

    @Test
    fun `可读文件解析为 canonical 路径`() {
        val base = tmp.newFolder("base")
        val file = File(base, "Documents/ModelLibrary/packages/x/payload/a.bin")
        file.parentFile?.mkdirs()
        file.writeBytes(ByteArray(8))
        val resolved = AllFilesPath.resolve("Documents/ModelLibrary", "packages/x/payload/a.bin", base)
        assertEquals(file.canonicalPath, resolved?.path)
    }

    @Test
    fun `越出根目录返回 null`() {
        val base = tmp.newFolder("base")
        val outside = tmp.newFile("outside.bin")
        assertNull(AllFilesPath.resolve("", "../outside.bin", base))
        assertTrue(outside.exists())
    }

    @Test
    fun `Android data 目录被拒绝`() {
        val base = tmp.newFolder("base")
        val file = File(base, "Android/data/com.x/files/a.bin")
        file.parentFile?.mkdirs()
        file.writeBytes(ByteArray(4))
        assertNull(AllFilesPath.resolve("", "Android/data/com.x/files/a.bin", base))
    }

    @Test
    fun `不存在的文件返回 null`() {
        val base = tmp.newFolder("base")
        assertNull(AllFilesPath.resolve("", "missing.bin", base))
    }
}
