package com.modelshelf.core

/**
 * 一个包的完整视图：磁盘状态、清单、发布时间、已核验指纹与残留的暂存字节。
 *
 * 详情页需要的东西一次给全，避免调用方拿 `query` 的结果再自己拼清单——
 * 拼出来的东西和 SDK 的判断标准就会分叉。
 */
data class PackageDetails(
    val ref: ModelRef,
    val state: PackageState,
    val taskState: TaskState,
    val manifest: PackageManifest?,
    val readyAtMillis: Long?,
    val verifiedAtMillis: Long?,
    val filesFingerprint: String?,
    /** `staging/<digest>/` 下残留的字节数；已发布包为 0。 */
    val stagingBytes: Long,
    /** 清单里所有文件的总字节数；没有清单时为 null。 */
    val totalBytes: Long?,
) {
    val files: List<ModelFile>
        get() = manifest?.files.orEmpty()

    val entry: String?
        get() = manifest?.entry
}
