package com.modelshelf.core

import java.net.URI
import java.net.URISyntaxException

/**
 * 清单里 `files[]` 的下载地址解析。
 *
 * 默认按「相对清单 URL 同目录」解析；清单可选地给每个文件一个 `url` 覆盖（issue #3），
 * 用来把 239 MB 级权重留在上游 CDN，而不是为了让 SDK 能下就再托管一份。
 *
 * 覆盖 URL 的约束（不做静默降级）：
 * - 必须是绝对 `http`/`https`；
 * - 不允许带用户信息（`user:pass@`），凭据不该出现在清单里；
 * - `http` 只允许回环地址（本地 mock 与调试），公网必须 `https`；
 * - 不允许 fragment（下载语义里没有意义，容易掩盖拼错的 URL）。
 */
object FileSources {

    sealed interface Resolution {
        /** 可直接交给 [java.net.URL] 的绝对地址。 */
        data class Ok(val url: String) : Resolution

        /** 覆盖 URL 不合法；调用方应把它变成不可重试的 TRANSFER_FAILED。 */
        data class Rejected(val url: String, val reason: String) : Resolution
    }

    private val LOOPBACK_HOSTS = setOf("127.0.0.1", "localhost", "::1", "[::1]")

    /**
     * [override] 为空时按 [manifestUrl] 所在目录拼接 [path]；非空时校验后原样返回。
     * [path] 已经由 [ModelFile] 保证是相对路径（无 `..`、无反斜杠、无控制字符）。
     */
    fun resolve(manifestUrl: String, path: String, override: String?): Resolution {
        if (override.isNullOrBlank()) {
            return Resolution.Ok(manifestUrl.substringBeforeLast('/') + "/" + path)
        }
        val reason = validate(override)
        return if (reason == null) Resolution.Ok(override.trim()) else Resolution.Rejected(override.trim(), reason)
    }

    /** 返回 null 表示合法，否则返回用户可读的原因。 */
    fun validate(url: String): String? {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return "URL 为空"
        if (trimmed.any { it.code < 0x20 || it.code == 0x7f }) return "URL 含控制字符"
        val uri = try {
            URI(trimmed)
        } catch (_: URISyntaxException) {
            return "URL 语法不合法"
        }
        val scheme = uri.scheme?.lowercase() ?: return "缺少协议（需 https）"
        if (scheme != "https" && scheme != "http") return "协议必须是 https（本机调试可用 http）"
        if (uri.userInfo != null) return "URL 不允许携带用户名/密码"
        if (uri.fragment != null) return "URL 不允许带 fragment"
        val host = uri.host ?: return "URL 缺少主机名"
        if (scheme == "http" && host !in LOOPBACK_HOSTS) {
            return "公网 http 不允许（请用 https；本机 mock 可用 127.0.0.1/localhost）"
        }
        return null
    }
}
