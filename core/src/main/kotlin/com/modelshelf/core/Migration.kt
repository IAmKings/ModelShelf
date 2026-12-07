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
