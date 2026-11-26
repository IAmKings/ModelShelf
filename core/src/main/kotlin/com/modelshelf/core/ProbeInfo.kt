package com.modelshelf.core

/**
 * 设备与存储能力探针（PRD §3.2「诊断探针」）。
 *
 * 这些事实决定了「共享目录到底能不能用」：能不能写、能不能随机访问、能不能加锁、
 * 系统版本与 ABI 是什么。探针 ID 是这些**稳定能力事实**的摘要（不含余量——它随时在变），
 * 便于两次诊断之间比对「是不是同一套环境」，而不必把原始 URI 或路径放进报告。
 */
data class ProbeInfo(
    val probeId: String,
    val capturedAtMillis: Long,
    val sdkVersion: String,
    val apiLevel: Int,
    val supportedAbis: List<String>,
    val storageKind: String,
    val displayName: String,
    val opaqueRootId: String,
    val writable: Boolean,
    val seekable: Boolean,
    val lockSupported: Boolean,
    val availableBytes: Long?,
    /** 写入这条探针的包名；用于「哪个 App 在这个目录上跑过」。 */
    val writer: String = "",
) {
    fun toJsonMap(): Map<String, Any?> = mapOf(
        "probeId" to probeId,
        "capturedAtMillis" to capturedAtMillis,
        "sdkVersion" to sdkVersion,
        "apiLevel" to apiLevel,
        "supportedAbis" to supportedAbis,
        "storageKind" to storageKind,
        "displayName" to displayName,
        "opaqueRootId" to opaqueRootId,
        "writable" to writable,
        "seekable" to seekable,
        "lockSupported" to lockSupported,
        "availableBytes" to availableBytes,
        "writer" to writer,
    )
}
