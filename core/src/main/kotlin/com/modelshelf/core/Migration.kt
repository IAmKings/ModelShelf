package com.modelshelf.core

/** 迁移策略。默认把私有库里已发布的模型搬进共享库，并在成功后删掉私有副本。 */
data class MigrationPolicy(
    val enabled: Boolean = true,
    val deleteSourceAfterImport: Boolean = true,
    val maxModels: Int = 100,
) {
    init {
        require(maxModels in 1..1000) { "maxModels 必须在 1..1000" }
    }
}

/** 一条迁移记录；`state` 只有 running/completed/failed 三种。 */
data class MigrationRecord(
    val packageName: String,
    val modelId: String,
    val compatVersion: Int,
    val digest: String,
    val state: String,
    val bytes: Long = 0L,
    val totalBytes: Long = 0L,
    val error: String? = null,
    val updatedAtMillis: Long = 0L,
) {
    val fraction: Double
        get() = if (totalBytes <= 0) 0.0 else (bytes.toDouble() / totalBytes).coerceIn(0.0, 1.0)

    fun toJsonMap(): Map<String, Any?> = linkedMapOf(
        "packageName" to packageName,
        "modelId" to modelId,
        "compatVersion" to compatVersion,
        "digest" to digest,
        "state" to state,
        "bytes" to bytes,
        "totalBytes" to totalBytes,
        "error" to error,
        "updatedAtMillis" to updatedAtMillis,
    )

}

/**
 * 「私有库可以搬到共享目录」的评估结果。SDK 只报告，不弹窗、不迁移；
 * 是否提示用户、什么时候迁，由接入方决定。
 */
data class UpgradeOffer(
    val location: StorageLocation,
    val models: Int,
    val bytes: Long,
    val alreadySharedBytes: Long,
    val reason: String,
) {
    /** 搬过去真正能省下的字节；共享库里已有的同名包不算收益。 */
    val benefitBytes: Long get() = (bytes - alreadySharedBytes).coerceAtLeast(0L)
}

data class MigrationSummary(
    val imported: Int = 0,
    val skipped: Int = 0,
    val failed: Int = 0,
    val bytes: Long = 0L,
) {
    val didSomething: Boolean get() = imported > 0 || failed > 0

    companion object {
        val None = MigrationSummary()
    }
}
