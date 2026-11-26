package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineCompatibilityTest {

    private val engine = EngineInfo("sherpa-onnx", "2.0.1", listOf("arm64-v8a", "armeabi-v7a"))

    @Test
    fun `ABI 有交集即兼容`() {
        assertEquals(
            EngineVerdict.Compatible,
            EngineCompatibility.check(engine, listOf("arm64-v8a", "x86_64")),
        )
    }

    @Test
    fun `ABI 无交集时给出可读原因`() {
        val verdict = EngineCompatibility.check(engine, listOf("x86", "x86_64"))
        assertTrue(verdict is EngineVerdict.Incompatible)
        val reason = (verdict as EngineVerdict.Incompatible).reason
        assertTrue(reason.contains("ABI"))
        assertTrue(reason.contains("arm64-v8a"))

        val error = EngineCompatibility.errorOrNull(verdict)
        assertNotNull(error)
        assertEquals(ErrorCode.ENGINE_INCOMPATIBLE, error!!.code)
        assertEquals(false, error.retryable)
    }

    @Test
    fun `包未声明 ABI 视为与架构无关`() {
        val universal = engine.copy(requiredAbis = emptyList())
        assertEquals(EngineVerdict.Compatible, EngineCompatibility.check(universal, emptyList()))
    }

    @Test
    fun `期望引擎名不同则拒绝`() {
        val expected = EngineInfo("tflite", "2.0.1", emptyList())
        val verdict = EngineCompatibility.check(engine, listOf("arm64-v8a"), expected)
        assertTrue((verdict as EngineVerdict.Incompatible).reason.contains("引擎不匹配"))
    }

    @Test
    fun `期望引擎版本不同则拒绝`() {
        val expected = EngineInfo("sherpa-onnx", "1.9.0", emptyList())
        val verdict = EngineCompatibility.check(engine, listOf("arm64-v8a"), expected)
        assertTrue((verdict as EngineVerdict.Incompatible).reason.contains("版本不匹配"))
    }

    @Test
    fun `期望引擎完全一致则通过`() {
        val expected = EngineInfo("Sherpa-Onnx", "2.0.1", emptyList())
        assertNull(EngineCompatibility.errorOrNull(EngineCompatibility.check(engine, listOf("arm64-v8a"), expected)))
    }

    @Test
    fun `ABI 比较忽略大小写`() {
        assertEquals(
            EngineVerdict.Compatible,
            EngineCompatibility.check(engine, listOf("ARM64-V8A")),
        )
    }
}
