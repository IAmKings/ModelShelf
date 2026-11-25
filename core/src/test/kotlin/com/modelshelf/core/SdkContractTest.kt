package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SdkContractTest {

    @Test
    fun `错误码保持 15 个且无重复`() {
        assertEquals(15, SdkContract.errorCodes.size)
        assertEquals(SdkContract.errorCodes.size, SdkContract.errorCodes.toSet().size)
    }

    @Test
    fun `错误码为大写蛇形`() {
        SdkContract.errorCodes.forEach { code ->
            assertTrue("不合法错误码: $code", Regex("^[A-Z][A-Z_]*$").matches(code))
        }
    }
}
