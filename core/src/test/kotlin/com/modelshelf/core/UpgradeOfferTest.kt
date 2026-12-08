package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Test

class UpgradeOfferTest {

    private fun offer(bytes: Long, shared: Long) = UpgradeOffer(
        location = StorageLocation(StorageKind.SHARED_TREE, "ModelLibrary", "opaque"),
        models = 1,
        bytes = bytes,
        alreadySharedBytes = shared,
        reason = "test",
    )

    @Test
    fun `benefit 是私有字节减去共享已有`() {
        assertEquals(440L, offer(1000L, 560L).benefitBytes)
    }

    @Test
    fun `共享已有超过私有字节时 benefit 归零`() {
        assertEquals(0L, offer(100L, 500L).benefitBytes)
    }
}
