package com.modelshelf.sdk.internal

import android.content.Context
import android.os.Build
import com.modelshelf.core.LibraryLayout
import com.modelshelf.core.ProbeInfo
import com.modelshelf.core.Sha256
import com.modelshelf.sdk.internal.store.PathStore
import java.io.FileOutputStream

/**
 * 能力探针：把一个库根「能不能写、能不能随机访问、能不能加锁」当场试一遍。
 *
 * 结论要能在两次诊断之间比对，所以除了布尔结论，还给一个由结论派生的 `probeId`；
 * 报告里不放原始 URI（A19）。
 */
internal object CapabilityProbe {

    private const val PROBE_FILE = "probe.capability"

    fun capture(store: PathStore, context: Context): ProbeInfo {
        var writable = false
        var seekable = false
        var lockSupported = false

        runCatching {
            store.writeText(PROBE_FILE, "modelshelf-probe")
            writable = store.readTextOrNull(PROBE_FILE) == "modelshelf-probe"
            store.openFileDescriptor(PROBE_FILE, "rw").use { pfd ->
                val channel = FileOutputStream(pfd.fileDescriptor).channel
                runCatching {
                    channel.position(1)
                    seekable = true
                }
                runCatching {
                    val lock = channel.tryLock()
                    if (lock != null) {
                        lockSupported = true
                        lock.release()
                    }
                }
            }
        }.also {
            runCatching { store.delete(PROBE_FILE) }
        }

        val available = runCatching { store.availableBytes() }.getOrNull()
        val abis = Build.SUPPORTED_ABIS?.toList() ?: emptyList()
        val facts = listOf(
            store.opaqueRootId,
            store.kind.name,
            Build.VERSION.SDK_INT.toString(),
            abis.joinToString(","),
            writable.toString(),
            seekable.toString(),
            lockSupported.toString(),
            // 余量不进指纹：它随时在变（后台进程、系统清理），进来会让 ID 每次都不同。
            // 空间单独放在 availableBytes 字段里，由报告读者判断。
        ).joinToString("|")
        val probeId = Sha256.ofUtf8(facts).take(16)

        val info = ProbeInfo(
            probeId = probeId,
            capturedAtMillis = System.currentTimeMillis(),
            sdkVersion = com.modelshelf.core.SdkContract.SDK_VERSION,
            apiLevel = Build.VERSION.SDK_INT,
            supportedAbis = abis,
            storageKind = store.kind.name,
            displayName = store.displayName,
            opaqueRootId = store.opaqueRootId,
            writable = writable,
            seekable = seekable,
            lockSupported = lockSupported,
            availableBytes = available,
            writer = context.packageName,
        )
        runCatching { persist(store, info) }
        return info
    }

    /** 同一台设备上「能力事实」相同，探针 ID 也就相同；文件名再带写入者短标识避免互相覆盖。 */
    private fun persist(store: PathStore, info: ProbeInfo) {
        store.ensureDir(LibraryLayout.PROBES_DIR)
        val tag = Sha256.ofUtf8(info.writer).take(8)
        val json = org.json.JSONObject()
            .put("schemaVersion", 1)
            .put("probeId", info.probeId)
            .put("capturedAtMillis", info.capturedAtMillis)
            .put("sdkVersion", info.sdkVersion)
            .put("apiLevel", info.apiLevel)
            .put("supportedAbis", org.json.JSONArray(info.supportedAbis))
            .put("storageKind", info.storageKind)
            .put("displayName", info.displayName)
            .put("opaqueRootId", info.opaqueRootId)
            .put("writable", info.writable)
            .put("seekable", info.seekable)
            .put("lockSupported", info.lockSupported)
            .put("availableBytes", info.availableBytes ?: -1)
            .put("writer", info.writer)
        JsonDocuments.writeAtomic(store, LibraryLayout.probeFile(info.probeId, tag), json)
    }

    /** 读出目录里所有 App 写下的探针，按写入时间倒序。 */
    fun readAll(store: PathStore): List<ProbeInfo> {
        val entries = runCatching { store.list(LibraryLayout.PROBES_DIR) }.getOrDefault(emptyList())
        return entries
            .filter { it.isDirectory.not() && it.name.endsWith(".json") }
            .mapNotNull { entry ->
                runCatching {
                    val json = JsonDocuments.read(store, "${LibraryLayout.PROBES_DIR}/${entry.name}") ?: return@runCatching null
                    ProbeInfo(
                        probeId = json.getString("probeId"),
                        capturedAtMillis = json.optLong("capturedAtMillis"),
                        sdkVersion = json.optString("sdkVersion"),
                        apiLevel = json.optInt("apiLevel"),
                        supportedAbis = json.optJSONArray("supportedAbis")?.let { array ->
                            (0 until array.length()).map { array.optString(it) }
                        } ?: emptyList(),
                        storageKind = json.optString("storageKind"),
                        displayName = json.optString("displayName"),
                        opaqueRootId = json.optString("opaqueRootId"),
                        writable = json.optBoolean("writable"),
                        seekable = json.optBoolean("seekable"),
                        lockSupported = json.optBoolean("lockSupported"),
                        availableBytes = json.optLong("availableBytes", -1).takeIf { it >= 0 },
                        writer = json.optString("writer"),
                    )
                }.getOrNull()
            }
            .sortedByDescending { it.capturedAtMillis }
    }

    /** 残留在 staging 里的目录大小，用于报告「清掉了多少」。 */
    fun treeSize(store: PathStore, path: String): Long {
        val entry = store.stat(path) ?: return 0L
        if (!entry.isDirectory) return entry.sizeBytes
        return store.list(path).sumOf { child ->
            if (child.isDirectory) treeSize(store, "$path/${child.name}") else child.sizeBytes
        }
    }
}
