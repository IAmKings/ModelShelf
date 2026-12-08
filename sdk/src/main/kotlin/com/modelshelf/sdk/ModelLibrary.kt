package com.modelshelf.sdk

import com.modelshelf.core.CleanupResult
import com.modelshelf.core.DeleteResult
import com.modelshelf.core.DiagnosticReport
import com.modelshelf.core.EnsureResult
import com.modelshelf.core.ImportResult
import com.modelshelf.core.LibraryError
import com.modelshelf.core.ModelHandle
import com.modelshelf.core.EngineInfo
import com.modelshelf.core.CachePolicy
import com.modelshelf.core.CacheResult
import com.modelshelf.core.ModelRef
import com.modelshelf.core.ModelSource
import com.modelshelf.core.PackageDetails
import com.modelshelf.core.PackageState
import com.modelshelf.core.PathRequirement
import com.modelshelf.core.PathResult
import com.modelshelf.core.MigrationPolicy
import com.modelshelf.core.MigrationRecord
import com.modelshelf.core.MigrationSummary
import com.modelshelf.core.UpgradeOffer
import com.modelshelf.core.ProbeInfo
import com.modelshelf.core.StorageLocation
import com.modelshelf.core.StorageStatus
import com.modelshelf.core.TransferProgress
import com.modelshelf.core.TelemetryEvent
import com.modelshelf.core.TelemetryPolicy
import com.modelshelf.core.TransferPolicy
import com.modelshelf.core.VerifyResult
import kotlinx.coroutines.flow.Flow

/**
 * 共享模型库的唯一公开门面。
 *
 * 所有方法都可能因容器存储的瞬时状态失败，因此返回结构化的结果类型而不是抛异常；
 * 只有 [openModel] 因为要给出可用句柄而抛 [com.modelshelf.core.LibraryException]。
 *
 * 线程约定：方法本身可以在任意线程调用；阻塞 IO 在内部切到 `Dispatchers.IO`。
 */
interface ModelLibrary {

    val location: StorageLocation

    val status: StorageStatus

    /** 当前状态查询：`READY` 只由完整且校验通过的已发布包产生。 */
    fun query(ref: ModelRef): PackageState

    /** 订阅状态变化。轮询实现（默认 500ms），首个值立即发出。 */
    fun observe(ref: ModelRef): Flow<PackageState>

    /**
     * 保证包可用；已就绪时不得产生任何网络请求（A02 判据）。
     *
     * [control] 非空时可在传输中暂停：返回 [EnsureResult.Paused] 并保留检查点，
     * 再次调用本方法即续传。暂停不是错误。
     */
    suspend fun ensure(
        ref: ModelRef,
        source: ModelSource,
        policy: TransferPolicy = TransferPolicy(),
        control: TransferControl? = null,
    ): EnsureResult

    /**
     * 与四参数版本相同，但会在传输过程中回报进度（issue #2：不要再让调用方 500ms 轮询）。
     *
     * [onProgress] 在 IO 线程被调用，按「每 1 MiB 或切换文件」节流；开始、暂停、完成各回报一次。
     * 默认实现忽略回调、退化为四参数版本，老实现与老调用方都不受影响。
     */
    suspend fun ensure(
        ref: ModelRef,
        source: ModelSource,
        policy: TransferPolicy,
        control: TransferControl?,
        onProgress: ((TransferProgress) -> Unit)?,
    ): EnsureResult = ensure(ref, source, policy, control)

    /** 从旧版本私有目录导入（三态见 [ImportResult]）。 */
    /**
     * 给「只能读文件路径」的引擎准备一份私有缓存。
     *
     * 默认 [CachePolicy.Disabled]：一个字节都不写。打开后同一内容只复制一次，
     * 之后命中直接返回路径（`reused = true`）。
     */
    /**
     * 按体积自动决定是否缓存（见 [CachePolicy.forModel]）：大于 64 MiB 且空间够才复制，
     * 上限取「2 × 模型字节」与「可用空间 10%」的较小者。需要精确控制时用下面的重载。
     */
    fun cache(ref: ModelRef): CacheResult = CacheResult.Disabled

    fun cache(ref: ModelRef, policy: CachePolicy = CachePolicy.Disabled): CacheResult = CacheResult.Disabled

    /**
     * 预估「给引擎一个绝对路径」要付多少代价。放在用户点「加载模型」之前调用，
     * 用来决定是否弹「需要复制 X MB」或「去授予全盘权限」。
     */
    fun pathRequirement(ref: ModelRef, files: List<String>? = null): PathRequirement? = null

    /**
     * 取一个可以直接喂给路径型引擎的绝对路径。
     *
     * - 有全盘访问权限：返回共享实体的路径，零拷贝；
     * - 没有：按 [files] 子集（null 为整包）复制到本 App 私有目录，空间不足返回 `NeedsSpace`；
     * - 阻塞操作，请在 IO 线程调用；[onProgress] 会收到（已复制字节，总字节）。
     */
    fun pathFor(
        ref: ModelRef,
        files: List<String>? = null,
        onProgress: ((Long, Long) -> Unit)? = null,
    ): PathResult = PathResult.Disabled("当前实现不支持路径访问")

    suspend fun import(
        ref: ModelRef,
        source: LegacySource,
        deleteSourceAfterImport: Boolean = false,
    ): ImportResult

    /** 打开模型文件句柄；持有共享包锁直到 [ModelHandle.close]。 */
    fun openModel(ref: ModelRef): ModelHandle

    /**
     * 打开模型并校验引擎兼容性（PRD §4.1）。[requirements] 为空时只校验 ABI；
     * 不匹配抛 `ENGINE_INCOMPATIBLE`，不会返回一个「打开了但引擎吃不下」的句柄。
     */
    fun openModel(ref: ModelRef, requirements: EngineInfo?): ModelHandle = openModel(ref)

    /**
     * 打开包内任意一个已声明文件（issue #2）：`relativePath` 必须是清单 `files[].path` 之一，
     * 返回的句柄与 [openModel] 一样持共享锁、支持 `nativeFd()`。
     *
     * 包里的 `entry` 只是默认入口，不是唯一可访问的文件（多文件模型需要 `tokens.txt` 之类）。
     */
    fun openFile(ref: ModelRef, relativePath: String): ModelHandle =
        throw com.modelshelf.core.LibraryException(
            com.modelshelf.core.LibraryError.of(
                com.modelshelf.core.ErrorCode.MODEL_MISSING,
                "当前实现不支持按文件打开：$relativePath",
            ),
        )

    /** 列出当前库内所有包状态。 */
    fun list(): List<PackageState>

    /** 逐文件校验 SHA-256 并核对内容标识。 */
    fun verify(ref: ModelRef): VerifyResult

    /** 删除包；仍有加载句柄时返回 `Busy`。 */
    fun delete(ref: ModelRef): DeleteResult

    /** 结构化诊断：位置、空间、包状态、能力探针、异常发现。报告可直接导出（不含原始 URI）。 */
    fun diagnose(): DiagnosticReport

    /**
     * 清理本库的残留：中断的下载目录、删到一半的包。
     *
     * 只动 `staging/` 与带 `delete.pending` 的包；共享目录里的其他文件不碰。
     * 拿不到锁的条目跳过并计入 [CleanupResult.skipped]。
     */
    fun cleanup(): CleanupResult = CleanupResult.None

    /** 读出共享目录里各 App 写下的能力探针（W2-07），按写入时间倒序。 */
    fun probes(): List<ProbeInfo> = emptyList()

    /**
     * 把**本 App 自己的**私有库（`filesDir/<brand>`）里已发布的模型搬进这个共享库。
     *
     * 跨 App 读别人的私有目录在 Android 上做不到，所以迁移只能由持有私有库的那个 App 发起；
     * 接入方拿共享授权后调用一次即可，SDK 负责校验、提交与清理。
     */
    /**
     * 当前以私有库打开、但本 App 已持有共享目录写授权时，返回那个可升级的位置。
     *
     * 只给对外标识（kind/displayName/opaqueRootId），不带 URI 或路径；调用方若自己持有
     * 持久授权，可从 `contentResolver.persistedUriPermissions` 取到对应的 tree URI。
     * 默认返回 null，第三方实现不需要关心。
     */
    fun pendingSharedUpgrade(): StorageLocation? = null

    /**
     * 评估「私有库能否搬到共享目录」。只读：不写、不迁、不申请权限。
     * 私有库且存在有效写授权时返回非空；其余情况 null。
     */
    suspend fun upgradeOffer(): UpgradeOffer? = null

    /**
     * 把私有库搬到共享目录，并按包回调进度（复用 [MigrationRecord]，含 fraction）。
     * 与 [migratePrivate] 的区别：本方法在**私有会话**里即可调用，内部自己拿共享授权。
     */
    suspend fun migrateToShared(
        policy: MigrationPolicy = MigrationPolicy(),
        onProgress: ((MigrationRecord) -> Unit)? = null,
    ): MigrationSummary = MigrationSummary.None

    suspend fun migratePrivate(
        context: android.content.Context,
        policy: MigrationPolicy = MigrationPolicy(),
        onProgress: ((MigrationRecord) -> Unit)? = null,
    ): MigrationSummary = MigrationSummary.None

    /** 共享库里的迁移记录（按时间倒序），用于中心 App 展示各接入方的迁移进度。 */
    fun migrations(): List<MigrationRecord> = emptyList()

    /**
     * 本地匿名遥测（默认关闭，见 [configureTelemetry]）。只记录操作、摘要前缀、
     * 字节数、耗时与稳定错误码；不含包名、URI、模型名与路径，也不联网。
     */
    fun telemetry(): List<TelemetryEvent> = emptyList()

    /** 打开/关闭匿名遥测并设置环形缓冲上限；返回是否生效。 */
    fun configureTelemetry(policy: TelemetryPolicy): Boolean = false

    /** 清空本地遥测。 */
    fun clearTelemetry(): Boolean = false

    /**
     * 包的完整详情（W2-04）：状态、清单、发布时间、已核验指纹、暂存残留。
     *
     * 与 [query] 的区别是它连未知包（只有 staging 或什么都没有）也返回，
     * 详情页需要先展示「这个模型还没下载」而不是 null。
     */
    fun details(ref: ModelRef): PackageDetails? = null

    /**
     * 读出库里所有进行中的传输进度（W2-05）。
     *
     * 数据来自 `staging/<digest>/download.json`，因此别的 App 正在下载时这里也能看到；
     * 是否「还活着」由调用方按 [TransferProgress.updatedAtMillis] 判断，SDK 不猜。
     */
    fun progresses(): List<TransferProgress> = emptyList()

    /**
     * 释放本次会话持有的资源（目录缓存、未关闭的句柄）。
     *
     * 关闭后的调用方不应继续使用本实例；再次 `open` 会得到新的会话。
     * 已持久化的包不受影响。
     */
    fun close()

    /** 读取库根下的共享模型策略；不存在或不可解析时返回 null。 */
    fun policy(): com.modelshelf.core.ModelPolicy? = null

    /**
     * 写入共享模型策略（中心 App 用），成功返回 true。
     * `updatedAtMillis` 与 `updatedBy` 由实现填充；这是一份建议，SDK 不会据此拒绝 [ensure]。
     */
    fun savePolicy(policy: com.modelshelf.core.ModelPolicy): Boolean = false
}

/** 旧版本遗留文件的位置：一个可访问的目录树或私有目录。 */
/**
 * 旧版本模型的来源。两种形态：
 * - [SharedTree]：别的 App 留在共享目录里的旧目录（用户显式挑选）；
 * - [AppPrivate]：本 App 私有目录里的旧版布局，路径相对 `filesDir`，用于「迁移到共享库」。
 */
sealed interface LegacySource {

    data class SharedTree(val treeUri: String) : LegacySource

    data class AppPrivate(val relativePath: String) : LegacySource
}

/** `open` 的结果。失败时也要给出状态与错误码，调用方据此渲染指引而不是猜测。 */
sealed interface LibraryOpen {

    data class Ready(
        val library: ModelLibrary,
        val location: StorageLocation,
        val status: StorageStatus,
    ) : LibraryOpen

    data class Rejected(
        val status: StorageStatus,
        val error: LibraryError,
    ) : LibraryOpen

    /**
     * 目录里已有不属于本 SDK 的内容，且没有库标记。PRD §2.1 要求先问用户，
     * 而不是直接在别人的目录里建 `locks/packages/staging`。
     */
    data class RequiresConfirmation(
        val location: StorageLocation,
        val foreignEntries: List<String>,
    ) : LibraryOpen

    /**
     * 同一个目录重新授权后，库身份与上次记录不一致。PRD §2.2 要求先让用户确认，
     * 确认后带 `confirmIdentity = true` 重新打开即可继续；只有 [libraryId] 是对外标识，
     * 不暴露真实路径。
     */
    data class RequiresIdentityConfirmation(
        val location: StorageLocation,
        val storedLibraryId: String,
        val currentLibraryId: String,
    ) : LibraryOpen
}
