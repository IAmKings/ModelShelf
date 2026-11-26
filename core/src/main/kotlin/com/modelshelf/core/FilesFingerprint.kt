package com.modelshelf.core

/** 一个文件在磁盘上的廉价指纹：路径、大小、最后修改时间。 */
data class FileStamp(
    val path: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
)

/**
 * 已发布包的「未重哈希指纹」（PRD §7.2）。
 *
 * `verify()` 是逐文件 SHA-256，代价是整包读一遍；日常 `query/ensure` 需要的是
 * 「文件有没有被外部改过」的廉价判断。这里用 `(path,size,mtime)` 的规范化摘要，
 * 只在 `verify()` 成功或提交完成时写入，之后每次查询比对一次。
 *
 * 它**不能**替代 SHA-256：同大小、同 mtime 的篡改可以蒙混过关；作用是把
 * 「明显动过」的包在打开前就降级为 Broken，而不是等引擎读到一半才发现。
 */
object FilesFingerprint {

    fun of(stamps: List<FileStamp>): String {
        val sorted = stamps.sortedBy { it.path }
        val array = JsonValue.Arr(
            sorted.map { stamp ->
                JsonValue.Obj(
                    linkedMapOf(
                        "path" to JsonValue.Str(stamp.path),
                        "size" to JsonValue.Num(stamp.sizeBytes),
                        "mtime" to JsonValue.Num(stamp.lastModifiedMillis),
                    ),
                )
            },
        )
        return Sha256.ofUtf8(CanonicalJson.encode(array))
    }

    /** 便于调用方从「路径 → 修改时间」的映射拼出指纹；缺失的路径直接视为指纹不可用。 */
    fun ofFiles(files: List<ModelFile>, lastModified: Map<String, Long>): String? {
        val stamps = ArrayList<FileStamp>(files.size)
        for (file in files) {
            val mtime = lastModified[file.path] ?: return null
            stamps.add(FileStamp(file.path, file.size, mtime))
        }
        return of(stamps)
    }
}
