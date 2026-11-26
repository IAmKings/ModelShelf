package com.modelshelf.core

/** 引擎兼容判定的结果。 */
sealed interface EngineVerdict {
    object Compatible : EngineVerdict

    /** [reason] 是给用户看的一句话，错误码固定为 `ENGINE_INCOMPATIBLE`。 */
    data class Incompatible(val reason: String) : EngineVerdict
}

/**
 * 引擎兼容校验（PRD §4.1）：包声明的 ABI 与宿主支持的 ABI 没交集、或调用方
 * 期望的引擎名称/版本与包声明不符时，必须在打开文件之前拒绝，而不是让引擎在
 * 加载到一半时崩。
 *
 * 这里只做纯计算；`Build.SUPPORTED_ABIS` 由 `:sdk` 侧注入，保证 :core 能在 JVM 上单测。
 */
object EngineCompatibility {

    fun check(
        engine: EngineInfo,
        hostAbis: List<String>,
        expected: EngineInfo? = null,
    ): EngineVerdict {
        if (expected != null && !expected.name.equals(engine.name, ignoreCase = true)) {
            return EngineVerdict.Incompatible(
                "引擎不匹配：包要求 ${engine.name}，当前使用 ${expected.name}",
            )
        }
        if (expected != null && expected.version != engine.version) {
            return EngineVerdict.Incompatible(
                "引擎版本不匹配：包要求 ${engine.name} ${engine.version}，当前使用 ${expected.version}",
            )
        }
        if (engine.requiredAbis.isEmpty()) return EngineVerdict.Compatible

        val matched = engine.requiredAbis.any { required ->
            hostAbis.any { host -> host.equals(required, ignoreCase = true) }
        }
        return if (matched) {
            EngineVerdict.Compatible
        } else {
            EngineVerdict.Incompatible(
                "ABI 不支持：包需要 ${engine.requiredAbis.joinToString("/")}，" +
                    "设备支持 ${hostAbis.joinToString("/").ifEmpty { "未知" }}",
            )
        }
    }

    /** 校验通过返回 null；失败返回可直接塞进 `EnsureResult.Failed` / `openModel` 的错误。 */
    fun errorOrNull(verdict: EngineVerdict, retryable: Boolean = false): LibraryError? = when (verdict) {
        EngineVerdict.Compatible -> null
        is EngineVerdict.Incompatible -> LibraryError(ErrorCode.ENGINE_INCOMPATIBLE, verdict.reason, retryable)
    }
}
