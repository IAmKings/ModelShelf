package com.modelshelf.sdk.internal

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * 极简 HTTP 客户端：只做共享库需要的两件事——取清单、按 Range 取文件。
 *
 * 用 `HttpURLConnection` 而不是引入客户端库，是因为 Range / If-Range / 206 / 416
 * 都在协议层，不经框架反而更容易看清服务端到底返回了什么（A09 的四种故障全靠这个）。
 */
internal class HttpSourceClient(private val context: Context) {

    fun fetchText(url: String, headers: Map<String, String> = emptyMap()): String {
        val connection = open(url, headers)
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw LibraryException(
                    LibraryError(
                        code = ErrorCode.TRANSFER_FAILED,
                        message = "取清单失败：HTTP $code ${connection.responseMessage}",
                        retryable = code >= 500 || code == 429,
                    ),
                )
            }
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /**
     * 从 [offset] 起读取。返回的 [StreamResponse.resumed] 表示服务端是否真的接受了 Range，
     * 调用方必须按它决定「追加」还是「重写」——不能因为自己发了 Range 就假设是续传。
     */
    fun openStream(
        url: String,
        offset: Long,
        ifRange: String?,
        headers: Map<String, String> = emptyMap(),
    ): StreamResponse {
        val connection = open(url, headers)
        if (offset > 0) {
            connection.setRequestProperty("Range", "bytes=$offset-")
            ifRange?.let { connection.setRequestProperty("If-Range", it) }
        }
        val code = try {
            connection.responseCode
        } catch (error: IOException) {
            connection.disconnect()
            throw transferError(ErrorCode.TRANSFER_FAILED, "网络连接失败：${error.message}", error)
        }

        if (code == RANGE_NOT_SATISFIABLE) {
            connection.disconnect()
            throw RANGE_UNSATISFIABLE
        }
        if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) {
            connection.disconnect()
            // 4xx 是「这个源没有这个文件」，重试同一个地址只会拖慢切源；5xx/429 才值得退避重试
            val retryable = code >= 500 || code == 429
            throw LibraryException(
                LibraryError(
                    code = ErrorCode.TRANSFER_FAILED,
                    message = "下载失败：HTTP $code ${connection.responseMessage}",
                    retryable = retryable,
                ),
            )
        }

        val resumed = code == HttpURLConnection.HTTP_PARTIAL
        if (resumed) {
            val contentRange = connection.getHeaderField("Content-Range").orEmpty()
            val start = parseContentRangeStart(contentRange)
            if (start == null || start != offset) {
                connection.disconnect()
                // 坏 206：起点不符或头部缺失，继续追加会拼出错误的文件
                // 服务器违反 Range 协议不是瞬时抖动：重试只会让「错误区间」被一次全新下载掩盖，
                // 所以这里显式标成不可重试（A09）。
                throw LibraryException(
                    LibraryError(
                        ErrorCode.TRANSFER_FAILED,
                        "Content-Range 起点不符：期望 $offset，实际 ${contentRange.ifEmpty { "<缺失>" }}",
                        retryable = false,
                    ),
                )
            }
        }
        val stream = try {
            connection.inputStream
        } catch (error: IOException) {
            connection.disconnect()
            throw transferError(ErrorCode.TRANSFER_FAILED, "读取响应失败：${error.message}", error)
        }
        val length = connection.getHeaderField("Content-Length")?.toLongOrNull()
        return StreamResponse(
            connection = connection,
            stream = stream,
            resumed = resumed,
            responseBytes = length ?: 0L,
            etag = connection.getHeaderField("ETag"),
            totalBytes = parseTotalBytes(connection.getHeaderField("Content-Range")) ?: length,
        )
    }

    /** 网络策略：无网络或策略禁止时返回错误码，调用方不得发起请求。 */
    fun requireNetwork(allowMetered: Boolean) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: throw transferError(ErrorCode.NETWORK_DISALLOWED, "无法获取网络状态")
        val network = manager.activeNetwork
            ?: throw transferError(ErrorCode.NETWORK_DISALLOWED, "当前没有可用网络")
        val capabilities = manager.getNetworkCapabilities(network)
            ?: throw transferError(ErrorCode.NETWORK_DISALLOWED, "当前网络不可用")
        val online = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        if (!online) {
            throw transferError(ErrorCode.NETWORK_DISALLOWED, "当前网络不提供互联网访问")
        }
        if (!allowMetered && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED).not()) {
            throw transferError(ErrorCode.NETWORK_DISALLOWED, "策略禁止在计费网络上传输", retryable = false)
        }
    }

    private fun open(url: String, headers: Map<String, String> = emptyMap()): HttpURLConnection {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MILLIS
            readTimeout = READ_TIMEOUT_MILLIS
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("User-Agent", "ModelShelf-SDK/${com.modelshelf.core.SdkContract.SDK_VERSION}")
            setRequestProperty("Accept-Encoding", "identity") // 不允许压缩：Range 与内容哈希都按原始字节算
            headers.forEach { (name, value) -> setRequestProperty(name, value) }
        }
        return connection
    }

    private fun parseContentRangeStart(header: String): Long? {
        // 形如 "bytes 1234-5678/9012"
        val match = Regex("""bytes\s+(\d+)-(\d+)/(\d+|\*)""").find(header) ?: return null
        return match.groupValues[1].toLongOrNull()
    }

    private fun parseTotalBytes(header: String?): Long? {
        if (header == null) return null
        val match = Regex("""bytes\s+\d+-\d+/(\d+)""").find(header) ?: return null
        return match.groupValues[1].toLongOrNull()
    }

    private fun transferError(code: ErrorCode, message: String, cause: Throwable? = null, retryable: Boolean = true): LibraryException =
        LibraryException(LibraryError(code = code, message = message, retryable = retryable, cause = cause))

    class StreamResponse(
        private val connection: HttpURLConnection,
        val stream: InputStream,
        val resumed: Boolean,
        val responseBytes: Long,
        val etag: String?,
        val totalBytes: Long?,
    ) : AutoCloseable {
        override fun close() {
            runCatching { stream.close() }
            runCatching { connection.disconnect() }
        }
    }

    companion object {
        const val CONNECT_TIMEOUT_MILLIS = 15_000
        const val READ_TIMEOUT_MILLIS = 30_000

        const val RANGE_NOT_SATISFIABLE = 416

        val RANGE_UNSATISFIABLE = LibraryException(
            LibraryError.of(ErrorCode.TRANSFER_FAILED, "服务端拒绝该 Range（416）"),
        )
    }
}
