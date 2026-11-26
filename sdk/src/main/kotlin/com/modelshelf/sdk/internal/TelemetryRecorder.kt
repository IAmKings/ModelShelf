package com.modelshelf.sdk.internal

import android.os.Build
import com.modelshelf.core.SdkContract
import com.modelshelf.core.TelemetryEvent
import com.modelshelf.core.TelemetryPolicy
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * 本地环形缓冲。只有调用方显式 `configureTelemetry(TelemetryPolicy(enabled = true))`
 * 才会写入；不联网、不带包名与 URI。写满后丢最旧的一条。
 */
internal class TelemetryRecorder(
    private val dir: File,
    private var policy: TelemetryPolicy = TelemetryPolicy.Disabled,
) {
    private val file = File(dir, "telemetry.jsonl")

    fun policy(): TelemetryPolicy = policy

    fun update(policy: TelemetryPolicy) {
        this.policy = policy
        if (!policy.enabled) return
        runCatching {
            dir.mkdirs()
            if (!file.exists()) file.createNewFile()
            trim(policy.maxEvents)
        }
    }

    fun newTaskId(): String = UUID.randomUUID().toString().take(8)

    fun record(
        taskId: String,
        op: String,
        digest: String,
        bytes: Long,
        durationMs: Long,
        phase: String,
        code: String,
    ): Boolean {
        if (!policy.enabled) return false
        val event = TelemetryEvent(
            taskId = taskId,
            op = op,
            digestPrefix = digest.take(TelemetryEvent.PREVIEW_CHARS),
            bytes = bytes,
            durationMs = durationMs,
            phase = phase,
            code = code,
            sdkVersion = SdkContract.SDK_VERSION,
            apiLevel = Build.VERSION.SDK_INT,
            occurredAtMillis = System.currentTimeMillis(),
        )
        return runCatching {
            dir.mkdirs()
            file.appendText(event.toJsonLine() + "\n")
            trim(policy.maxEvents)
        }.isSuccess
    }

    fun read(): List<TelemetryEvent> {
        if (!file.exists()) return emptyList()
        return runCatching {
            file.readLines().mapNotNull(::parse).takeLast(policy.maxEvents)
        }.getOrDefault(emptyList())
    }

    fun clear(): Boolean = runCatching {
        if (file.exists()) file.delete()
        true
    }.getOrDefault(false)

    private fun trim(maxEvents: Int) {
        if (!file.exists()) return
        val lines = file.readLines().filter { it.isNotBlank() }
        if (lines.size <= maxEvents) return
        val kept = lines.takeLast(maxEvents)
        val temp = File(dir, "telemetry.jsonl.tmp")
        temp.writeText(kept.joinToString("\n", postfix = "\n"))
        if (!temp.renameTo(file)) {
            file.writeText(kept.joinToString("\n", postfix = "\n"))
            temp.delete()
        }
    }

    private fun parse(line: String): TelemetryEvent? = runCatching {
        val json = JSONObject(line)
        TelemetryEvent(
            taskId = json.getString("taskId"),
            op = json.getString("op"),
            digestPrefix = json.getString("digest"),
            bytes = json.optLong("bytes"),
            durationMs = json.optLong("durationMs"),
            phase = json.optString("phase"),
            code = json.optString("code"),
            sdkVersion = json.optString("sdkVersion"),
            apiLevel = json.optInt("apiLevel"),
            occurredAtMillis = json.optLong("occurredAtMillis"),
        )
    }.getOrNull()

    private fun TelemetryEvent.toJsonLine(): String = JSONObject()
        .put("taskId", taskId)
        .put("op", op)
        .put("digest", digestPrefix)
        .put("bytes", bytes)
        .put("durationMs", durationMs)
        .put("phase", phase)
        .put("code", code)
        .put("sdkVersion", sdkVersion)
        .put("apiLevel", apiLevel)
        .put("occurredAtMillis", occurredAtMillis)
        .toString()
}
