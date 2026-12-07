package com.modelshelf.core

/**
 * 共享库目录布局（相对库根）。所有模块只允许通过这些构造器拼路径，
 * 避免某一处手写字符串导致 A18「无关文件不动」被破坏。
 */
object LibraryLayout {

    const val LIBRARY_JSON: String = "sdk-library.json"
    const val LIBRARY_LOCK: String = "sdk-library.lock"
    const val LOCKS_DIR: String = "locks"
    const val PACKAGES_DIR: String = "packages"
    const val STAGING_DIR: String = "staging"

    const val MANIFEST_JSON: String = "manifest.json"
    const val READY_JSON: String = "ready.json"
    const val DELETE_PENDING: String = "delete.pending"
    const val DOWNLOAD_JSON: String = "download.json"

    /** 中心 App 写入、所有接入方读取的共享模型策略。 */
    const val POLICY_JSON: String = "models.policy.json"
    const val PAYLOAD_DIR: String = "payload"

    /** 各 App 写下的能力探针；文件名带写入者短标识，同一台设备可以有多份。 */
    const val PROBES_DIR = "probes"
    const val MIGRATIONS_DIR = "migrations"

    fun migrationFile(writerTag: String, digest: String) =
        "$MIGRATIONS_DIR/${writerTag.take(40).replace('/', '_')}-${digest.take(8)}.json"

    fun probeFile(probeId: String, writerTag: String): String = "$PROBES_DIR/$probeId-$writerTag.json"

    fun lockFile(packageDigest: String): String = "$LOCKS_DIR/$packageDigest.lock"

    fun packageDir(packageDigest: String): String = "$PACKAGES_DIR/$packageDigest"

    fun packageManifest(packageDigest: String): String = "${packageDir(packageDigest)}/$MANIFEST_JSON"

    fun packageReady(packageDigest: String): String = "${packageDir(packageDigest)}/$READY_JSON"

    fun packageDeletePending(packageDigest: String): String =
        "${packageDir(packageDigest)}/$DELETE_PENDING"

    fun packagePayload(packageDigest: String): String = "${packageDir(packageDigest)}/$PAYLOAD_DIR"

    fun packageEntry(packageDigest: String, entry: String): String = "${packagePayload(packageDigest)}/$entry"

    fun stagingDir(packageDigest: String): String = "$STAGING_DIR/$packageDigest"

    fun stagingDownload(packageDigest: String): String = "${stagingDir(packageDigest)}/$DOWNLOAD_JSON"

    fun stagingPayload(packageDigest: String): String = "${stagingDir(packageDigest)}/$PAYLOAD_DIR"

    fun stagingEntry(packageDigest: String, entry: String): String =
        "${stagingPayload(packageDigest)}/$entry"

    /** 布局里所有由库自己创建的一级条目，用于「只清理自己的东西」的判断。 */
    val rootEntries: Set<String> = setOf(
        LIBRARY_JSON,
        LIBRARY_LOCK,
        POLICY_JSON,
        LOCKS_DIR,
        PACKAGES_DIR,
        STAGING_DIR,
        PROBES_DIR,
        MIGRATIONS_DIR,
    )
}

/** 存储选择：共享树 / App 私有 / 自动。URI 以字符串表达，`:core` 不依赖 Android。 */
sealed interface StorageSelection {
    data class SharedTree(val treeUri: String) : StorageSelection

    data object AppPrivate : StorageSelection

    data object Auto : StorageSelection
}

enum class StorageKind { SHARED_TREE, APP_PRIVATE }

/**
 * 库位置。**不携带原始 URI**：诊断报告与日志里只出现 [opaqueRootId]，
 * 避免把用户目录结构或带签名的 URI 写进可导出的报告（A19）。
 */
data class StorageLocation(
    val kind: StorageKind,
    val displayName: String,
    val opaqueRootId: String,
) {
    companion object {
        fun opaqueId(rawUri: String): String = Sha256.ofUtf8("modelshelf-root:$rawUri").take(16)
    }
}

enum class StorageStatus {
    /** 从未配置过共享目录。 */
    UNCONFIGURED,

    /** 配置过，但持久授权已丢失（卸载重装、用户撤销、清理数据）。 */
    AUTH_REQUIRED,

    /** 目录当前不可达（外部存储卸载、云盘提供方离线）。 */
    UNAVAILABLE,

    /** 提供方能力不足（不支持随机写/锁/子目录），不允许降级冒充可用。 */
    UNSUPPORTED,

    AVAILABLE,
    ;
}

/** 传输策略：由业务方声明，SDK 严格执行，不做「偷偷放行」。 */
data class TransferPolicy(
    val allowMeteredNetwork: Boolean = true,
    val requireChargingOnly: Boolean = false,
    /** 单次传输允许消耗的最大字节数（含续传已写入部分之外的网络字节）。 */
    val maxNetworkBytes: Long? = null,
    /** 失败重试的退避曲线；默认 1s → 2s → 4s → 8s → 16s，封顶 30s。 */
    val retry: RetryPolicy = RetryPolicy(),
)

/** 模型来源：HTTP 清单地址 + 可选包直链。 */
data class ModelSource(
    val manifestUrl: String,
    val expectedDigest: String? = null,
    /**
     * 附加到清单与文件请求上的头（如 `Authorization: Bearer hf_xxx`）。
     * 地址与令牌都不写进清单/policy；日志里只记「带/不带鉴权」。
     */
    val headers: Map<String, String> = emptyMap(),
)
