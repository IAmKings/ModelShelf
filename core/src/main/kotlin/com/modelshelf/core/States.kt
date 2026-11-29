package com.modelshelf.core

/**
 * 一个包在共享库里的可观察状态。
 *
 * `READY` 只由「`ready.json` 存在且清单与摘要匹配」产生；任何部分完成、
 * 校验失败或清理未完成都必须落到其他分支，不允许被读成 READY。
 */
sealed interface PackageState {

    val ref: ModelRef

    data class Ready(
        override val ref: ModelRef,
        val bytes: Long,
        val contentVerifiedAtMillis: Long,
    ) : PackageState

    data class Partial(
        override val ref: ModelRef,
        val bytesWritten: Long,
        val totalBytes: Long,
    ) : PackageState

    data class Missing(
        override val ref: ModelRef,
    ) : PackageState

    data class Deleting(
        override val ref: ModelRef,
    ) : PackageState

    data class Broken(
        override val ref: ModelRef,
        val error: LibraryError,
    ) : PackageState

    val isReady: Boolean get() = this is Ready
}

/** `ensure` 的结果。`networkBytes=0` 是 A02「第二个 App 命中已有包」的判据。 */
sealed interface EnsureResult {
    val ref: ModelRef

    data class Ready(
        override val ref: ModelRef,
        val bytes: Long,
        val networkBytes: Long,
        val resumedFromBytes: Long,
    ) : EnsureResult

    data class Failed(
        override val ref: ModelRef,
        val error: LibraryError,
    ) : EnsureResult

    /**
     * 用户暂停。已写入的字节与检查点保留，再次 `ensure` 会从断点续传；
     * 这不是失败，调用方不应把它渲染成错误。
     */
    data class Paused(
        override val ref: ModelRef,
        val bytesWritten: Long,
        val totalBytes: Long,
    ) : EnsureResult
}

/** 旧文件导入的三态（A17）。 */
sealed interface ImportResult {
    val ref: ModelRef

    /** 目标已存在同一内容，未写入任何字节。 */
    data class AlreadyCurrent(override val ref: ModelRef) : ImportResult

    /** 成功导入并提交。 */
    data class Imported(override val ref: ModelRef, val bytes: Long) : ImportResult

    /** 来源不可用或内容不符，源目录未被修改。 */
    data class Rejected(override val ref: ModelRef, val error: LibraryError) : ImportResult
}

/** 完整性校验结果。 */
sealed interface VerifyResult {
    val ref: ModelRef

    data class Valid(override val ref: ModelRef, val bytes: Long, val filesChecked: Int) : VerifyResult

    data class Invalid(override val ref: ModelRef, val error: LibraryError) : VerifyResult
}

/** 删除结果。BUSY = 仍有加载句柄；CLEANUP_PENDING = 删除中断，需重试清理。 */
sealed interface DeleteResult {
    val ref: ModelRef

    data class Deleted(override val ref: ModelRef) : DeleteResult

    data class Busy(override val ref: ModelRef, val error: LibraryError) : DeleteResult

    data class Failed(override val ref: ModelRef, val error: LibraryError) : DeleteResult
}

/** 打开模型得到的句柄。持有期间占共享包锁，`close()` 释放（A12 的判据）。 */
interface ModelHandle : AutoCloseable {
    val ref: ModelRef
    val entry: String
    val sizeBytes: Long
    val sha256: String

    /** 可直接交给推理引擎的只读描述符。调用方不得关闭它。 */
    val fileDescriptor: java.io.FileDescriptor

    /**
     * 给「只接受 fd / 路径」的原生加载器一个可直接用的描述符。
     *
     * 每次调用都新开一个只读描述符并把偏移归零（与 [fileDescriptor] 不共享偏移），
     * 生命周期跟本句柄一致：`close()` 时一并关闭，不要在外面关它。
     * 原生库只接受路径时用 [nativePath]。
     */
    fun nativeFd(): Int =
        throw LibraryException(LibraryError.of(ErrorCode.MODEL_MISSING, "该句柄实现不提供原生 fd"))

    /** `/proc/self/fd/<nativeFd>`：原生 loader 打开它读到的是文件开头，失效时间不晚于 [close]。 */
    fun nativePath(): String = "/proc/self/fd/${nativeFd()}"

    /** 从文件开头读的一份新流（不受 [fileDescriptor] 偏移影响）；由调用方关闭。 */
    fun nativeStream(): java.io.InputStream =
        throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "该句柄实现不提供原生读取流"))

    override fun close()
}

/** 诊断报告的稳定结构：可序列化、可导出、不含原始 URI。 */
data class DiagnosticReport(
    val sdkVersion: String,
    val librarySchemaVersion: Int,
    val status: StorageStatus,
    val location: StorageLocation?,
    val availableBytes: Long?,
    val packages: List<PackageState>,
    val findings: List<Finding>,
    /** 每个包在任务语义下的状态（PRD §4.3 十一态），便于接入方对齐 UI。 */
    val taskStates: List<TaskState> = packages.map { it.toTaskState() },
    /** 设备与存储能力探针；旧调用方不关心时可以忽略。 */
    val probe: ProbeInfo? = null,
    /** 共享库里的模型总字节数（已发布包之和）。 */
    val sharedBytes: Long = 0,
    /** 本 App 兼容缓存占用的字节数；未开启缓存时为 0。 */
    val cacheBytes: Long = 0,
) {
    data class Finding(
        val severity: Severity,
        val code: String,
        val message: String,
    ) {
        enum class Severity { INFO, WARN, ERROR }
    }
}
