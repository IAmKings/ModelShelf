package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PackageContentIdTest {

    private val a = ModelFile(path = "payload/model.bin", size = 1024, sha256 = hash('a'))
    private val b = ModelFile(path = "payload/tokenizer.json", size = 2048, sha256 = hash('b'))

    private fun hash(seed: Char): String = seed.toString().repeat(64)

    @Test
    fun `多源地址不参与内容标识`() {
        val plain = listOf(ModelFile("a.bin", 3, "a".repeat(64)))
        val withUrl = listOf(ModelFile("a.bin", 3, "a".repeat(64), url = "https://x/a.bin"))
        val withUrls = listOf(
            ModelFile("a.bin", 3, "a".repeat(64), urls = listOf("https://x/a.bin", "https://y/a.bin")),
        )
        assertEquals(PackageContentId.of(plain), PackageContentId.of(withUrl))
        assertEquals(PackageContentId.of(plain), PackageContentId.of(withUrls))
    }

    @Test
    fun `内容标识与文件书写顺序无关`() {
        assertEquals(PackageContentId.of(listOf(a, b)), PackageContentId.of(listOf(b, a)))
    }

    @Test
    fun `内容标识等于规范化数组的 SHA-256`() {
        // 独立构造规范化文本，验证输出形状与 PRD §4 的定义一致：
        // 按路径排序的文件数组，每个元素键为 path/sha256/size。
        val expected = """[{"path":"payload/model.bin","sha256":"${hash('a')}","size":1024},""" +
            """{"path":"payload/tokenizer.json","sha256":"${hash('b')}","size":2048}]"""
        assertEquals(Sha256.ofUtf8(expected), PackageContentId.of(listOf(b, a)))
    }

    @Test
    fun `任一字节目录变化都会改变内容标识`() {
        val changed = a.copy(size = 1025)
        assertNotEquals(PackageContentId.of(listOf(a, b)), PackageContentId.of(listOf(changed, b)))
    }

    @Test
    fun `路径变化会改变内容标识`() {
        val renamed = a.copy(path = "payload/model_v2.bin")
        assertNotEquals(PackageContentId.of(listOf(a, b)), PackageContentId.of(listOf(renamed, b)))
    }

    @Test
    fun `输出为小写十六进制 64 位`() {
        val digest = PackageContentId.of(listOf(a))
        assertTrue(Sha256.isLowerHex64(digest))
    }

    @Test
    fun `重复路径被拒绝`() {
        assertThrows(IllegalArgumentException::class.java) {
            PackageContentId.of(listOf(a, a.copy(size = 7)))
        }
    }

    @Test
    fun `空文件列表被拒绝`() {
        assertThrows(IllegalArgumentException::class.java) {
            PackageContentId.of(emptyList())
        }
    }

    @Test
    fun `包内路径拒绝越界与非法形态`() {
        listOf(
            "/abs/path",
            "../escape",
            "a/../../escape",
            "a\\b",
            "a//b",
            "a/",
            "",
            "a/\u0001b",
        ).forEach { bad ->
            assertThrows("应拒绝路径：$bad", IllegalArgumentException::class.java) {
                ModelFile(path = bad, size = 1, sha256 = hash('a'))
            }
        }
    }

    @Test
    fun `包内路径接受常规相对路径`() {
        listOf("model.bin", "payload/x/y.json", "a-b_c.9").forEach { good ->
            ModelFile(path = good, size = 1, sha256 = hash('a'))
        }
    }

    @Test
    fun `摘要必须是小写十六进制`() {
        assertThrows(IllegalArgumentException::class.java) {
            ModelFile(path = "a", size = 1, sha256 = hash('A')) // 大写被拒绝
        }
        assertThrows(IllegalArgumentException::class.java) {
            ModelFile(path = "a", size = 1, sha256 = "short")
        }
    }
}
