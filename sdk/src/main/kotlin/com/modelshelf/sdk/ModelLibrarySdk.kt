package com.modelshelf.sdk

import android.content.Context
import com.modelshelf.core.SdkContract
import com.modelshelf.core.StorageLocation
import com.modelshelf.core.StorageSelection
import com.modelshelf.sdk.internal.LibraryOpener
import kotlinx.coroutines.launch

/**
 * SDK 入口。只暴露两件事：版本号与「打开一个库」。
 *
 * 刻意不做成 `object` 单例：同一个进程可能同时打开共享库与私有库（例如管理 App 的迁移流程），
 * 每次打开都是独立会话，各自持有自己的目录缓存与锁状态。
 */
/**
 * [ModelLibrarySdk.openWithConfirmation] 交给调用方确认的两类情况。
 * 只带对外标识（`location`/`libraryId`），不带真实路径。
 */
sealed interface LibraryConfirmation {

    data class ForeignEntries(
        val location: StorageLocation,
        val entries: List<String>,
    ) : LibraryConfirmation

    data class IdentityChanged(
        val location: StorageLocation,
        val storedLibraryId: String,
        val currentLibraryId: String,
    ) : LibraryConfirmation
}

object ModelLibrarySdk {

    /** SDK 版本，随 AAR 发布；诊断报告里也会带上它。 */
    val version: String = SdkContract.SDK_VERSION

    /**
     * 打开库。不会抛异常：任何失败都以 [LibraryOpen.Rejected] 返回，
     * 让调用方拿到稳定的状态与错误码（A03/A15）。
     */
    fun open(
        context: Context,
        selection: StorageSelection = StorageSelection.Auto,
    ): LibraryOpen = open(context, selection, confirmForeign = false, confirmIdentity = false)

    /** 与 [open] 二进制兼容的重载：旧 AAR 调用点不需要重新编译。 */
    fun open(
        context: Context,
        selection: StorageSelection,
        confirmForeign: Boolean,
        confirmIdentity: Boolean,
    ): LibraryOpen = open(
        context,
        selection,
        confirmForeign,
        confirmIdentity,
        allowAllFilesPath = false,
    )

    /**
     * 全盘权限零拷贝（P4）：只有显式开启且已拿到 `MANAGE_EXTERNAL_STORAGE` 才生效。
     * 单独一个五参重载，避免改动旧签名的二进制形态（契约「只增不改」）。
     */
    /**
     * 用「默认共享位置」按路径打开（仅 Android 11+ 且已获 `MANAGE_EXTERNAL_STORAGE`）。
     *
     * 和 SAF 打开返回同样的 [LibraryOpen]，库布局也一致；区别只是没有系统授权记录，
     * 卸载/撤销全盘权限后立即失效。没有权限时返回 `Rejected`，不会静默回落私有库。
     */
    fun openSharedAtDefaultPath(
        context: Context,
        volume: String = "primary",
        confirmForeign: Boolean = false,
    ): LibraryOpen = LibraryOpener.openDefaultPath(context.applicationContext, volume, confirmForeign)

    /**
     * 带确认的打开：把「问用户 → 带标志重开」的往返收进库，调用方只需要回答是/否。
     *
     * - `onConfirm` 返回 `true` 才重试，返回 `false` 时**原样返回**该 `Requires*` 结果，
     *   调用方仍可自己展示列表/延后决定。
     * - `selection` 由本方法持有并复用，调用方不需要、也不应该从 `location` 反推。
     * - `onConfirm` 可能在任意线程被调用；需要弹窗的调用方自行切主线程。
     * - 不要在持有库锁时调用；`BUSY` 语义不变。
     * - 最多重试 2 次（外来内容 + 身份各一次），超出返回最后一次结果。
     */
    suspend fun openWithConfirmation(
        context: Context,
        selection: StorageSelection = StorageSelection.Auto,
        onConfirm: suspend (LibraryConfirmation) -> Boolean,
    ): LibraryOpen {
        var confirmForeign = false
        var confirmIdentity = false
        var last: LibraryOpen = open(context, selection, confirmForeign, confirmIdentity)
        repeat(2) {
            last = when (val current = last) {
                is LibraryOpen.RequiresConfirmation -> {
                    val accepted = onConfirm(
                        LibraryConfirmation.ForeignEntries(current.location, current.foreignEntries),
                    )
                    if (!accepted) return current
                    confirmForeign = true
                    open(context, selection, confirmForeign, confirmIdentity)
                }
                is LibraryOpen.RequiresIdentityConfirmation -> {
                    val accepted = onConfirm(
                        LibraryConfirmation.IdentityChanged(
                            current.location,
                            current.storedLibraryId,
                            current.currentLibraryId,
                        ),
                    )
                    if (!accepted) return current
                    confirmIdentity = true
                    open(context, selection, confirmForeign, confirmIdentity)
                }
                else -> return current
            }
        }
        return last
    }

    fun open(
        context: Context,
        selection: StorageSelection,
        confirmForeign: Boolean,
        confirmIdentity: Boolean,
        allowAllFilesPath: Boolean,
    ): LibraryOpen {
        val opened = LibraryOpener.open(
            context.applicationContext,
            selection,
            confirmForeign,
            confirmIdentity,
            allowAllFilesPath,
        )
        autoMigrate(context.applicationContext, opened)
        return opened
    }

    /**
     * 拿到共享库后，后台把本 App 私有库里的模型搬过去。
     * 只做一次、失败只记日志：迁移是便利能力，任何问题都不能影响「库可用」这个主路径。
     */
    private fun autoMigrate(context: Context, opened: LibraryOpen) {
        val ready = opened as? LibraryOpen.Ready ?: return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            if (ready.location.kind != com.modelshelf.core.StorageKind.SHARED_TREE) {
                // 私有库：只报「可以搬」，不弹窗、不迁移；开发者看日志即可知道。
                runCatching { ready.library.upgradeOffer() }.getOrNull()?.let { offer ->
                    android.util.Log.i(
                        "MODELSDK",
                        "upgrade offer models=${offer.models} bytes=${offer.bytes} " +
                            "sharedBytes=${offer.alreadySharedBytes} benefit=${offer.benefitBytes} " +
                            "opaque=${offer.location.opaqueRootId}",
                    )
                }
                return@launch
            }
            runCatching { ready.library.migratePrivate(context) }
                .onSuccess {
                    android.util.Log.i(
                        "MODELSDK",
                        "migrate imported=${it.imported} skipped=${it.skipped} failed=${it.failed} bytes=${it.bytes}",
                    )
                }
                .onFailure { android.util.Log.w("MODELSDK", "migrate failed: ${it.message}") }
        }
    }
}
