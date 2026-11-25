package com.modelshelf.sdk.internal

import java.io.InputStream
import java.security.MessageDigest

/** 流式 SHA-256：440MB 级模型不允许整包读进内存。 */
internal object DigestHelpers {

    private const val BUFFER_SIZE = 128 * 1024

    fun sha256(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(BUFFER_SIZE)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
        return hex(digest.digest())
    }

    fun sha256Of(bytes: ByteArray): String =
        hex(MessageDigest.getInstance("SHA-256").digest(bytes))

    fun hex(bytes: ByteArray): String {
        val chars = "0123456789abcdef".toCharArray()
        val out = CharArray(bytes.size * 2)
        for (index in bytes.indices) {
            val value = bytes[index].toInt() and 0xFF
            out[index * 2] = chars[value ushr 4]
            out[index * 2 + 1] = chars[value and 0x0F]
        }
        return String(out)
    }
}
