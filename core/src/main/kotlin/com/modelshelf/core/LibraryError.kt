package com.modelshelf.core

/**
 * 15 个稳定错误码。取值与 `SdkContract.errorCodes` 必须逐项一致（单测守卫），
 * 顺序即公开文档顺序，禁止重排、禁止改名——业务方按字符串匹配做分支与埋点。
 */
enum class ErrorCode {
    DIRECTORY_AUTH_REQUIRED,
    DIRECTORY_UNAVAILABLE,
    UNSUPPORTED_STORAGE,
    READ_ONLY_DIRECTORY,
    SCHEMA_UNSUPPORTED,
    INSUFFICIENT_SPACE,
    NETWORK_DISALLOWED,
    TRANSFER_FAILED,
    HASH_MISMATCH,
    MODEL_MISSING,
    ENGINE_INCOMPATIBLE,
    NON_SEEKABLE,
    BUSY,
    CLEANUP_PENDING,
    IO_ERROR,
    ;

    /** 该错误是否值得让用户点「重试」。BUSY 与传输类可重试，契约类不可。 */
    val retryableByDefault: Boolean
        get() = when (this) {
            BUSY, TRANSFER_FAILED, CLEANUP_PENDING, IO_ERROR -> true
            else -> false
        }

    companion object {
        fun fromCode(code: String): ErrorCode? = entries.firstOrNull { it.name == code }
    }
}

/**
 * 统一错误载体。UI 只依据 [code] 决策文案与按钮，不解析 [message]。
 * [message] 面向排障日志，同样不允许写入 URI 原文以外的凭证信息（A19）。
 */
data class LibraryError(
    val code: ErrorCode,
    val message: String,
    val retryable: Boolean = code.retryableByDefault,
    val cause: Throwable? = null,
) {
    fun toJson(): JsonValue = JsonValue.Obj(
        linkedMapOf(
            "code" to JsonValue.Str(code.name),
            "message" to JsonValue.Str(message),
            "retryable" to JsonValue.Bool(retryable),
        ),
    )

    companion object {
        fun of(code: ErrorCode, message: String, cause: Throwable? = null): LibraryError =
            LibraryError(code = code, message = message, cause = cause)
    }
}

/** 需要向调用方抛出时使用；SDK 的公开方法以结果类型返回为主。 */
class LibraryException(val error: LibraryError) : Exception(
    "${error.code.name}: ${error.message}",
    error.cause,
)
