package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileSourcesTest {

    private val manifest = "https://github.com/IAmKings/ModelShelf/releases/download/models-v1/manifest.json"

    @Test
    fun `urls 保持顺序且 url 等价于单元素`() {
        val multi = FileSources.candidates("https://host/m/manifest.json", "a.bin", listOf("https://m1/a", "https://m2/a"), null)
        assertEquals(listOf("https://m1/a", "https://m2/a"), multi.filterIsInstance<FileSources.Resolution.Ok>().map { it.url })
        val single = FileSources.candidates("https://host/m/manifest.json", "a.bin", emptyList(), "https://m1/a")
        assertEquals(1, single.size)
        assertEquals("https://m1/a", (single[0] as FileSources.Resolution.Ok).url)
    }

    @Test
    fun `没有地址时回落到清单目录`() {
        val list = FileSources.candidates("https://host/m/manifest.json", "dir/a.bin", emptyList(), null)
        assertEquals("https://host/m/dir/a.bin", (list.single() as FileSources.Resolution.Ok).url)
    }

    @Test
    fun `非法地址保留为 Rejected 而不是丢弃`() {
        val list = FileSources.candidates(
            "https://host/m/manifest.json", "a.bin",
            listOf("http://example.com/a.bin", "https://ok/a.bin"), null,
        )
        assertTrue(list[0] is FileSources.Resolution.Rejected)
        assertTrue(list[1] is FileSources.Resolution.Ok)
    }

    @Test
    fun `重复地址去重且保序`() {
        val list = FileSources.candidates(
            "https://host/m/manifest.json", "a.bin",
            listOf("https://m1/a", "https://m1/a", "https://m2/a"), null,
        )
        assertEquals(2, list.size)
    }

    @Test
    fun relativePathJoinsManifestDirectory() {
        val resolved = FileSources.resolve(manifest, "model.int8.onnx", null)
        assertTrue(resolved is FileSources.Resolution.Ok)
        assertEquals(
            "https://github.com/IAmKings/ModelShelf/releases/download/models-v1/model.int8.onnx",
            (resolved as FileSources.Resolution.Ok).url,
        )
    }

    @Test
    fun absoluteHttpsIsAccepted() {
        val url = "https://huggingface.co/csukuangfj/sherpa-onnx-sense-voice/model.int8.onnx"
        assertEquals(FileSources.Resolution.Ok(url), FileSources.resolve(manifest, "model.int8.onnx", url))
        assertNull(FileSources.validate(url))
    }

    @Test
    fun loopbackHttpIsAcceptedForMockServer() {
        assertNull(FileSources.validate("http://127.0.0.1:8080/models/smoke-tiny/1/weights.bin"))
        assertNull(FileSources.validate("http://localhost:8080/x"))
    }

    @Test
    fun publicHttpIsRejected() {
        val reason = FileSources.validate("http://example.com/model.onnx")
        assertTrue(reason != null && reason.contains("https"))
    }

    @Test
    fun otherSchemesAreRejected() {
        assertTrue(FileSources.validate("ftp://example.com/a.bin")!!.contains("https"))
        assertTrue(FileSources.validate("file:///sdcard/a.bin")!!.contains("https"))
    }

    @Test
    fun credentialsAreRejected() {
        assertTrue(FileSources.validate("https://user:pass@example.com/a.bin")!!.contains("用户名"))
    }

    @Test
    fun fragmentIsRejected() {
        assertTrue(FileSources.validate("https://example.com/a.bin#frag")!!.contains("fragment"))
    }

    @Test
    fun invalidOverrideBecomesRejected() {
        val rejected = FileSources.resolve(manifest, "a.bin", "http://example.com/a.bin")
        assertTrue(rejected is FileSources.Resolution.Rejected)
        assertEquals("http://example.com/a.bin", (rejected as FileSources.Resolution.Rejected).url)
    }

    @Test
    fun blankOverrideFallsBackToRelative() {
        val resolved = FileSources.resolve(manifest, "tokens.txt", "   ")
        assertEquals(
            "https://github.com/IAmKings/ModelShelf/releases/download/models-v1/tokens.txt",
            (resolved as FileSources.Resolution.Ok).url,
        )
    }

    @Test
    fun `镜像默认排在原地址之后`() {
        val list = FileSources.candidates(
            "https://host/m/manifest.json", "a.bin", listOf("https://huggingface.co/r/resolve/main/a.bin"), null,
            mirrors = listOf("https://hf-mirror.com"),
        )
        assertEquals(
            listOf(
                "https://huggingface.co/r/resolve/main/a.bin",
                "https://hf-mirror.com/r/resolve/main/a.bin",
            ),
            list.map { (it as FileSources.Resolution.Ok).url },
        )
    }

    @Test
    fun `preferMirror 时镜像提前且保留原地址回落`() {
        val list = FileSources.candidates(
            "https://host/m/manifest.json", "a.bin", listOf("https://huggingface.co/r/resolve/main/a.bin"), null,
            mirrors = listOf("https://hf-mirror.com"), preferMirror = true,
        )
        assertEquals(
            listOf(
                "https://hf-mirror.com/r/resolve/main/a.bin",
                "https://huggingface.co/r/resolve/main/a.bin",
            ),
            list.map { (it as FileSources.Resolution.Ok).url },
        )
    }

    @Test
    fun `非法镜像保留为 Rejected 不污染原地址`() {
        val list = FileSources.candidates(
            "https://host/m/manifest.json", "a.bin", listOf("https://huggingface.co/r/a.bin"), null,
            mirrors = listOf("http://mirror.example.com"),
        )
        assertEquals("https://huggingface.co/r/a.bin", (list[0] as FileSources.Resolution.Ok).url)
        assertTrue(list[1] is FileSources.Resolution.Rejected)
    }

    @Test
    fun `镜像前缀与自身重复时去重`() {
        val list = FileSources.candidates(
            "https://host/m/manifest.json", "a.bin", listOf("https://host/m/a.bin"), null,
            mirrors = listOf("https://host"),
        )
        assertEquals(1, list.size)
    }
}
