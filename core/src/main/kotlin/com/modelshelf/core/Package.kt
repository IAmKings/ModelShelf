package com.modelshelf.core

import java.security.MessageDigest

/** SHA-256 工具。集中实现，避免各处对大小写与编码的口径不一致。 */
object Sha256 {

    const val HEX_LENGTH: Int = 64

    private val HEX = "0123456789abcdef".toCharArray()

    fun of(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val out = CharArray(HEX_LENGTH)
        for (index in digest.indices) {
            val value = digest[index].toInt() and 0xFF
            out[index * 2] = HEX[value ushr 4]
            out[index * 2 + 1] = HEX[value and 0x0F]
        }
        return String(out)
    }

    fun ofUtf8(text: String): String = of(text.toByteArray(Charsets.UTF_8))

    fun isLowerHex64(value: String): Boolean {
        if (value.length != HEX_LENGTH) return false
        return value.all { it in '0'..'9' || it in 'a'..'f' }
    }
}

/** 包内单个文件条目。路径是包内相对路径，校验规则与存储布局一致。 */
data class ModelFile(
    val path: String,
    val size: Long,
    val sha256: String,
    /** 单源地址（beta.10 契约）；与 [urls] 同时存在时以 [urls] 为准。 */
    val url: String? = null,
    /** 有序多源地址（beta.11）：按顺序尝试，全部失败才算该文件失败。 */
    val urls: List<String> = emptyList(),
) {
    init {
        require(isSafeRelativePath(path)) { "非法的包内路径：$path" }
        require(size >= 0) { "文件大小不能为负：$size" }
        require(Sha256.isLowerHex64(sha256)) { "文件摘要必须是小写十六进制 64 位：$sha256" }
    }

    fun toJson(): JsonValue = JsonValue.Obj(
        linkedMapOf<String, JsonValue>(
            "path" to JsonValue.Str(path),
            "sha256" to JsonValue.Str(sha256),
            "size" to JsonValue.Num(size),
        ).apply {
            if (urls.isNotEmpty()) put("urls", JsonValue.Arr(urls.map { JsonValue.Str(it) }))
            else url?.let { put("url", JsonValue.Str(it)) }
        },
    )

    companion object {
        /**
         * 包内路径只允许 `/` 分隔的相对路径：拒绝绝对路径、`..`、反斜杠、控制字符与空段，
         * 否则同一个清单在不同平台可能指向共享目录之外。
         */
        fun isSafeRelativePath(path: String): Boolean {
            if (path.isEmpty() || path.length > 512) return false
            if (path.startsWith("/") || path.endsWith("/")) return false
            if (path.contains('\\') || path.contains('\u0000')) return false
            if (path.any { it < ' ' }) return false
            return path.split('/').none { it.isEmpty() || it == "." || it == ".." }
        }
    }
}

/**
 * 包内容标识：把文件列表按路径排序后序列化成规范化 JSON，再取 SHA-256。
 * 与文件系统的遍历顺序、清单书写顺序无关（A18 的稳定性判据）。
 */
object PackageContentId {

    fun of(files: List<ModelFile>): String {
        require(files.isNotEmpty()) { "包内容不能为空" }
        val sorted = files.sortedBy { it.path }
        val duplicates = sorted.zipWithNext().filter { (a, b) -> a.path == b.path }
        require(duplicates.isEmpty()) {
            "包内路径重复：" + duplicates.joinToString { it.first.path }
        }
        // 摘要输入必须只含 path/size/sha256：加 urls/url 不能让已发布包的 digest 变化
        val array = JsonValue.Arr(
            sorted.map { file ->
                JsonValue.Obj(
                    linkedMapOf(
                        "path" to JsonValue.Str(file.path),
                        "sha256" to JsonValue.Str(file.sha256),
                        "size" to JsonValue.Num(file.size),
                    ),
                )
            },
        )
        return Sha256.ofUtf8(CanonicalJson.encode(array))
    }
}
