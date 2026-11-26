package com.modelshelf.sdk

import android.content.Context
import com.modelshelf.core.SdkContract
import com.modelshelf.core.StorageSelection
import com.modelshelf.sdk.internal.LibraryOpener

/**
 * SDK 入口。只暴露两件事：版本号与「打开一个库」。
 *
 * 刻意不做成 `object` 单例：同一个进程可能同时打开共享库与私有库（例如管理 App 的迁移流程），
 * 每次打开都是独立会话，各自持有自己的目录缓存与锁状态。
 */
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
        confirmForeign: Boolean = false,
        confirmIdentity: Boolean = false,
    ): LibraryOpen = LibraryOpener.open(context.applicationContext, selection, confirmForeign, confirmIdentity)
}
