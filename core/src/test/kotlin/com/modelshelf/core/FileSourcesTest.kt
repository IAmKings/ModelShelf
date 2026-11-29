package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileSourcesTest {

    private val manifest = "https://github.com/IAmKings/ModelShelf/releases/download/models-v1/manifest.json"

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
}
