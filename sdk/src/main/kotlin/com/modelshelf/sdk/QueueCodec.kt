package com.modelshelf.sdk

import com.modelshelf.core.DownloadQueue
import com.modelshelf.core.ModelRef
import com.modelshelf.core.QueuedDownload
import org.json.JSONArray
import org.json.JSONObject

/**
 * 队列的持久化编解码。
 *
 * 放在 `:sdk` 而不是 `:core`：`core` 是纯 JVM 模块，不依赖 `org.json`；
 * 队列语义（去重、上限、顺序）仍在 [DownloadQueue]，这里只负责字节与对象互转。
 */
object QueueCodec {

    fun encode(items: List<QueuedDownload>): String =
        JSONArray().apply { items.forEach { put(toJson(it)) } }.toString()

    fun decode(text: String?): List<QueuedDownload> {
        if (text.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(text)
            (0 until array.length()).mapNotNull { index ->
                runCatching { fromJson(array.getJSONObject(index)) }.getOrNull()
            }
        }.getOrDefault(emptyList())
    }

    private fun toJson(item: QueuedDownload): JSONObject = JSONObject()
        .put("modelId", item.ref.modelId)
        .put("compatVersion", item.ref.compatVersion)
        .put("packageDigest", item.ref.packageDigest)
        .put("manifestUrl", item.manifestUrl)
        .put("enqueuedAtMillis", item.enqueuedAtMillis)
        .put("bytes", item.bytes)

    private fun fromJson(json: JSONObject): QueuedDownload = QueuedDownload(
        ref = ModelRef(
            modelId = json.getString("modelId"),
            compatVersion = json.getInt("compatVersion"),
            packageDigest = json.getString("packageDigest"),
        ),
        manifestUrl = json.getString("manifestUrl"),
        enqueuedAtMillis = json.optLong("enqueuedAtMillis", 0L),
        bytes = json.optLong("bytes", 0L),
    )
}
