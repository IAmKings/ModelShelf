package com.modelshelf.sdk

import com.modelshelf.core.SdkContract

/**
 * SDK 的 JVM 侧自检入口。后续任务会在这里挂 open/ensure/… 的真实实现，
 * 当前仅暴露版本信息，用于验证模块装配与 AAR 打包链路。
 */
object ModelLibrarySdk {
    /** SDK 版本号（与 :core 中契约常量保持同源）。 */
    val version: String get() = SdkContract.SDK_VERSION
}
