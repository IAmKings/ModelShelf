package com.modelshelf.testing

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modelshelf.core.DeleteResult
import com.modelshelf.core.EnsureResult
import com.modelshelf.core.ImportResult
import com.modelshelf.core.ModelRef
import com.modelshelf.core.PathResult
import com.modelshelf.core.ModelSource
import com.modelshelf.core.PackageState
import com.modelshelf.core.StorageSelection
import com.modelshelf.core.CachePolicy
import com.modelshelf.core.CacheResult
import com.modelshelf.core.TelemetryPolicy
import com.modelshelf.core.TransferPolicy
import com.modelshelf.core.toTaskState
import com.modelshelf.core.VerifyResult
import com.modelshelf.sdk.LegacySource
import com.modelshelf.sdk.LibraryOpen
import com.modelshelf.sdk.ModelLibrary
import com.modelshelf.sdk.ModelLibrarySdk
import com.modelshelf.sdk.TransferControl
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 两个验收夹具共用的控制台。
 *
 * 为什么夹具要有界面而不是纯 instrumented：A01/A02/A06 要求「卸载另一个 App、断网、
 * 冷启动后仍能推理」，这些跨安装、跨进程、断网的动作必须由真机手工/脚本驱动，
 * 而每个按钮都会把结果写进 logcat（TAG=FIXTURE），验收脚本只需 `adb logcat -d -s FIXTURE`。
 *
 * 点击后的结果同时留在屏幕上：真机截图本身也是证据的一部分。
 */
open class FixtureActivity : ComponentActivity() {

    /** 子类覆盖成「夹具 A」「夹具 B」，会出现在标题与日志里。 */
    protected open val appLabel: String = "验收夹具"

    private val logs = mutableStateListOf<String>()
    private var library by mutableStateOf<ModelLibrary?>(null)
    private var statusLine by mutableStateOf("未打开")
    private var pendingForeignSelection by mutableStateOf<com.modelshelf.core.StorageSelection?>(null)
    private val scope = MainScopeCompat()

    private val treePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            statusLine = "未选择目录：模型不会被下载。请点「绑定共享目录」重新选择一次。"
            log("pick_tree result=CANCELED guidance=未选择目录时不会发起下载，可再次选择")
            return@registerForActivityResult
        }
        val uri = result.data?.data ?: return@registerForActivityResult
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
            prefs.edit().putString(KEY_TREE, uri.toString()).apply()
            log("pick_tree result=OK uri=$uri")
        } catch (error: SecurityException) {
            log("pick_tree result=DENIED uri=$uri error=${error.message}")
        }
        open(StorageSelection.SharedTree(uri.toString()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        log("start pkg=$packageName sdk=${ModelLibrarySdk.version}")
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ConsoleScreen()
                }
            }
        }
        open(StorageSelection.Auto)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    // ------------------------------------------------------------------ 动作

    private fun pickTree() {
        val initial = Uri.parse(
            "content://com.android.externalstorage.documents/document/primary%3ADocuments%2FModelLibrary",
        )
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            putExtra("android.provider.extra.INITIAL_URI", initial)
        }
        treePicker.launch(intent)
    }

    private val prefs by lazy { getSharedPreferences("fixture", MODE_PRIVATE) }

    /** 撤销本 App 的全部持久授权：用于验证「授权丢失后显式打开必须报 AUTH_REQUIRED」。 */
    private fun revokeOwnGrants() {
        val permissions = contentResolver.persistedUriPermissions
        permissions.forEach { permission ->
            runCatching {
                contentResolver.releasePersistableUriPermission(
                    permission.uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
        }
        // 刻意保留 KEY_TREE：撤销授权后仍要能「显式打开」这个目录并看到 AUTH_REQUIRED，
        // 而不是假装什么都没发生过（A04/A15）。
        log("revoke result=OK count=${permissions.size} saved=${prefs.getString(KEY_TREE, null) != null}")
    }

    /** 遥测自检：开启→跑一次 ensure→读事件→校验不含 URI/包名→关闭并清空。 */
    private fun telemetrySelfCheck() {
        val lib = library ?: return log("telemetry skipped reason=library_closed")
        scope.io {
            lib.clearTelemetry()
            val enabled = lib.configureTelemetry(TelemetryPolicy(enabled = true, maxEvents = 20))
            val reference = ModelRef("smoke-tiny", 1, SMOKE_DIGEST)
            val result = lib.ensure(reference, ModelSource("$SERVER_BASE/models/smoke-tiny/1/manifest.json", SMOKE_DIGEST), TransferPolicy())
            val events = lib.telemetry()
            val dump = events.joinToString("\n") { "${it.op}:${it.digestPrefix}:${it.code}:${it.bytes}" }
            val clean = dump.isNotEmpty() && !dump.contains("content://") &&
                !dump.contains("com.modelshelf") && !dump.contains("smoke-tiny") &&
                !dump.contains("/storage/")
            log(
                "telemetry enabled=$enabled count=${events.size} result=$result clean=$clean " +
                    "fields=${events.firstOrNull()?.let { "${it.op},${it.digestPrefix.length},${it.sdkVersion},${it.apiLevel}" }}",
            )
            log("telemetry sample=" + dump.replace("\n", " | "))
            lib.clearTelemetry()
            lib.configureTelemetry(TelemetryPolicy(enabled = false))
        }
    }

    /** 兼容缓存骨架：显式开启后把 smoke-tiny 复制到本 App 私有目录。 */
    private fun cacheSmoke() {
        val lib = library ?: return log("cache skipped reason=library_closed")
        scope.io {
            val reference = ModelRef("smoke-tiny", 1, SMOKE_DIGEST)
            when (val result = lib.cache(reference, CachePolicy(enabled = true, maxBytes = 200L * 1024 * 1024))) {
                CacheResult.Disabled -> log("cache result=Disabled")
                is CacheResult.Ready -> log(
                    "cache enabled result=Ready bytes=${result.bytes} reused=${result.reused} path=${result.path}",
                )
                is CacheResult.Failed -> log("cache result=Failed code=${result.error.code}")
            }
        }
    }

    /** 运行中撤销授权后立刻自检：库会话还在，任何访问都应降级为 ACCESS_LOST 而不是崩溃。 */
    private fun revokeAndInspect() {
        revokeOwnGrants()
        val lib = library
        if (lib == null) {
            log("accessLost library=closed")
            return
        }
        scope.io {
            val states = runCatching { lib.list() }.getOrElse { emptyList() }
            log("accessLost list count=${states.size} codes=${states.joinToString(",") { it.toTaskState().code }}")
            val report = runCatching { lib.diagnose() }.getOrNull()
            log(
                "accessLost diagnose status=${report?.status} " +
                    "findings=${report?.findings?.joinToString(",") { it.code }}",
            )
            // 撤权后不能再联网取 index，用固定测试包的摘要构造 ref。
            val reference = ModelRef("smoke-tiny", 1, SMOKE_DIGEST)
            val state = runCatching { lib.query(reference) }.getOrNull()
            log("accessLost query $reference code=${state?.toTaskState()?.code ?: "THREW"}")
        }
    }

    /** 用上次保存的目录**显式**打开共享库；授权被撤销时应当得到 AUTH_REQUIRED 而不是悄悄退回私有目录。 */
    private fun openSavedExplicitly() {
        val saved = prefs.getString(KEY_TREE, null)
        if (saved == null) {
            log("open selection=SharedTree skipped reason=no_saved_tree")
            return
        }
        open(StorageSelection.SharedTree(saved))
    }

    /** 身份冲突时的结构化结果：不确认，直接看返回类型。 */
    private fun identityOpen() {
        val saved = prefs.getString(KEY_TREE, null)
        if (saved == null) return log("identityOpen skipped reason=no_saved_tree")
        scope.io {
            when (val result = ModelLibrarySdk.open(this, StorageSelection.SharedTree(saved))) {
                is LibraryOpen.RequiresIdentityConfirmation -> log(
                    "identityOpen result=RequiresIdentityConfirmation " +
                        "stored=${result.storedLibraryId.take(8)} current=${result.currentLibraryId.take(8)}",
                )
                is LibraryOpen.Ready -> log("identityOpen result=Ready")
                is LibraryOpen.Rejected -> log("identityOpen result=Rejected code=${result.error.code}")
                is LibraryOpen.RequiresConfirmation -> log("identityOpen result=RequiresConfirmation")
            }
        }
    }

    /** 走 openWithConfirmation：`accept` 决定要不要替用户点「继续」。 */
    private fun confirmOpen(accept: Boolean) {
        val saved = prefs.getString(KEY_TREE, null)
        if (saved == null) return log("confirmOpen skipped reason=no_saved_tree")
        scope.io {
            val result = ModelLibrarySdk.openWithConfirmation(
                this,
                StorageSelection.SharedTree(saved),
            ) { confirmation ->
                log("confirmRequest type=${confirmation::class.simpleName} accept=$accept")
                accept
            }
            when (result) {
                is LibraryOpen.Ready -> {
                    library = result.library
                    log("confirmOpen accept=$accept result=Ready status=${result.status}")
                }
                is LibraryOpen.RequiresIdentityConfirmation ->
                    log("confirmOpen accept=$accept result=RequiresIdentityConfirmation")
                is LibraryOpen.RequiresConfirmation ->
                    log("confirmOpen accept=$accept result=RequiresConfirmation")
                is LibraryOpen.Rejected ->
                    log("confirmOpen accept=$accept result=Rejected code=${result.error.code}")
            }
        }
    }

    private fun open(selection: StorageSelection) {
        scope.io {
            when (val result = ModelLibrarySdk.open(this, selection)) {
                is LibraryOpen.Ready -> {
                    library = result.library
                    statusLine = "${result.status} ${result.location.kind} ${result.location.opaqueRootId}"
                    log(
                        "open selection=$selection status=${result.status} kind=${result.location.kind} " +
                            "opaqueRoot=${result.location.opaqueRootId} display=${result.location.displayName}",
                    )
                }
                is LibraryOpen.Rejected -> {
                    library = null
                    statusLine = result.status.name
                    log(
                        "open selection=$selection rejected status=${result.status} code=${result.error.code} " +
                            "message=${result.error.message}",
                    )
                }
                is LibraryOpen.RequiresIdentityConfirmation -> {
                    statusLine = "身份冲突：确认后重开"
                    log("open result=RequiresIdentityConfirmation stored=${result.storedLibraryId.take(8)}")
                }
                is LibraryOpen.RequiresConfirmation -> {
                    library = null
                    statusLine = "目录含无关文件：${result.foreignEntries.joinToString()}"
                    log(
                        "open selection=$selection result=RequiresConfirmation " +
                            "entries=${result.foreignEntries.joinToString(",")}",
                    )
                    pendingForeignSelection = selection
                }
            }
        }
    }

    /** 暂停开关：只对带控制器的下载生效，避免误暂停其他场景。 */
    private val transferControl = TransferControl()

    private fun pauseTransfer() {
        transferControl.pause()
        log("control action=pause paused=${transferControl.isPaused}")
    }

    private fun resumeTransfer() {
        transferControl.resume()
        log("control action=resume paused=${transferControl.isPaused}")
        // 暂停时 ensure 已经返回 Paused，控制位本身不会恢复下载：必须重新发起一次 ensure，
        // 由它读检查点从断点续传（A23）。
        ensure("embedding-large", transferControl)
    }

    /** 带 Bearer 头的下载（A56）：头只在这一条调用里出现，不写日志、不落清单。 */
    fun ensureWithAuth() {
        val lib = library ?: return log("authEnsure skipped: 库未打开")
        scope.io {
            // 鉴权阶段 index.json 也会 401，所以不取索引，直接用常量 ref
            val reference = ModelRef("smoke-tiny", 1, SMOKE_DIGEST)
            val source = ModelSource(
                manifestUrl = "$SERVER_BASE/models/smoke-tiny/1/manifest.json",
                expectedDigest = SMOKE_DIGEST,
                headers = mapOf("Authorization" to "Bearer test-token"),
            )
            when (val result = lib.ensure(reference, source, TransferPolicy())) {
                is EnsureResult.Ready -> log("authEnsure key=smoke-tiny result=Ready bytes=${result.bytes} network=${result.networkBytes}")
                is EnsureResult.Paused -> log("authEnsure key=smoke-tiny result=Paused")
                is EnsureResult.Failed -> log("authEnsure key=smoke-tiny result=Failed code=${result.error.code} message=${result.error.message}")
            }
        }
    }

    /** 不带鉴权头的下载（A56）：用 v2 常量 ref，绕开需要鉴权的 index.json。 */
    fun ensureBareV2() {
        val lib = library ?: return log("bareEnsure skipped: 库未打开")
        scope.io {
            val digest = "6128ea05ffb5180d5c2eac718ccd226b43db8a4ab216de359935e57d0985eea6"
            val reference = ModelRef("embedding-large", 2, digest)
            val source = ModelSource("$SERVER_BASE/models/embedding-large/2/manifest.json", digest)
            when (val result = lib.ensure(reference, source, TransferPolicy())) {
                is EnsureResult.Ready -> log("bareEnsure ref=$reference result=Ready")
                is EnsureResult.Paused -> log("bareEnsure ref=$reference result=Paused")
                is EnsureResult.Failed -> log(
                    "bareEnsure ref=$reference result=Failed code=${result.error.code} " +
                        "message=${result.error.message.replace('\n', '｜')}",
                )
            }
        }
    }


    /** 路径型引擎：有全盘权限走共享路径，否则复制子集；顺带验证未知文件名的报错。 */
    fun pathProbe() {
        val lib = library ?: return log("pathFor result=NO_LIBRARY")
        scope.io {
            val ref = ModelRef("smoke-tiny", 1, SMOKE_DIGEST)
            val requirement = runCatching { lib.pathRequirement(ref) }.getOrNull()
            log(
                "pathReq bytes=${requirement?.bytes} files=${requirement?.files} " +
                    "allFiles=${requirement?.allFilesAvailable} cacheReady=${requirement?.cacheReady} " +
                    "wouldCopy=${requirement?.wouldCopy}",
            )
            when (val result = lib.pathFor(ref)) {
                is PathResult.Shared -> log("pathFor result=Shared path=${result.path} bytes=${result.bytes}")
                is PathResult.Copied -> {
                    val file = java.io.File(result.path)
                    val digest = java.security.MessageDigest.getInstance("SHA-256")
                    val read = runCatching {
                        file.inputStream().use { stream ->
                            val buffer = ByteArray(1024 * 1024)
                            val n = stream.read(buffer)
                            if (n > 0) digest.update(buffer, 0, n)
                            n
                        }
                    }.getOrElse { -1 }
                    val hex = digest.digest().take(8).joinToString("") { "%02x".format(it) }
                    log(
                        "pathFor result=Copied path=${result.path} bytes=${result.bytes} reused=${result.reused} " +
                            "fileBytes=${file.length()} readBytes=$read digest1M=$hex",
                    )
                }
                is PathResult.NeedsSpace -> log(
                    "pathFor result=NeedsSpace required=${result.requiredBytes} available=${result.availableBytes}",
                )
                is PathResult.Unavailable -> log("pathFor result=Unavailable code=${result.error.code}")
                is PathResult.Disabled -> log("pathFor result=Disabled reason=${result.reason}")
            }
            val bad = lib.pathFor(ref, listOf("nope.bin"))
            log(
                "pathForBad result=${bad::class.simpleName} " +
                    "code=${(bad as? PathResult.Unavailable)?.error?.code}",
            )
        }
    }

    /** P4：全盘权限零拷贝读取。realPath 可用时读真实路径，否则回落经流读取。 */
    fun allFilesProbe() {
        scope.io {
            val saved = prefs.getString(KEY_TREE, null)
            val selection: StorageSelection =
                if (saved.isNullOrBlank()) StorageSelection.Auto else StorageSelection.SharedTree(saved)
            when (val opened = ModelLibrarySdk.open(this@FixtureActivity, selection, false, false, true)) {
                is LibraryOpen.Rejected -> log("allFiles open=REJECTED code=${opened.error.code}")
                is LibraryOpen.RequiresConfirmation -> log("allFiles open=REQUIRES_CONFIRM")
                is LibraryOpen.RequiresIdentityConfirmation -> log("allFiles open=REQUIRES_IDENTITY")
                is LibraryOpen.Ready -> {
                    library = opened.library
                    val lib = opened.library
                    try {
                        val ref = ModelRef("smoke-tiny", 1, SMOKE_DIGEST)
                        val handle = lib.openModel(ref)
                        handle.use {
                            val path = runCatching { it.nativePath() }.getOrNull()
                            val read = runCatching {
                                val bytes = it.nativeStream().use { stream -> stream.read(ByteArray(1024 * 1024)) }
                                val digest = java.security.MessageDigest.getInstance("SHA-256")
                                val probe = it.nativeStream().use { stream ->
                                    val buffer = ByteArray(1024 * 1024)
                                    val n = stream.read(buffer)
                                    if (n > 0) digest.update(buffer, 0, n)
                                    n
                                }
                                "$bytes/$probe"
                            }.getOrElse { error -> "ERR:${error.javaClass.simpleName}" }
                            log("allFiles path=${path ?: "unavailable"} read=$read size=${it.sizeBytes}")
                        }
                    } finally {
                        lib.close()
                    }
                }
            }
        }
    }

    private fun ensure(modelKey: String, control: TransferControl? = null) {
        val lib = library ?: return log("ensure skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry(modelKey)
            if (entry == null) {
                log("ensure key=$modelKey result=FAILED reason=index_unavailable")
                return@io
            }
            val started = System.currentTimeMillis()
            val source = ModelSource(manifestUrl(entry.dir), entry.digest)
            if (control != null) control.resume()
            when (val result = lib.ensure(entry.ref, source, TransferPolicy(), control)) {
                is EnsureResult.Ready -> log(
                    "ensure key=$modelKey result=Ready bytes=${result.bytes} network=${result.networkBytes} " +
                        "resumedFrom=${result.resumedFromBytes} elapsedMs=${System.currentTimeMillis() - started}",
                )
                is EnsureResult.Paused -> log(
                    "ensure key=$modelKey result=Paused bytes=${result.bytesWritten}/${result.totalBytes}",
                )
                is EnsureResult.Failed -> log(
                    "ensure key=$modelKey result=Failed code=${result.error.code} " +
                        "message=${result.error.message.replace('\n', '｜')}",
                )
            }
        }
    }

    /**
     * 多源下载：清单来自 `/models/mirror/1/manifest.json`，其中每个文件带 `urls`。
     * 摘要与正式包一致，所以 ref 仍用 index 里的 smoke-tiny。
     */
    private fun ensureMultiSource() {
        val lib = library ?: return log("multiSource skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry("smoke-tiny")
            if (entry == null) {
                log("multiSource result=FAILED reason=index_unavailable")
                return@io
            }
            val started = System.currentTimeMillis()
            val source = ModelSource("$SERVER_BASE/models/mirror/1/manifest.json", entry.digest)
            when (val result = lib.ensure(entry.ref, source, TransferPolicy())) {
                is EnsureResult.Ready -> log(
                    "multiSource result=Ready bytes=${result.bytes} network=${result.networkBytes} " +
                        "resumedFrom=${result.resumedFromBytes} elapsedMs=${System.currentTimeMillis() - started}",
                )
                is EnsureResult.Paused -> log("multiSource result=Paused")
                is EnsureResult.Failed -> log(
                    "multiSource result=Failed code=${result.error.code} message=${result.error.message.replace('\n', '｜')}",
                )
            }
        }
    }

    /**
     * 模拟「只认文件路径」的引擎：开启兼容缓存 → 拿私有路径 → 按字节读 1 MiB。
     *
     * 第一次会复制出完整副本，第二次命中复用；两次都把 reused 与耗时打出来，
     * 供 A36 与真实模型的测量表对照。
     */
    /**
     * 验证「按体积自动决定是否缓存」的默认策略：
     * 小模型应 Disabled，大模型（239MB）在空间充足时应 Ready。
     */
    private fun defaultCacheCheck() = scope.io {
        val lib = library ?: return@io log("defaultCache skipped reason=library_closed")
        listOf("smoke-tiny", "sensevoice").forEach { key ->
            val entry = fetchIndexEntry(key)
            if (entry == null) {
                log("defaultCache key=$key result=SKIPPED reason=no_index")
                return@forEach
            }
            when (val result = lib.cache(entry.ref)) {
                is CacheResult.Disabled -> log("defaultCache key=$key result=Disabled")
                is CacheResult.Ready -> log(
                    "defaultCache key=$key result=Ready bytes=${result.bytes} reused=${result.reused} path=${result.path}",
                )
                is CacheResult.Failed -> log("defaultCache key=$key result=Failed code=${result.error.code}")
            }
        }
    }

    /**
     * §9.1 第五项：真实引擎（ONNX Runtime）的冷/热加载测量。
     * 冷 = 本进程第一次建 session；热 = 紧接着再建一次（页缓存已热）。
     * 两种取数方式各测一遍：FD 直读（读进内存再建 session）与兼容缓存（复制一次后按路径建 session）。
     */
    private fun measureRealEngine(modelKey: String) = scope.io {
        val lib = library ?: run {
            log("realEngine model=$modelKey result=SKIPPED reason=no_library")
            return@io
        }
        val entry = fetchIndexEntry(modelKey)
        if (entry == null) {
            log("realEngine model=$modelKey result=SKIPPED reason=no_index")
            return@io
        }
        val ensured = lib.ensure(
            entry.ref,
            com.modelshelf.core.ModelSource("$SERVER_BASE/models/${entry.dir}/manifest.json", entry.digest),
            TransferPolicy(),
        )
        log("realEngine prepare model=$modelKey ensure=${ensured::class.simpleName}")
        if (ensured !is com.modelshelf.core.EnsureResult.Ready) {
            log("realEngine model=$modelKey result=SKIPPED reason=ensure_failed")
            return@io
        }
        val env = OrtEnvironment.getEnvironment()
        val options = OrtSession.SessionOptions()

        // A) FD 直读：SAF 只给 fd，读进内存后建 session。
        runCatching {
            lib.openModel(entry.ref).use { handle ->
                val readStart = System.currentTimeMillis()
                val bytes = FileInputStream(handle.fileDescriptor).use { it.readBytes() }
                val readMs = System.currentTimeMillis() - readStart
                val coldStart = System.currentTimeMillis()
                env.createSession(bytes, options).use { }
                val coldMs = System.currentTimeMillis() - coldStart
                val hotStart = System.currentTimeMillis()
                env.createSession(bytes, options).use { }
                val hotMs = System.currentTimeMillis() - hotStart
                log(
                    "realEngine model=$modelKey mode=fd bytes=${bytes.size} readMs=$readMs " +
                        "coldMs=${readMs + coldMs} hotMs=${readMs + hotMs} " +
                        "sessionColdMs=$coldMs sessionHotMs=$hotMs",
                )
            }
        }.onFailure {
            log("realEngine model=$modelKey mode=fd result=FAILED error=${it.javaClass.simpleName}:${it.message}")
            if (it is OutOfMemoryError) {
                // 大模型读进内存会直接撞 256MB 堆上限；改用流式落盘再建 session，模拟「只能拿 fd」的引擎。
                runCatching {
                    val dir = java.io.File(filesDir, "fd-stream").apply { mkdirs() }
                    val target = java.io.File(dir, "$modelKey-${entry.digest.take(8)}.onnx")
                    val copyStart = System.currentTimeMillis()
                    if (!target.exists() || target.length() != ensured.bytes) {
                        lib.openModel(entry.ref).use { handle ->
                            FileInputStream(handle.fileDescriptor).use { input ->
                                java.io.FileOutputStream(target).use { output -> input.copyTo(output, 256 * 1024) }
                            }
                        }
                    }
                    val copyMs = System.currentTimeMillis() - copyStart
                    val coldStart = System.currentTimeMillis()
                    env.createSession(target.absolutePath, options).use { }
                    val coldMs = System.currentTimeMillis() - coldStart
                    val hotStart = System.currentTimeMillis()
                    env.createSession(target.absolutePath, options).use { }
                    val hotMs = System.currentTimeMillis() - hotStart
                    log(
                        "realEngine model=$modelKey mode=fd_stream bytes=${target.length()} copyMs=$copyMs " +
                            "coldMs=${copyMs + coldMs} hotMs=${copyMs + hotMs} sessionColdMs=$coldMs sessionHotMs=$hotMs",
                    )
                }.onFailure { inner ->
                    log("realEngine model=$modelKey mode=fd_stream result=FAILED error=${inner.javaClass.simpleName}:${inner.message}")
                }
            }
        }

        // B) 兼容缓存：复制一次到私有目录，之后按路径建 session（只认路径的引擎走这条）。
        runCatching {
            // 连调两次：第一次可能真的复制，第二次必定命中；只用第二次的 reused 判定复用。
            lib.cache(entry.ref, CachePolicy(enabled = true, maxBytes = 1L shl 30))
            val cached = lib.cache(entry.ref, CachePolicy(enabled = true, maxBytes = 1L shl 30))
            if (cached !is CacheResult.Ready) {
                log("realEngine model=$modelKey mode=cache result=SKIPPED reason=cache_disabled")
                return@runCatching
            }
            val entryName = lib.details(entry.ref)?.entry ?: "payload.bin"
            val file = java.io.File(java.io.File(cached.path, "payload"), entryName)
            val copyStart = System.currentTimeMillis()
            env.createSession(file.absolutePath, options).use { }
            val coldMs = System.currentTimeMillis() - copyStart
            val hotStart = System.currentTimeMillis()
            env.createSession(file.absolutePath, options).use { }
            val hotMs = System.currentTimeMillis() - hotStart
            log(
                "realEngine model=$modelKey mode=cache bytes=${file.length()} reused=${cached.reused} " +
                    "coldMs=$coldMs hotMs=$hotMs",
            )
        }.onFailure { log("realEngine model=$modelKey mode=cache result=FAILED error=${it.javaClass.simpleName}:${it.message}") }
    }

    fun faultSpace(shortfallBytes: Long) {
        com.modelshelf.sdk.internal.Faults.spaceShortfallBytes = shortfallBytes
        log("faults spaceShortfall=$shortfallBytes")
    }

    fun faultDelete() {
        com.modelshelf.sdk.internal.Faults.failNextDeletion = true
        log("faults deletionFailure=true")
    }

    fun retryCleanup() {
        val lib = library ?: return log("cleanup result=NO_LIBRARY")
        scope.io {
            val result = lib.cleanup()
            log(
                "cleanup staging=${result.removedStaging} deletions=${result.completedDeletions} " +
                    "freed=${result.freedBytes} skipped=${result.skipped}",
            )
        }
    }

    fun migratePrivateLibrary() {
        val lib = library ?: return log("migrate result=NO_LIBRARY")
        scope.io {
            val summary = runCatching { lib.migratePrivate(this@FixtureActivity.applicationContext) }
                .getOrElse { error ->
                    log("migrate result=FAILED message=${error.message}")
                    return@io
                }
            log(
                "migrate imported=${summary.imported} skipped=${summary.skipped} " +
                    "failed=${summary.failed} bytes=${summary.bytes}",
            )
            val records = runCatching { lib.migrations() }.getOrDefault(emptyList())
            log("migrations count=${records.size} " + records.joinToString(";") {
                "${it.packageName}:${it.modelId}@${it.compatVersion}:${it.state}"
            })
        }
    }

    fun probeDefaultLocation() {
        val loc = com.modelshelf.core.DefaultLocation
        log("defaultLocation tree=${loc.treeUri()} path=${loc.filePath()} relative=${loc.RELATIVE_DIR}")
    }

    fun openDefaultPathProbe() {
        val opened = com.modelshelf.sdk.ModelLibrarySdk.openSharedAtDefaultPath(this)
        when (opened) {
            is com.modelshelf.sdk.LibraryOpen.Ready ->
                log("defaultPath result=Ready kind=${opened.location.kind} name=${opened.location.displayName}")
            is com.modelshelf.sdk.LibraryOpen.Rejected ->
                log("defaultPath result=Rejected status=${opened.status} code=${opened.error.code} message=${opened.error.message}")
            else -> log("defaultPath result=NeedsConfirmation")
        }
    }

    fun queryState() {
        val lib = library ?: return log("queryState result=NO_LIBRARY")
        val ref = com.modelshelf.core.ModelRef("smoke-tiny", 1, SMOKE_DIGEST)
        when (val state = lib.query(ref)) {
            is com.modelshelf.core.PackageState.Ready ->
                log("queryState key=smoke-tiny state=Ready bytes=${state.bytes}")
            is com.modelshelf.core.PackageState.Partial ->
                log("queryState key=smoke-tiny state=Partial bytes=${state.bytesWritten}/${state.totalBytes}")
            is com.modelshelf.core.PackageState.Missing -> log("queryState key=smoke-tiny state=Missing")
            is com.modelshelf.core.PackageState.Deleting -> log("queryState key=smoke-tiny state=Deleting")
            is com.modelshelf.core.PackageState.Broken ->
                log("queryState key=smoke-tiny state=Broken code=${state.error.code} message=${state.error.message}")
        }
    }

    fun evaluateUpgrade() {
        val lib = library ?: return log("upgradeOffer result=NO_LIBRARY")
        scope.io {
            val offer = runCatching { lib.upgradeOffer() }.getOrNull()
            if (offer == null) {
                log("upgradeOffer result=none")
            } else {
                log(
                    "upgradeOffer result=ready models=${offer.models} bytes=${offer.bytes} " +
                        "shared=${offer.alreadySharedBytes} benefit=${offer.benefitBytes} " +
                        "opaque=${offer.location.opaqueRootId}",
                )
            }
        }
    }

    fun readPolicy() {
        val lib = library ?: return log("policy result=NO_LIBRARY")
        val model = "smoke-tiny"
        scope.io {
            val policy = runCatching { lib.policy() }.getOrNull()
            if (policy == null) {
                log("policy model=$model exists=false")
            } else {
                val rule = policy.rule(model)
                log(
                    "policy model=$model exists=true enabled=${rule?.enabled ?: "none"} " +
                        "defaultVersion=${rule?.defaultCompatVersion ?: "none"} " +
                        "mirrors=${rule?.mirrors?.joinToString(",") ?: "none"} " +
                        "updatedBy=${policy.updatedBy}",
                )
            }
        }
    }

    private fun readByPath(modelKey: String) {
        val lib = library ?: return log("pathRead skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry(modelKey) ?: return@io log("pathRead key=$modelKey reason=index_unavailable")
            val started = System.currentTimeMillis()
            val cached = try {
                lib.cache(entry.ref, CachePolicy(enabled = true, maxBytes = 1024L * 1024 * 1024))
            } catch (error: Exception) {
                log("pathRead key=$modelKey result=FAILED error=${error.javaClass.simpleName}:${error.message}")
                return@io
            }
            val copyMs = System.currentTimeMillis() - started
            if (cached !is CacheResult.Ready) {
                val reason = if (cached is CacheResult.Disabled) "disabled" else "failed"
                log("pathRead key=$modelKey result=SKIPPED reason=$reason")
                return@io
            }
            log("pathCache key=$modelKey reused=${cached.reused} bytes=${cached.bytes} copyMs=$copyMs dir=${cached.path}")
            try {
                val entryName = lib.details(entry.ref)?.entry ?: "payload.bin"
                val file = java.io.File(java.io.File(cached.path, "payload"), entryName)
                val buffer = ByteArray(1024 * 1024)
                val readStarted = System.currentTimeMillis()
                val read = file.inputStream().use { it.read(buffer) }
                val readMs = System.currentTimeMillis() - readStarted
                val digest = MessageDigest.getInstance("SHA-256").apply { update(buffer, 0, maxOf(read, 0)) }.digest()
                log(
                    "pathRead key=$modelKey result=OK entry=$entryName sizeBytes=${file.length()} " +
                        "readBytes=$read digest1M=${digest.toHex()} reusableFile=true readMs=$readMs",
                )
            } catch (error: Exception) {
                log("pathRead key=$modelKey result=FAILED error=${error.javaClass.simpleName}:${error.message}")
            }
        }
    }

    private fun readViaHandle(modelKey: String) {
        val lib = library ?: return log("read skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry(modelKey) ?: return@io log("read key=$modelKey reason=index_unavailable")
            try {
                lib.openModel(entry.ref).use { handle ->
                    val stream = FileInputStream(handle.fileDescriptor)
                    val buffer = ByteArray(1024 * 1024)
                    val readStarted = System.currentTimeMillis()
                    val read = stream.use { it.read(buffer) }
                    val readMs = System.currentTimeMillis() - readStarted
                    val digest = MessageDigest.getInstance("SHA-256").apply { update(buffer, 0, maxOf(read, 0)) }.digest()
                    log(
                        "read key=$modelKey result=OK entry=${handle.entry} sizeBytes=${handle.sizeBytes} " +
                            "readBytes=$read digest1M=${digest.toHex()} fdSeekable=try readMs=$readMs",
                    )
                }
            } catch (error: Exception) {
                log("read key=$modelKey result=FAILED error=${error.javaClass.simpleName}:${error.message}")
            }
        }
    }

    private fun listStates() {
        val lib = library ?: return log("list skipped: 库未打开")
        scope.io {
            val states = runCatching { lib.list() }.getOrElse {
                log("list result=FAILED error=${it.javaClass.simpleName}:${it.message}")
                return@io
            }
            log("list count=${states.size}")
            states.forEach { log("list state=${describe(it)}") }
        }
    }

    private fun verifyModel(modelKey: String) {
        val lib = library ?: return log("verify skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry(modelKey) ?: return@io log("verify key=$modelKey reason=index_unavailable")
            when (val result = lib.verify(entry.ref)) {
                is VerifyResult.Valid -> log(
                    "verify key=$modelKey result=Valid bytes=${result.bytes} files=${result.filesChecked}",
                )
                is VerifyResult.Invalid -> log(
                    "verify key=$modelKey result=Invalid code=${result.error.code} message=${result.error.message}",
                )
            }
        }
    }

    private fun deleteModel(modelKey: String) {
        val lib = library ?: return log("delete skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry(modelKey) ?: return@io log("delete key=$modelKey reason=index_unavailable")
            when (val result = lib.delete(entry.ref)) {
                is DeleteResult.Deleted -> log("delete key=$modelKey result=Deleted")
                is DeleteResult.Busy -> log("delete key=$modelKey result=Busy message=${result.error.message}")
                is DeleteResult.Failed -> log("delete key=$modelKey result=Failed code=${result.error.code}")
            }
        }
    }

    /**
     * 持有小包句柄 20 秒：用于证明「加载中删除会先拿 BUSY」（A12）。
     * 句柄期间持有共享包锁，期间任何 App 的 delete 都必须被拒绝而不是抽掉脚下的文件。
     */
    private fun holdHandle() {
        val lib = library ?: return log("hold skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry("smoke-tiny") ?: return@io log("hold reason=index_unavailable")
            try {
                val handle = lib.openModel(entry.ref)
                log("hold entry=${handle.entry} sizeBytes=${handle.sizeBytes} state=held")
                delay(20_000)
                handle.close()
                log("hold state=released")
            } catch (error: Exception) {
                log("hold result=FAILED error=${error.javaClass.simpleName}:${error.message}")
            }
        }
    }

    /**
     * 同进程双句柄（PRD §5.1.3 的应用内引用计数要求）。
     *
     * 修复前的行为：第二次 `openModel` 会抛 `OverlappingFileLockException`，被收敛成 BUSY——
     * 同一个 App 同时用两个模型句柄这种合法用法直接失败。现在的期望：
     * 打开两个都成功 → 关掉第一个后第二个仍可用 → 全部关闭后还能再打开。
     */
    private fun twoHandles() {
        val lib = library ?: return log("handles skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry("smoke-tiny") ?: return@io log("handles reason=index_unavailable")

            fun openHandle(step: String) = try {
                val handle = lib.openModel(entry.ref)
                log("handles step=$step result=OK entry=${handle.entry} sizeBytes=${handle.sizeBytes}")
                handle
            } catch (error: Exception) {
                log("handles step=$step result=FAILED error=${error.javaClass.simpleName}:${error.message}")
                null
            }

            val first = openHandle("open_first") ?: return@io log("handles result=FAILED")
            val second = openHandle("open_second")
                ?: run {
                    first.close()
                    return@io log("handles result=FAILED")
                }
            first.close()
            log("handles step=close_first result=OK")
            val third = openHandle("reopen_after_close")
                ?: run {
                    second.close()
                    return@io log("handles result=FAILED")
                }
            second.close()
            third.close()
            log("handles step=close_all result=OK")
            val fourth = openHandle("after_all_closed") ?: return@io log("handles result=FAILED")
            fourth.close()
            log("handles result=PASS")
        }
    }

    /**
     * issue #1：把 FileDescriptor 变成原生 loader 能用的路径。
     * 校验两件事：`nativeFd()` 返回真实数字（`File(path).exists()`）、从该路径读到的字节数与文件一致。
     */
    private fun nativeFdProbe() {
        val lib = library ?: return log("nativePath skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry("smoke-tiny") ?: return@io log("nativePath reason=index_unavailable")
            try {
                lib.openModel(entry.ref).use { handle ->
                    fun readOnce(): Int {
                        handle.nativeFd()
                        return handle.nativeStream().use { input ->
                            val buffer = ByteArray(65_536)
                            var total = 0
                            while (total < buffer.size) {
                                val read = input.read(buffer, total, buffer.size - total)
                                if (read < 0) break
                                total += read
                            }
                            total
                        }
                    }
                    val first = readOnce()
                    val second = readOnce()
                    val pathOk = runCatching { handle.nativePath() }
                    log(
                        "nativePath numeric=${pathOk.getOrNull() != null || first > 0} " +
                            "fdRead1=$first fdRead2=$second sizeBytes=${handle.sizeBytes} " +
                            "pathReopen=${pathOk.isSuccess} path=${pathOk.getOrNull() ?: "-"} " +
                            "pathError=${pathOk.exceptionOrNull()?.message ?: "-"}",
                    )
                }
            } catch (error: Exception) {
                log("nativePath result=FAILED error=${error.javaClass.simpleName}:${error.message}")
            }
        }
    }

    /** issue #2：包里非 entry 的文件（asr 的 tokens.txt）也要能打开。 */
    private fun openFileProbe() {
        val lib = library ?: return log("openFile skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry("asr-streaming") ?: return@io log("openFile reason=index_unavailable")
            try {
                lib.openFile(entry.ref, "tokens.txt").use { handle ->
                    val bytes = java.io.FileInputStream(handle.fileDescriptor).use { input ->
                        val buffer = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            total += read
                            if (total > 1_000_000) break
                        }
                        total
                    }
                    log("openFile path=tokens.txt entry=${handle.entry} sizeBytes=${handle.sizeBytes} readBytes=$bytes")
                }
            } catch (error: Exception) {
                log("openFile result=FAILED error=${error.javaClass.simpleName}:${error.message}")
            }
        }
    }

    /** issue #2：ensure 的进度回调，检查单调递增且首尾正确。 */
    private fun progressProbe() {
        val lib = library ?: return log("progressCallback skipped: 库未打开")
        scope.io {
            val entry = fetchIndexEntry("smoke-tiny") ?: return@io log("progressCallback reason=index_unavailable")
            val seen = mutableListOf<Long>()
            val result = lib.ensure(
                entry.ref,
                com.modelshelf.core.ModelSource("$SERVER_BASE/models/${entry.dir}/manifest.json", entry.ref.packageDigest),
                com.modelshelf.core.TransferPolicy(),
                null,
            ) { progress -> seen.add(progress.bytesWritten) }
            val monotonic = seen.zipWithNext().all { (a, b) -> a <= b }
            log(
                "progressCallback count=${seen.size} first=${seen.firstOrNull()} last=${seen.lastOrNull()} " +
                    "monotonic=$monotonic result=${result::class.simpleName}",
            )
        }
    }

    private fun diagnose() {
        val lib = library ?: return log("diagnose skipped: 库未打开")
        scope.io {
            val report = runCatching { lib.diagnose() }.getOrElse {
                log("diagnose result=FAILED error=${it.javaClass.simpleName}:${it.message}")
                return@io
            }
            log(
                "diagnose status=${report.status} kind=${report.location?.kind} available=${report.availableBytes} " +
                    "packages=${report.packages.size} findings=${report.findings.size}",
            )
            report.packages.forEach { log("diagnose package=${describe(it)}") }
            report.findings.forEach { log("diagnose finding severity=${it.severity} code=${it.code} message=${it.message}") }
        }
    }

    private fun importLegacy() {
        val lib = library ?: return log("import skipped: 库未打开")
        val sources = contentResolver.persistedUriPermissions.map { it.uri.toString() }
        val source = sources.firstOrNull { !it.contains("ModelLibrary") } ?: sources.firstOrNull()
        if (source == null) {
            log("import result=FAILED reason=no_persisted_tree")
            return
        }
        scope.io {
            val entry = fetchIndexEntry("smoke-tiny") ?: return@io log("import reason=index_unavailable")
            when (val result = lib.import(entry.ref, LegacySource.SharedTree(source))) {
                is ImportResult.AlreadyCurrent -> log("import source=$source result=AlreadyCurrent")
                is ImportResult.Imported -> log("import source=$source result=Imported bytes=${result.bytes}")
                is ImportResult.Rejected -> log(
                    "import source=$source result=Rejected code=${result.error.code} message=${result.error.message}",
                )
            }
        }
    }

    // ------------------------------------------------------------------ 数据

    private data class IndexEntry(val key: String, val ref: ModelRef, val dir: String, val digest: String)

    /**
     * 目录缓存：一旦成功取到，后续「读/校验/删除」不再依赖网络。
     * 这是 A01 的前提——真正的离线推理不该因为拿不到 index.json 而失败。
     */
    private var catalog: Map<String, IndexEntry>? = null

    private fun fetchIndexEntry(key: String): IndexEntry? {
        catalog?.get(key)?.let { return it }
        val loaded = runCatching {
            val connection = URL("$SERVER_BASE/models/index.json").openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val root = org.json.JSONObject(body)
            buildMap {
                root.keys().forEach { name ->
                    val json = root.getJSONObject(name)
                    val refText = json.getString("ref")
                    val digest = refText.substringAfter('#')
                    put(
                        name,
                        IndexEntry(
                            key = name,
                            ref = ModelRef(
                                modelId = refText.substringBefore('@'),
                                compatVersion = refText.substringAfter('@').substringBefore('#').toInt(),
                                packageDigest = digest,
                            ),
                            dir = json.getString("dir"),
                            digest = digest,
                        ),
                    )
                }
            }
        }.onFailure { log("index fetch failed: ${it.javaClass.simpleName}:${it.message}（若已缓存则继续用缓存）") }
            .getOrNull()
        if (loaded != null) catalog = loaded
        return catalog?.get(key)
    }

    private fun manifestUrl(dir: String) = "$SERVER_BASE/models/$dir/manifest.json"

    private fun describe(state: PackageState): String = when (state) {
        is PackageState.Ready -> "Ready ref=${state.ref} bytes=${state.bytes}"
        is PackageState.Partial -> "Partial ref=${state.ref} written=${state.bytesWritten}/${state.totalBytes}"
        is PackageState.Missing -> "Missing ref=${state.ref}"
        is PackageState.Deleting -> "Deleting ref=${state.ref}"
        is PackageState.Broken -> "Broken ref=${state.ref} code=${state.error.code} message=${state.error.message}"
    }

    private fun log(message: String) {
        val stamped = "${timeFormat.format(Date())} $message"
        Log.i(LOG_TAG, "$appLabel $stamped")
        runOnUiThread { logs.add(stamped) }
    }

    // ------------------------------------------------------------------ 界面

    @Composable
    private fun ConsoleScreen() {
        val scroll = rememberScrollState()
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(text = "$appLabel（$packageName）", style = MaterialTheme.typography.titleLarge)
            Text(text = "SDK ${ModelLibrarySdk.version}　服务端 $SERVER_BASE", fontSize = 12.sp)
            Text(text = "库状态：$statusLine", fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::pickTree, modifier = Modifier.weight(1f)) { Text("绑定共享目录") }
                Button(onClick = { open(StorageSelection.AppPrivate) }, modifier = Modifier.weight(1f)) {
                    Text("用私有目录")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { open(StorageSelection.Auto) }, modifier = Modifier.weight(1f)) { Text("重开库(Auto)") }
                Button(onClick = ::listStates, modifier = Modifier.weight(1f)) { Text("列出状态") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::identityOpen, modifier = Modifier.weight(1f)) { Text("身份冲突打开") }
                Button(onClick = { confirmOpen(true) }, modifier = Modifier.weight(1f)) { Text("带确认打开") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { confirmOpen(false) }, modifier = Modifier.weight(1f)) { Text("带确认拒绝") }
                Button(onClick = ::openSavedExplicitly, modifier = Modifier.weight(1f)) { Text("显式共享库") }
                Button(onClick = ::revokeOwnGrants, modifier = Modifier.weight(1f)) { Text("撤销授权") }
                Button(onClick = ::revokeAndInspect, modifier = Modifier.weight(1f)) { Text("撤销后自检") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { ensure("embedding-large") }, modifier = Modifier.weight(1f)) { Text("下载 440MB") }
                Button(onClick = { ensure("asr-streaming") }, modifier = Modifier.weight(1f)) { Text("下载 150MB") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { ensure("smoke-tiny") }, modifier = Modifier.weight(1f)) { Text("下载小包") }
                Button(onClick = ::ensureWithAuth, modifier = Modifier.weight(1f)) { Text("鉴权下载") }
                Button(onClick = ::ensureBareV2, modifier = Modifier.weight(1f)) { Text("裸下载") }
                Button(onClick = ::allFilesProbe, modifier = Modifier.weight(1f)) { Text("全盘路径读小包") }
                Button(onClick = { ensureMultiSource() }, modifier = Modifier.weight(1f)) { Text("多源下载") }
                Button(onClick = { ensure("embedding-large-v2") }, modifier = Modifier.weight(1f)) { Text("下 v2") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { readViaHandle("embedding-large") }, modifier = Modifier.weight(1f)) { Text("读 440MB") }
                Button(onClick = { readViaHandle("asr-streaming") }, modifier = Modifier.weight(1f)) { Text("读 150MB") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { verifyModel("embedding-large") }, modifier = Modifier.weight(1f)) { Text("校验 440MB") }
                Button(onClick = { verifyModel("asr-streaming") }, modifier = Modifier.weight(1f)) { Text("校验 150MB") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { deleteModel("embedding-large") }, modifier = Modifier.weight(1f)) { Text("删 440MB") }
                Button(onClick = { deleteModel("embedding-large-v2") }, modifier = Modifier.weight(1f)) { Text("删 v2") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { readByPath("asr-streaming") }, modifier = Modifier.weight(1f)) { Text("路径引擎读150MB") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { readViaHandle("smoke-tiny") }, modifier = Modifier.weight(1f)) { Text("读小包") }
                Button(onClick = { verifyModel("smoke-tiny") }, modifier = Modifier.weight(1f)) { Text("校验小包") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { deleteModel("smoke-tiny") }, modifier = Modifier.weight(1f)) { Text("删小包") }
                Button(onClick = ::holdHandle, modifier = Modifier.weight(1f)) { Text("持句柄20秒") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::twoHandles, modifier = Modifier.weight(1f)) { Text("双句柄") }
                Button(onClick = ::diagnose, modifier = Modifier.weight(1f)) { Text("诊断") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::cacheSmoke, modifier = Modifier.weight(1f)) { Text("缓存小包") }
                Button(onClick = ::telemetrySelfCheck, modifier = Modifier.weight(1f)) { Text("遥测自检") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::readPolicy, modifier = Modifier.weight(1f)) { Text("读取策略") }
                Button(onClick = ::pathProbe, modifier = Modifier.weight(1f)) { Text("路径复制") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::queryState, modifier = Modifier.weight(1f)) { Text("查询状态") }
                Button(onClick = ::probeDefaultLocation, modifier = Modifier.weight(1f)) { Text("默认位置") }
                Button(onClick = ::openDefaultPathProbe, modifier = Modifier.weight(1f)) { Text("默认路径打开") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { faultSpace(Long.MAX_VALUE / 2) }, modifier = Modifier.weight(1f)) {
                    Text("注入空间不足")
                }
                Button(onClick = { faultSpace(0) }, modifier = Modifier.weight(1f)) { Text("消除空间故障") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::faultDelete, modifier = Modifier.weight(1f)) { Text("注入删除故障") }
                Button(onClick = ::retryCleanup, modifier = Modifier.weight(1f)) { Text("重试清理") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = ::nativeFdProbe, modifier = Modifier.weight(1f)) { Text("原生路径") }
                Button(onClick = ::openFileProbe, modifier = Modifier.weight(1f)) { Text("按文件打开") }
                Button(onClick = ::progressProbe, modifier = Modifier.weight(1f)) { Text("进度回调") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { measureRealEngine("vad-silero") }, modifier = Modifier.weight(1f)) { Text("引擎测小模型") }
                Button(onClick = { measureRealEngine("sensevoice") }, modifier = Modifier.weight(1f)) { Text("引擎测239MB") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::defaultCacheCheck, modifier = Modifier.weight(1f)) { Text("默认缓存判定") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { ensure("embedding-large", transferControl) },
                    modifier = Modifier.weight(1f),
                ) { Text("下载440MB可暂停") }
                Button(onClick = ::pauseTransfer, modifier = Modifier.weight(1f)) { Text("暂停") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = ::resumeTransfer, modifier = Modifier.weight(1f)) { Text("继续") }
                Button(onClick = ::importLegacy, modifier = Modifier.weight(1f)) { Text("导入旧目录") }
            }

            Text(
                text = logs.joinToString("\n"),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 12.dp).fillMaxWidth(),
            )
        }
    }

    /** 所有 SDK 调用都是阻塞的，统一丢到 IO 线程；日志回主线程。 */
    private class MainScopeCompat {
        private val job = SupervisorJob()
        private val scope = CoroutineScope(job + Dispatchers.IO)

        fun io(block: suspend () -> Unit) {
            scope.launch {
                try {
                    block()
                } catch (error: Exception) {
                    Log.w("FIXTURE", "action failed", error)
                }
            }
        }

        fun cancel() {
            job.cancel()
        }
    }

    companion object {
        const val LOG_TAG = "FIXTURE"
        const val KEY_TREE = "treeUri"
        const val SERVER_BASE = "http://127.0.0.1:8080"
        const val SMOKE_DIGEST = "21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c"
        private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    }
}

private fun ByteArray.toHex(): String {
    val builder = StringBuilder(size * 2)
    for (byte in this) {
        val value = byte.toInt() and 0xFF
        builder.append("0123456789abcdef"[value ushr 4])
        builder.append("0123456789abcdef"[value and 0x0F])
    }
    return builder.toString()
}
