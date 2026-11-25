package com.modelshelf.core

/**
 * 模型引用：业务方声明「我要哪个模型」，共享库据此判断是否已有实体。
 *
 * `packageDigest` 是内容标识（见 [PackageContentId]），不是版本号的别名——
 * 两个不同发布批次即使版本号相同，字节不同就是两个包。
 */
data class ModelRef(
    val modelId: String,
    val compatVersion: Int,
    val packageDigest: String,
) {
    init {
        require(modelId.isNotBlank()) { "modelId 不能为空" }
        require(modelId.length <= 128) { "modelId 过长：${modelId.length}" }
        require(modelId.none { it < ' ' }) { "modelId 不能含控制字符" }
        require(compatVersion >= 0) { "compatVersion 不能为负：$compatVersion" }
        require(Sha256.isLowerHex64(packageDigest)) {
            "packageDigest 必须是小写十六进制 64 位：$packageDigest"
        }
    }

    /** 稳定字符串形式，用于日志、锁键与文件名前缀。 */
    override fun toString(): String = "$modelId@$compatVersion#$packageDigest"
}
