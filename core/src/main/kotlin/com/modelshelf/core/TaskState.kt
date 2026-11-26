package com.modelshelf.core

/**
 * PRD §4.3 的任务态：描述「一次操作或一个包在用户视角走到哪一步」。
 *
 * 与 [PackageState] 的分工：`PackageState` 是**磁盘事实**（目录里有什么、可不可信），
 * `TaskState` 是**用户可感知的进度**（在排队、在下载、在校验、被拒、丢了权限）。
 * 两者不合并——磁盘态要稳定可缓存，任务态要能被 UI、队列、诊断、遥测同时展示。
 *
 * [code] 是稳定字符串，会出现在诊断报告与遥测里，改动等同于改契约。
 */
sealed interface TaskState {

    val ref: ModelRef

    /** 稳定的大写蛇形码，与 PRD §4.3 的十一态一一对应。 */
    val code: String

    /** 供诊断报告、队列文件、遥测共用的规范化结构；字段只增不改。 */
    fun toJson(): JsonValue

    data class Queued(
        override val ref: ModelRef,
        val position: Int = 0,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { put("position", JsonValue.Num(position.toLong())) }

        companion object { const val CODE = "QUEUED" }
    }

    data class Downloading(
        override val ref: ModelRef,
        val bytesWritten: Long,
        val totalBytes: Long,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) {
            put("bytesWritten", JsonValue.Num(bytesWritten))
            put("totalBytes", JsonValue.Num(totalBytes))
        }

        companion object { const val CODE = "DOWNLOADING" }
    }

    data class Paused(
        override val ref: ModelRef,
        val bytesWritten: Long,
        val totalBytes: Long,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) {
            put("bytesWritten", JsonValue.Num(bytesWritten))
            put("totalBytes", JsonValue.Num(totalBytes))
        }

        companion object { const val CODE = "PAUSED" }
    }

    data class Verifying(
        override val ref: ModelRef,
        val bytesChecked: Long,
        val totalBytes: Long,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) {
            put("bytesChecked", JsonValue.Num(bytesChecked))
            put("totalBytes", JsonValue.Num(totalBytes))
        }

        companion object { const val CODE = "VERIFYING" }
    }

    data class Ready(
        override val ref: ModelRef,
        val bytes: Long,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { put("bytes", JsonValue.Num(bytes)) }

        companion object { const val CODE = "READY" }
    }

    data class Incompatible(
        override val ref: ModelRef,
        val reason: String,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { put("reason", JsonValue.Str(reason)) }

        companion object { const val CODE = "INCOMPATIBLE" }
    }

    data class AccessLost(
        override val ref: ModelRef,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { /* 无附加字段 */ }

        companion object { const val CODE = "ACCESS_LOST" }
    }

    data class Missing(
        override val ref: ModelRef,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { /* 无附加字段 */ }

        companion object { const val CODE = "MISSING" }
    }

    data class Deleting(
        override val ref: ModelRef,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { /* 无附加字段 */ }

        companion object { const val CODE = "DELETING" }
    }

    data class Broken(
        override val ref: ModelRef,
        val error: LibraryError,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { put("error", error.toJson()) }

        companion object { const val CODE = "BROKEN" }
    }

    data class Failed(
        override val ref: ModelRef,
        val error: LibraryError,
    ) : TaskState {
        override val code: String get() = CODE
        override fun toJson(): JsonValue = base(this) { put("error", error.toJson()) }

        companion object { const val CODE = "FAILED" }
    }

    companion object {
        /** PRD §4.3 的规定顺序；新增状态只能追加，不能重排。 */
        val codes: List<String> = listOf(
            Queued.CODE,
            Downloading.CODE,
            Paused.CODE,
            Verifying.CODE,
            Ready.CODE,
            Incompatible.CODE,
            AccessLost.CODE,
            Missing.CODE,
            Deleting.CODE,
            Broken.CODE,
            Failed.CODE,
        )
    }
}

/**
 * 共用外壳：`code` + `ref` 一定存在，子类只补自己的字段。
 * 用可变 map 构建，避免每层重复 `Obj(mapOf(...))`。
 */
private inline fun TaskState.base(state: TaskState, extra: MutableMap<String, JsonValue>.() -> Unit): JsonValue {
    val fields = linkedMapOf<String, JsonValue>(
        "code" to JsonValue.Str(state.code),
        "ref" to JsonValue.Str(state.ref.toString()),
    )
    fields.extra()
    return JsonValue.Obj(fields)
}

/** 磁盘态 → 任务态的单一映射。`Partial` 在用户视角就是「已暂停/未完成」，不是失败。 */
fun PackageState.toTaskState(): TaskState = when (this) {
    is PackageState.Ready -> TaskState.Ready(ref, bytes)
    is PackageState.Partial -> TaskState.Paused(ref, bytesWritten, totalBytes)
    is PackageState.Missing -> TaskState.Missing(ref)
    is PackageState.Deleting -> TaskState.Deleting(ref)
    is PackageState.Broken ->
        if (error.code == ErrorCode.DIRECTORY_AUTH_REQUIRED) TaskState.AccessLost(ref)
        else TaskState.Broken(ref, error)
}

/** 传输回复 → 任务态。`EnsureResult` 是操作结果，映射后可直接进队列/日志。 */
fun EnsureResult.toTaskState(): TaskState = when (this) {
    is EnsureResult.Ready -> TaskState.Ready(ref, bytes)
    is EnsureResult.Failed -> TaskState.Failed(ref, error)
    is EnsureResult.Paused -> TaskState.Paused(ref, bytesWritten, totalBytes)
}
