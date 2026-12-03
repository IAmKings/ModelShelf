package com.modelshelf.core

/**
 * 由中心 App 写入、所有接入方读取的模型策略。
 *
 * 这只是「事实」，不是开关：SDK 不会因为 `enabled = false` 拒绝 `ensure`，
 * 是否使用由业务自己决定（见 docs/api_contract）。
 */
data class ModelPolicy(
    val schemaVersion: Int = 1,
    val updatedAtMillis: Long = 0L,
    val updatedBy: String = "",
    val models: Map<String, ModelRule> = emptyMap(),
) {
    fun rule(modelId: String): ModelRule? = models[modelId]
}

data class ModelRule(
    val enabled: Boolean = true,
    val defaultCompatVersion: Int? = null,
    val mirrors: List<String> = emptyList(),
    /** true 时镜像排在清单地址之前；默认 false，镜像只作失败回落。 */
    val preferMirror: Boolean = false,
) {
    init {
        require(defaultCompatVersion == null || defaultCompatVersion > 0) {
            "defaultCompatVersion 必须为正数"
        }
        require(mirrors.size <= 5) { "镜像最多 5 条" }
    }
}
