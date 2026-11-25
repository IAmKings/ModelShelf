package com.modelshelf.core

/** 推理引擎元信息。共享库不校验引擎能否运行，只把它带给调用方做兼容判断。 */
data class EngineInfo(
    val name: String,
    val version: String,
    val requiredAbis: List<String> = emptyList(),
) {
    init {
        require(name.isNotBlank()) { "engine.name 不能为空" }
        require(version.isNotBlank()) { "engine.version 不能为空" }
    }

    fun toJson(): JsonValue = JsonValue.Obj(
        linkedMapOf(
            "name" to JsonValue.Str(name),
            "version" to JsonValue.Str(version),
            "requiredAbis" to JsonValue.Arr(requiredAbis.map { JsonValue.Str(it) }),
        ),
    )
}

/**
 * 包清单。`manifest.json` 的内容模型，也用于计算内容标识。
 *
 * [files] 的顺序不参与内容标识（先按路径排序再规范化），因此清单书写顺序、
 * 设备上的目录遍历顺序都不影响 `packageDigest`。
 */
data class PackageManifest(
    val modelId: String,
    val compatVersion: Int,
    val entry: String,
    val files: List<ModelFile>,
    val engine: EngineInfo? = null,
    val schemaVersion: Int = SdkContract.PACKAGE_SCHEMA_VERSION,
) {
    init {
        require(modelId.isNotBlank()) { "modelId 不能为空" }
        require(compatVersion >= 0) { "compatVersion 不能为负" }
        require(files.isNotEmpty()) { "包内文件列表不能为空" }
        require(schemaVersion > 0) { "schemaVersion 必须为正" }
        require(schemaVersion <= SdkContract.PACKAGE_SCHEMA_VERSION) {
            "清单结构版本 $schemaVersion 高于当前 SDK 支持的 ${SdkContract.PACKAGE_SCHEMA_VERSION}"
        }
        val matches = files.filter { it.path == entry }
        require(matches.size == 1) { "entry 必须唯一命中包内文件：$entry（命中 ${matches.size} 次）" }
    }

    val entryFile: ModelFile get() = files.first { it.path == entry }

    val totalBytes: Long get() = files.sumOf { it.size }

    /** 内容标识：按路径排序后的文件数组经 RFC 8785 规范化再取 SHA-256。 */
    fun contentId(): String = PackageContentId.of(files)

    fun ref(): ModelRef = ModelRef(modelId = modelId, compatVersion = compatVersion, packageDigest = contentId())

    /** 写入清单时使用的 JSON 视图（键顺序无关紧要，读取方不依赖它）。 */
    fun toJson(): JsonValue = JsonValue.Obj(
        linkedMapOf(
            "schemaVersion" to JsonValue.Num(schemaVersion.toLong()),
            "modelId" to JsonValue.Str(modelId),
            "compatVersion" to JsonValue.Num(compatVersion.toLong()),
            "entry" to JsonValue.Str(entry),
            "totalBytes" to JsonValue.Num(totalBytes),
            "files" to JsonValue.Arr(files.sortedBy { it.path }.map { it.toJson() }),
            "engine" to (engine?.toJson() ?: JsonValue.Null),
        ),
    )
}
