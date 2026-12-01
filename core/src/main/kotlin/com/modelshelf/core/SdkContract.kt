package com.modelshelf.core

/**
 * 跨模块共享的协议常量。这里只放「契约」，不含任何 Android 依赖，
 * 便于 JVM 单测穷举取值与序列化行为。
 */
object SdkContract {
    /** SDK 自身版本，随 AAR 一起发布；写入诊断报告便于现场比对。 */
    const val SDK_VERSION: String = "0.1.0-beta.14"

    /** `sdk-library.json` 的结构版本；读取到更高版本必须返回 SCHEMA_UNSUPPORTED。 */
    const val LIBRARY_SCHEMA_VERSION: Int = 1

    /** 单包 `manifest.json` 的结构版本。 */
    const val PACKAGE_SCHEMA_VERSION: Int = 1

    /** 下载检查点 `download.json` 的结构版本。 */
    const val DOWNLOAD_SCHEMA_VERSION: Int = 1

    /** 共享目录默认品牌目录名（相对 SAF 根）：`Documents/ModelLibrary`。 */
    const val DEFAULT_BRAND_DIR: String = "ModelLibrary"

    /** 15 个稳定错误码，顺序即公开文档顺序，禁止重排。 */
    val errorCodes: List<String> = listOf(
        "DIRECTORY_AUTH_REQUIRED",
        "DIRECTORY_UNAVAILABLE",
        "UNSUPPORTED_STORAGE",
        "READ_ONLY_DIRECTORY",
        "SCHEMA_UNSUPPORTED",
        "INSUFFICIENT_SPACE",
        "NETWORK_DISALLOWED",
        "TRANSFER_FAILED",
        "HASH_MISMATCH",
        "MODEL_MISSING",
        "ENGINE_INCOMPATIBLE",
        "NON_SEEKABLE",
        "BUSY",
        "CLEANUP_PENDING",
        "IO_ERROR",
    )
}
