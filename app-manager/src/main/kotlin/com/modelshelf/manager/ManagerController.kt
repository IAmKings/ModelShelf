package com.modelshelf.manager

import androidx.core.content.edit
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.modelshelf.core.DeleteResult
import com.modelshelf.core.DownloadQueue
import com.modelshelf.core.QueuedDownload
import com.modelshelf.core.EnsureResult
import com.modelshelf.core.ImportResult
import com.modelshelf.core.ModelPolicy
import com.modelshelf.core.ModelRef
import com.modelshelf.core.ModelRule
import com.modelshelf.core.ModelSource
import com.modelshelf.core.PackageState
import com.modelshelf.core.StorageLocation
import com.modelshelf.core.StorageSelection
import com.modelshelf.core.TransferPolicy
import com.modelshelf.core.VerifyResult
import com.modelshelf.sdk.LegacySource
import com.modelshelf.sdk.LibraryOpen
import com.modelshelf.sdk.ModelLibrary
import com.modelshelf.sdk.ModelLibrarySdk
import com.modelshelf.sdk.QueueCodec
import com.modelshelf.sdk.TransferControl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 一个可下载的模型目标：来自 mock 服务端的 index.json。 */
internal data class ModelTarget(
    val key: String,
    val ref: ModelRef,
    val dir: String,
    val totalBytes: Long,
)

/**
 * 管理 App 的全部行为集中在这里，界面只负责展示与派发。
 *
 * 所有输出都写进 logcat（TAG=MANAGER）与屏幕日志：验收脚本读 logcat，
 * 用户看屏幕，两者是同一份事实。
 */
internal class ManagerController(private val appContext: Context) {

    var statusText by mutableStateOf("尚未打开")
        private set
    var locationText by mutableStateOf("—")

    var locationName by mutableStateOf("—")
        private set

    /** 最近一次打开失败的错误码与可操作提示；成功打开时清空。 */
    var openErrorCode by mutableStateOf<String?>(null)
        private set
    var openErrorHint by mutableStateOf<String?>(null)
        private set
    var grantCount by mutableIntStateOf(0)
    var recommendDismissed by mutableStateOf(
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_RECOMMEND_DISMISSED, false),
    )
        private set
    var upgradeAvailable by mutableStateOf<StorageLocation?>(null)
        private set
    private var upgradeDismissed = false
    var locationKind by mutableStateOf<com.modelshelf.core.StorageKind?>(null)
        private set
    var serverBase by mutableStateOf("http://127.0.0.1:8080")
    var selectedModel by mutableStateOf("embedding-large")
    var progressText by mutableStateOf("—")
    var pathProgressText by mutableStateOf("—")
        private set
    var pathProgressFraction by mutableFloatStateOf(0f)
        private set
    /** 下载前的确认态：非空表示界面上正等用户点「确认下载」。 */
    var pendingIdentity by mutableStateOf<LibraryOpen.RequiresIdentityConfirmation?>(null)
        private set
    var pendingDownload by mutableStateOf<ModelTarget?>(null)
        private set
    var wifiOnly by mutableStateOf(true)
        private set
    var detailsText by mutableStateOf("—")
        private set
    var crossProgressText by mutableStateOf("—")
        private set
    var reportPath by mutableStateOf<String?>(null)
        private set

    @Volatile
    private var lastRefreshAtMillis: Long = 0L

    /** 旧目录导入的来源授权；只存内存，不落盘。 */
    var legacySource by mutableStateOf<String?>(null)

    val queue = mutableStateListOf<QueuedDownload>()
    val logs = mutableStateListOf<String>()
    val libraries = mutableStateListOf<LibraryRoot>()

    var policyEnabled by mutableStateOf(true)
        private set
    var policyVersion by mutableStateOf("")
    var policyMirrors by mutableStateOf("")
    val models = mutableStateListOf<String>()
    val findings = mutableStateListOf<String>()
    val migrations = mutableStateListOf<String>()

    private var library: ModelLibrary? = null
    private val transferControl = TransferControl()
    private val job = SupervisorJob()
    private val scope = CoroutineScope(job + Dispatchers.IO)
    private var downloadJob: Job? = null

    data class LibraryRoot(
        val treeUri: String,
        val displayName: String,
        val opaqueId: String,
        val lastUsedAtMillis: Long,
    )

    fun attach(context: Context) {
        loadLibraries()
        val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        wifiOnly = prefs.getBoolean(KEY_WIFI_ONLY, true)
        queue.addAll(QueueCodec.decode(prefs.getString(KEY_QUEUE, null)))
        log("start sdk=${ModelLibrarySdk.version} pkg=${context.packageName}")
    }

    // ------------------------------------------------------------------ 打开

    var foreignEntries by mutableStateOf<List<String>>(emptyList())
        private set

    private var lastSelection: StorageSelection? = null

    fun openAuto() = open(StorageSelection.Auto)

    /** 首屏推荐卡片的显示条件：没走共享库、没有可用授权、用户也没关掉。 */
    val showRecommendation: Boolean
        get() = grantCount == 0 && !recommendDismissed

    /** 「不再提示」：只记偏好，不撤销授权、不删数据。 */
    fun dismissRecommendation() {
        recommendDismissed = true
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_RECOMMEND_DISMISSED, true).apply()
        log("recommend dismissed=1")
    }

    /** 用户确认「就在这个目录里继续」：重开并放行无关文件检查。 */
    fun confirmForeign() {
        val selection = lastSelection ?: return log("没有待确认的目录")
        log("用户确认在当前目录继续，无关条目 ${foreignEntries.size} 项")
        foreignEntries = emptyList()
        open(selection, confirmForeign = true)
    }

    /** 上次选过的共享目录优先；没有记录才走 Auto（有授权用授权，否则私有）。 */
    fun openSavedOrAuto() {
        val saved = openSharedFromPrefs()
        if (saved != null) open(StorageSelection.SharedTree(saved)) else openAuto()
    }

    fun openPrivate() = open(StorageSelection.AppPrivate)

    private fun hintFor(code: String): String = when (code) {
        "DIRECTORY_AUTH_REQUIRED" ->
            "共享目录未授权：模型还在目录里，点「选择共享目录」重新选一次 Documents/ModelLibrary 即可，不会重新下载"
        "DIRECTORY_UNAVAILABLE" ->
            "共享目录当前不可达：确认存储卡/云盘已挂载，或改选本机 Documents 下的目录"
        "UNSUPPORTED_STORAGE" ->
            "该目录所在的存储提供方不支持共享库所需能力，请换本机内部存储的目录"
        "SCHEMA_UNSUPPORTED" ->
            "目录里的库格式比当前 App 新：请升级 ModelShelf 后再打开"
        "BUSY" -> "另一个 App 正在初始化这个目录，稍后重试"
        else -> "打开失败：$code"
    }

    fun onTreeGranted(treeUri: String) {
        // 记住授权以便下次启动直接复用；原始 URI 只留在 App 私有偏好里，不进日志与诊断报告。
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit { putString(KEY_TREE, treeUri) }
        log("已绑定共享目录（原始 URI 不落日志）")
        open(StorageSelection.SharedTree(treeUri))
    }

    fun openSharedFromPrefs(): String? =
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_TREE, null)

    private fun open(
        selection: StorageSelection,
        confirmForeign: Boolean = false,
        confirmIdentity: Boolean = false,
    ) {
        grantCount = appContext.contentResolver.persistedUriPermissions.size
        io {
            when (val result = ModelLibrarySdk.open(appContext, selection, confirmForeign, confirmIdentity)) {
                is LibraryOpen.RequiresIdentityConfirmation -> {
                    pendingIdentity = result
                    library = null
                    statusText = "需要确认库身份"
                    locationText = "该目录上次记录的身份 ${result.storedLibraryId.take(8)}… 与当前 " +
                        "${result.currentLibraryId.take(8)}… 不一致，确认后才继续"
                    log("open result=RequiresIdentityConfirmation stored=${result.storedLibraryId.take(8)}")
                }
                is LibraryOpen.Ready -> {
                    library = result.library
                    pendingIdentity = null
                    openErrorCode = null
                    openErrorHint = null
                    statusText = result.status.name
                    locationName = result.location.displayName
                    locationText = buildString {
                        append(result.location.kind.name)
                        append(" · ")
                        append(result.location.displayName)
                        append(" · 标识 ")
                        append(result.location.opaqueRootId)
                        result.library.diagnose().availableBytes?.let { append(" · 可用 ${it / 1024 / 1024} MiB") }
                    }
                    result.library.diagnose().findings.forEach {
                        findings.add("${it.severity} ${it.code} ${it.message}")
                    }
                    registerLibrary(selection, result.location)
                    locationKind = result.location.kind
                    log("open status=${result.status} kind=${result.location.kind} opaque=${result.location.opaqueRootId}")
                    refreshModels()
                    loadMigrations()
                    detectUpgrade()
                }
                is LibraryOpen.Rejected -> {
                    library = null
                    openErrorCode = result.error.code.name
                    openErrorHint = hintFor(result.error.code.name)
                    statusText = result.status.name
                    locationText = buildString {
                        append(openErrorHint)
                        append("（")
                        append(result.error.code.name)
                        append("）")
                    }
                    log(
                        "open rejected status=${result.status} code=${result.error.code} " +
                            "grants=$grantCount message=${result.error.message}",
                    )
                }
                is LibraryOpen.RequiresConfirmation -> {
                    library = null
                    openErrorCode = null
                    openErrorHint = null
                    lastSelection = selection
                    statusText = "UNCONFIGURED"
                    foreignEntries = result.foreignEntries
                    locationText = "该目录已有 ${result.foreignEntries.size} 项无关内容，需要确认后才能使用"
                    log("open result=RequiresConfirmation entries=${result.foreignEntries.joinToString(",")}")
                }
            }
        }
    }

    private fun librariesPrefs() =
        appContext.getSharedPreferences("modelshelf-libraries", Context.MODE_PRIVATE)

    private fun loadLibraries() {
        val raw = librariesPrefs().getString("roots", null) ?: return
        runCatching {
            val array = JSONArray(raw)
            libraries.clear()
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                libraries.add(
                    LibraryRoot(
                        treeUri = item.getString("treeUri"),
                        displayName = item.optString("displayName", "ModelLibrary"),
                        opaqueId = item.getString("opaqueId"),
                        lastUsedAtMillis = item.optLong("lastUsedAtMillis", 0L),
                    ),
                )
            }
        }.onFailure { log("读取库根列表失败：${it.message}") }
    }

    private fun saveLibraries() {
        val array = JSONArray()
        libraries.sortedByDescending { it.lastUsedAtMillis }.forEach { root ->
            array.put(
                JSONObject()
                    .put("treeUri", root.treeUri)
                    .put("displayName", root.displayName)
                    .put("opaqueId", root.opaqueId)
                    .put("lastUsedAtMillis", root.lastUsedAtMillis),
            )
        }
        librariesPrefs().edit { putString("roots", array.toString()) }
    }

    private fun registerLibrary(selection: StorageSelection, location: StorageLocation) {
        if (selection !is StorageSelection.SharedTree) return
        val existing = libraries.indexOfFirst { it.treeUri == selection.treeUri }
        val root = LibraryRoot(
            treeUri = selection.treeUri,
            displayName = location.displayName,
            opaqueId = location.opaqueRootId,
            lastUsedAtMillis = System.currentTimeMillis(),
        )
        if (existing >= 0) libraries[existing] = root else libraries.add(root)
        saveLibraries()
        log("libraries count=${libraries.size} current=${root.opaqueId} name=${root.displayName}")
    }

    fun switchLibrary(root: LibraryRoot) {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit { putString(KEY_TREE, root.treeUri) }
        log("切换库根 opaque=${root.opaqueId} name=${root.displayName}")
        open(StorageSelection.SharedTree(root.treeUri), confirmIdentity = true)
    }

    fun forgetLibrary(root: LibraryRoot) {
        libraries.removeAll { it.treeUri == root.treeUri }
        saveLibraries()
        log("移除库根 opaque=${root.opaqueId} remaining=${libraries.size}（未撤销授权、未删除文件）")
    }

    fun renameLibrary(root: LibraryRoot, name: String) {
        val index = libraries.indexOfFirst { it.treeUri == root.treeUri }
        if (index < 0) return
        libraries[index] = libraries[index].copy(displayName = name.ifBlank { "ModelLibrary" })
        saveLibraries()
        log("重命名库根 opaque=${root.opaqueId} name=${libraries[index].displayName}")
    }

    fun loadPolicy() {
        val lib = library ?: return log("策略：库未打开")
        io {
            val policy = lib.policy()
            val rule = policy?.rule(selectedModel)
            policyEnabled = rule?.enabled ?: true
            policyVersion = rule?.defaultCompatVersion?.toString() ?: ""
            policyMirrors = rule?.mirrors?.joinToString(",") ?: ""
            log(
                "policy loaded model=${selectedModel} exists=${policy != null} " +
                    "enabled=$policyEnabled defaultVersion=${policyVersion.ifBlank { "default" }} " +
                    "mirrors=${policyMirrors.ifBlank { "none" }} updatedBy=${policy?.updatedBy ?: "none"}",
            )
        }
    }

    fun togglePolicyEnabled() {
        policyEnabled = !policyEnabled
    }

    fun savePolicy() {
        val lib = library ?: return log("策略：库未打开")
        io {
            val version = policyVersion.trim().toIntOrNull()
            val mirrors = policyMirrors.split(',').map { it.trim() }.filter { it.isNotEmpty() }
            val policy = ModelPolicy(
                models = mapOf(
                    selectedModel to ModelRule(
                        enabled = policyEnabled,
                        defaultCompatVersion = version,
                        mirrors = mirrors,
                    ),
                ),
            )
            val ok = lib.savePolicy(policy)
            log("policy saved model=$selectedModel ok=$ok enabled=$policyEnabled defaultVersion=${version ?: "default"} mirrors=${mirrors.size}")
            loadPolicy()
        }
    }

    /** 用户在存储页确认「这个目录还是我的」后继续打开。 */
    fun confirmIdentity() {
        val pending = pendingIdentity ?: return log("确认库身份：没有待确认的目录")
        val saved = openSharedFromPrefs()
        if (saved == null) return log("确认库身份：没有保存的目录")
        log("确认库身份 opaque=${pending.location.opaqueRootId}")
        open(StorageSelection.SharedTree(saved), confirmIdentity = true)
    }

    fun revokeShare() {
        io {
            val permissions = appContext.contentResolver.persistedUriPermissions
            permissions.forEach { permission ->
                runCatching {
                    appContext.contentResolver.releasePersistableUriPermission(
                        permission.uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                    )
                }
            }
            log("已撤销 ${permissions.size} 项持久授权（夹具的授权不受影响）")
            library?.close()
            library = null
            locationKind = null
            grantCount = 0
            statusText = "UNCONFIGURED"
            locationKind = null
            locationText = "授权已撤销，等待重新选择目录"
        }
    }

    // ------------------------------------------------------------------ 列表

    fun refreshModels(force: Boolean = false) {
        val lib = library ?: return log("列表：库未打开")
        val now = System.currentTimeMillis()
        if (!force && now - lastRefreshAtMillis < REFRESH_DEBOUNCE_MILLIS) {
            log("列表：${now - lastRefreshAtMillis}ms 内已刷新，跳过重复请求")
            return
        }
        lastRefreshAtMillis = now
        io {
            val states = runCatching { lib.list() }.getOrElse {
                log("列表失败：${it.javaClass.simpleName}:${it.message}")
                return@io
            }
            models.clear()
            if (states.isEmpty()) {
                if (openErrorCode != null) {
                    models.add("（库未打开：$openErrorCode）")
                    openErrorHint?.let { models.add("提示：$it") }
                } else {
                    models.add("（当前目录没有模型包）")
                    if (grantCount == 0) {
                        models.add("提示：本 App 没有共享目录授权，点「存储位置 → 选择共享目录」重新绑定")
                    } else {
                        models.add("提示：确认绑定的是 Documents/ModelLibrary；模型在前面的目录里不会自动出现")
                    }
                }
            }
            states.forEach { models.add(describe(it)) }
            log("列表 ${states.size} 项：" + states.joinToString(" | ") { describe(it) })
        }
    }

    override fun toString(): String = "ManagerController"

    /** W2-04：一次给全详情，包含清单、时间戳、指纹与暂存残留。 */
    fun showDetails(key: String) {
        val lib = library ?: return log("详情：库未打开")
        io {
            val target = fetchTarget(key) ?: return@io
            val details = runCatching { lib.details(target.ref) }.getOrNull()
            if (details == null) {
                detailsText = "${target.ref}：没有可展示的包"
                log("详情 ${target.ref}：无")
                return@io
            }
            val text = buildString {
                append(details.taskState.code)
                append(" · ")
                append(details.files.size)
                append(" 个文件 · ")
                append(details.totalBytes?.let { mib(it) } ?: "体积未知")
                details.entry?.let { append(" · entry=$it") }
                details.readyAtMillis?.let { append(" · 发布于 ${stamp(it)}") }
                details.verifiedAtMillis?.let { append(" · 已核验 ${stamp(it)}") }
                if (details.stagingBytes > 0) append(" · 暂存 ${mib(details.stagingBytes)}")
            }
            detailsText = text
            log(
                "详情 ${details.ref} state=${details.taskState.code} bytes=${details.totalBytes} " +
                    "entry=${details.entry} files=${details.files.size} readyAt=${details.readyAtMillis} " +
                    "verifiedAt=${details.verifiedAtMillis} staging=${details.stagingBytes} " +
                    "fingerprint=${details.filesFingerprint?.take(12)}",
            )
            details.files.take(8).forEach { file -> log("详情文件 ${file.path} size=${file.size} sha=${file.sha256.take(12)}") }
        }
    }

    /** W2-05：跨进程读 staging 检查点，别的 App 正在下的包也能看到。 */
    fun readProgresses() {
        val lib = library ?: return log("进度：库未打开")
        io {
            val list = runCatching { lib.progresses() }.getOrElse {
                log("进度读取失败：${it.javaClass.simpleName}:${it.message}")
                return@io
            }
            val now = System.currentTimeMillis()
            val text = if (list.isEmpty()) {
                "没有进行中的传输"
            } else {
                list.joinToString("；") {
                    val age = ((now - it.updatedAtMillis) / 1000).coerceAtLeast(0)
                    "${it.ref.modelId}@${it.ref.compatVersion} ${it.bytesWritten}/${it.totalBytes}（${age}s 前更新）"
                }
            }
            crossProgressText = text
            log(
                "progresses count=${list.size} " + list.joinToString(" | ") {
                    "${it.ref.modelId}@${it.ref.compatVersion} url=${it.ref.packageDigest.take(12)} " +
                        "${it.bytesWritten}/${it.totalBytes} age=${((now - it.updatedAtMillis) / 1000).coerceAtLeast(0)}s"
                },
            )
        }
    }

    /**
     * 为「只认绝对路径」的引擎准备路径。素材小的时候会一闪而过，
     * 大包（150MB / 440MB）才看得到进度，所以界面上显示的是节流后的字节数。
     */
    fun preparePath(key: String) {
        val lib = library ?: return log("路径：库未打开")
        io {
            val target = fetchTarget(key) ?: return@io
            pathProgressText = "准备中 0%"
            pathProgressFraction = 0f
            log("pathFor 开始 ${target.ref}")
            val started = System.currentTimeMillis()
            val result = lib.pathFor(target.ref) { copied, total ->
                if (total > 0) {
                    val fraction = copied.toFloat() / total.toFloat()
                    pathProgressFraction = fraction.coerceIn(0f, 1f)
                    pathProgressText = "复制中 ${describeBytes(copied)} / ${describeBytes(total)}"
                }
            }
            val elapsed = System.currentTimeMillis() - started
            pathProgressFraction = if (result is com.modelshelf.core.PathResult.Copied) 1f else 0f
            pathProgressText = when (result) {
                is com.modelshelf.core.PathResult.Shared -> "共享路径可用（未复制）"
                is com.modelshelf.core.PathResult.Copied ->
                    if (result.reused) "已复用私有副本" else "复制完成 ${describeBytes(result.bytes)}"
                is com.modelshelf.core.PathResult.NeedsSpace ->
                    "空间不足：需要 ${describeBytes(result.requiredBytes)}，可用 ${describeBytes(result.availableBytes)}"
                is com.modelshelf.core.PathResult.Unavailable -> "不可用：${result.error.code}"
                is com.modelshelf.core.PathResult.Disabled -> "库已关闭"
            }
            val detail = when (result) {
                is com.modelshelf.core.PathResult.Copied ->
                    "reused=${result.reused} bytes=${result.bytes} path=${result.path}"
                is com.modelshelf.core.PathResult.Shared -> "bytes=${result.bytes} path=${result.path}"
                is com.modelshelf.core.PathResult.NeedsSpace ->
                    "required=${result.requiredBytes} available=${result.availableBytes}"
                is com.modelshelf.core.PathResult.Unavailable -> "code=${result.error.code}"
                is com.modelshelf.core.PathResult.Disabled -> "reason=${result.reason}"
            }
            log("pathFor key=$key result=${result::class.simpleName} $detail elapsedMs=$elapsed text=$pathProgressText")
        }
    }

    fun verify(key: String) {
        val lib = library ?: return log("校验：库未打开")
        io {
            val target = fetchTarget(key) ?: return@io
            when (val result = lib.verify(target.ref)) {
                is VerifyResult.Valid -> log("校验 ${target.ref} 通过：${result.filesChecked} 个文件 / ${result.bytes} 字节")
                is VerifyResult.Invalid -> log("校验 ${target.ref} 失败：${result.error.code}")
            }
        }
    }

    fun delete(key: String) {
        val lib = library ?: return log("删除：库未打开")
        io {
            val target = fetchTarget(key) ?: return@io
            when (val result = lib.delete(target.ref)) {
                is DeleteResult.Deleted -> log("已删除 ${target.ref}")
                is DeleteResult.Busy -> log("删除被拒绝（BUSY）：${result.error.message}")
                is DeleteResult.Failed -> log("删除失败：${result.error.code}")
            }
            refreshModels()
        }
    }

    // ------------------------------------------------------------------ 传输

    /** 先给用户看体积与网络策略，确认后才真正开始（PRD §3.1）。 */
    /** 选中下载/导入目标。记一条日志，验收脚本据此判断点击是否真的生效。 */
    fun selectModel(key: String) {
        selectedModel = key
        log("选择模型 key=$key")
    }

    fun requestDownload(key: String) {
        io {
            val target = fetchTarget(key) ?: return@io
            pendingDownload = target
            log(
                "等待确认 key=${target.key} ref=${target.ref} bytes=${target.totalBytes} " +
                    "wifiOnly=$wifiOnly",
            )
        }
    }

    fun confirmDownload() {
        val target = pendingDownload ?: return log("没有待确认的下载")
        pendingDownload = null
        policyOverride = if (wifiOnly) TransferPolicy(allowMeteredNetwork = false) else TransferPolicy()
        log("确认下载 ${target.ref} wifiOnly=$wifiOnly")
        startDownload(target.key)
    }

    fun cancelPendingDownload() {
        val target = pendingDownload ?: return
        pendingDownload = null
        log("取消待确认的下载 key=${target.key}")
    }

    fun updateWifiOnly(value: Boolean) {
        wifiOnly = value
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putBoolean(KEY_WIFI_ONLY, value) }
        log("网络策略 wifiOnly=$value")
    }

    private var policyOverride: TransferPolicy? = null
    private var currentDigest: String? = null

    fun startDownload(key: String) {
        val lib = library ?: return log("下载：库未打开")
        io {
            val target = fetchTarget(key) ?: return@io
            val url = manifestUrlFor(target)
            if (downloadJob?.isActive == true) {
                enqueue(target, url)
                return@io
            }
            val policy = policyOverride ?: TransferPolicy()
            policyOverride = null
            runDownload(lib, target.ref, url, policy)
        }
    }

    /** 真正执行一次传输；结束时自动取队列下一项。 */
    private fun runDownload(lib: ModelLibrary, ref: ModelRef, url: String, policy: TransferPolicy) {
        log("开始下载 $ref ← $url（前台服务）")
        currentDigest = ref.packageDigest
        TransferService.start(
            appContext,
            ref.modelId,
            ref.compatVersion,
            ref.packageDigest,
            url,
            policy.allowMeteredNetwork,
        )
        observeProgress(lib, ref)
        downloadJob = scope.launch {
            val deadline = System.currentTimeMillis() + 30 * 60 * 1000
            var outcome = "timeout"
            while (System.currentTimeMillis() < deadline) {
                delay(1000)
                val result = TransferService.resultOf(appContext, ref.packageDigest)
                if (result != null) {
                    outcome = result
                    break
                }
            }
            log("下载结束 $ref result=$outcome")
            refreshModels()
            if (outcome == "ready") startNextQueued()
        }
    }

    private fun startNextQueued() {
        val lib = library ?: return
        val next = DownloadQueue.next(queue.toList()) ?: return
        queue.removeAll { it.ref.packageDigest == next.ref.packageDigest }
        saveQueue()
        log("队列 开始 ${next.ref} remaining=${queue.size}")
        val policy = if (wifiOnly) TransferPolicy(allowMeteredNetwork = false) else TransferPolicy()
        runDownload(lib, next.ref, next.manifestUrl, policy)
    }

    private fun enqueue(target: ModelTarget, url: String) {
        val updated = DownloadQueue.add(
            queue.toList(),
            QueuedDownload(target.ref, url, System.currentTimeMillis(), target.totalBytes),
        )
        queue.clear()
        queue.addAll(updated)
        saveQueue()
        log("队列 加入 ${target.ref} position=${queue.size} bytes=${target.totalBytes}")
    }

    fun clearQueue() {
        if (queue.isEmpty()) return log("队列已经是空的")
        queue.clear()
        saveQueue()
        log("队列 清空")
    }

    private fun saveQueue() {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit { putString(KEY_QUEUE, QueueCodec.encode(queue.toList())) }
    }

    private fun manifestUrlFor(target: ModelTarget): String =
        "${serverBase.trimEnd('/')}/models/${target.dir}/manifest.json"

    private fun observeProgress(lib: ModelLibrary, ref: ModelRef) {
        scope.launch {
            runCatching {
                lib.observe(ref).collect { state ->
                    progressText = describe(state)
                }
            }
        }
    }

    fun pauseDownload() {
        TransferService.control(appContext, TransferService.ACTION_PAUSE)
        log("已请求暂停：当前缓冲区写完后停下，检查点会保留")
    }

    fun resumeDownload(key: String) {
        TransferService.control(appContext, TransferService.ACTION_RESUME)
        log("继续下载 $key")
    }

    fun cancelDownload() {
        currentDigest?.let { TransferService.control(appContext, TransferService.ACTION_CANCEL, it) }
        log("已请求取消下载（已写入的字节保留，下次可续传）")
    }

    // ------------------------------------------------------------------ 导入与诊断

    /** 导入来源：共享目录里别的 App 留下的旧目录，或本 App 私有目录里的旧布局。 */
    var legacyUsePrivate by mutableStateOf(false)
        private set
    var legacyPrivatePath by mutableStateOf("legacy-model")
    var deleteAfterImport by mutableStateOf(false)
        private set

    fun toggleLegacyUsePrivate(value: Boolean) {
        legacyUsePrivate = value
        log("导入来源 切换 private=$value")
    }

    fun toggleDeleteAfterImport(value: Boolean) {
        deleteAfterImport = value
        log("导入后删旧副本 $value")
    }

    fun importLegacy(sourceUri: String?, key: String) {
        val lib = library ?: return log("导入：库未打开")
        if (!legacyUsePrivate && sourceUri.isNullOrBlank()) {
            log("导入：尚未选择旧目录")
            return
        }
        io {
            val target = fetchTarget(key) ?: return@io
            val source = if (legacyUsePrivate) {
                LegacySource.AppPrivate(legacyPrivatePath.trim())
            } else {
                LegacySource.SharedTree(sourceUri!!)
            }
            when (val result = lib.import(target.ref, source, deleteSourceAfterImport = deleteAfterImport && legacyUsePrivate)) {
                is ImportResult.AlreadyCurrent -> log("导入 ${target.ref}：已是最新")
                is ImportResult.Imported -> {
                    val removed = legacyUsePrivate && !java.io.File(appContext.filesDir, legacyPrivatePath.trim()).exists()
                    log("导入 ${target.ref}：新增 ${result.bytes} 字节 source=$source sourceDeleted=$removed")
                }
                is ImportResult.Rejected -> log("导入 ${target.ref} 被拒绝：${result.error.code} ${result.error.message}")
            }
            refreshModels()
        }
    }

    /** 读出各 App 写下的能力探针（W2-07）：管理 App 不需要有运行中的会话就能看到。 */
    fun readProbes() {
        val lib = library ?: return log("探针：库未打开")
        io {
            val list = runCatching { lib.probes() }.getOrElse {
                log("读取探针失败：${it.javaClass.simpleName}:${it.message}")
                return@io
            }
            val writers = list.map { it.writer }.filter { it.isNotEmpty() }.distinct()
            log(
                "probes count=${list.size} writers=${writers.joinToString(",")} " +
                    "ids=${list.map { it.probeId }.distinct().joinToString(",")}",
            )
            list.forEach {
                findings.add(
                    "INFO · PROBE · ${it.writer.ifEmpty { "未知写入者" }} · ${it.probeId} · " +
                        "api=${it.apiLevel} · abis=${it.supportedAbis.joinToString(",")} · " +
                        "w=${it.writable}/s=${it.seekable}/l=${it.lockSupported}",
                )
            }
        }
    }

    fun cleanup() {
        val lib = library ?: return log("清理：库未打开")
        io {
            val result = runCatching { lib.cleanup() }.getOrElse {
                log("清理失败：${it.javaClass.simpleName}:${it.message}")
                return@io
            }
            log(
                "cleanup staging=${result.removedStaging} deletions=${result.completedDeletions} " +
                    "freed=${result.freedBytes} skipped=${result.skipped.size}" +
                    if (result.skipped.isEmpty()) "" else " skippedIds=${result.skipped.joinToString(",")}",
            )
            refreshModels()
        }
    }

    fun migratePrivateLibrary() {
        val lib = library ?: return log("迁移：库未打开")
        io {
            val summary = runCatching { lib.migratePrivate(appContext) }.getOrElse { error ->
                log("迁移失败：${error.message}")
                return@io
            }
            log(
                "迁移完成 imported=${summary.imported} skipped=${summary.skipped} " +
                    "failed=${summary.failed} bytes=${summary.bytes}",
            )
            loadMigrations()
            refreshModels()
        }
    }

    private fun detectUpgrade() {
        val lib = library ?: return
        io {
            val offer = runCatching { lib.upgradeOffer() }.getOrNull()
            if (offer == null || upgradeDismissed) {
                upgradeAvailable = null
                log("upgrade available=none")
                return@io
            }
            upgradeAvailable = offer.location
            log(
                "upgrade offer models=${offer.models} bytes=${offer.bytes} " +
                    "shared=${offer.alreadySharedBytes} benefit=${offer.benefitBytes} " +
                    "opaque=${offer.location.opaqueRootId}",
            )
        }
    }

    /** 保持私有：本次会话不再提示。 */
    fun keepPrivate() {
        upgradeDismissed = true
        upgradeAvailable = null
        log("upgrade dismissed")
    }

    /** 迁移并切换：用已有授权打开共享库，再把私有库搬过去。 */
    fun migrateToShared() {
        val grant = appContext.contentResolver.persistedUriPermissions
            .filter { it.isWritePermission && it.uri.scheme == "content" }
            .maxByOrNull { it.persistedTime }
        if (grant == null) {
            log("upgrade migrate failed: 没有可用的共享目录授权")
            return
        }
        val uri = grant.uri.toString()
        io {
            when (val opened = ModelLibrarySdk.open(appContext, StorageSelection.SharedTree(uri), confirmForeign = true, confirmIdentity = true)) {
                is LibraryOpen.Ready -> {
                    val summary = runCatching {
                        opened.library.migratePrivate(appContext) { record ->
                            progressText = "迁移 ${record.modelId} ${record.bytes / 1024} / ${record.totalBytes / 1024} KiB"
                            log("upgrade progress model=${record.modelId} state=${record.state} bytes=${record.bytes}/${record.totalBytes}")
                        }
                    }.getOrElse { error ->
                        log("upgrade migrate failed: ${error.message}")
                        return@io
                    }
                    library?.close()
                    library = opened.library
                    upgradeAvailable = null
                    statusText = opened.status.name
                    locationText = "${opened.location.kind} · ${opened.location.displayName} · 标识 ${opened.location.opaqueRootId}"
                    locationKind = opened.location.kind
                    log("upgrade migrated imported=${summary.imported} skipped=${summary.skipped} failed=${summary.failed} bytes=${summary.bytes}")
                    refreshModels()
                    loadMigrations()
                }
                is LibraryOpen.Rejected -> log("upgrade migrate failed: ${opened.error.code}")
                else -> log("upgrade migrate failed: 共享库需要确认")
            }
        }
    }

    fun loadMigrations() {
        val lib = library ?: return log("迁移记录：库未打开")
        io {
            migrations.clear()
            val records = runCatching { lib.migrations() }.getOrElse {
                log("迁移记录读取失败：${it.message}")
                return@io
            }
            records.forEach {
                migrations.add(
                    "${it.packageName} · ${it.modelId}@${it.compatVersion} · ${it.state} · " +
                        "${it.bytes}/${it.totalBytes}" + (it.error?.let { e -> " · $e" } ?: ""),
                )
            }
            log("migrations count=${records.size} " + records.joinToString(";") { "${it.packageName}:${it.modelId}:${it.state}" })
        }
    }

    fun diagnose() {
        val lib = library ?: return log("诊断：库未打开")
        io {
            val report = runCatching { lib.diagnose() }.getOrElse {
                log("诊断失败：${it.javaClass.simpleName}:${it.message}")
                return@io
            }
            findings.clear()
            report.findings.forEach { findings.add("${it.severity} · ${it.code} · ${it.message}") }
            if (report.findings.isEmpty()) findings.add("没有发现问题")
            statusText = report.status.name
            locationText = "${report.location?.kind ?: "—"} · 可用 ${report.availableBytes ?: 0} 字节"
            log("诊断：${report.packages.size} 个包 / ${report.findings.size} 条发现 / 共享 ${report.sharedBytes} 字节 / 缓存 ${report.cacheBytes} 字节")
            log("遥测 本地 ${runCatching { lib.telemetry().size }.getOrDefault(0)} 条（默认不外发）")
            report.packages.forEach { log("诊断包 ${describe(it)}") }
            exportReport(report)
        }
    }

    private fun exportReport(report: com.modelshelf.core.DiagnosticReport) {
        val json = JSONObject()
            .put("sdkVersion", report.sdkVersion)
            .put("librarySchemaVersion", report.librarySchemaVersion)
            .put("status", report.status.name)
            .put("locationKind", report.location?.kind?.name ?: "UNKNOWN")
            .put("availableBytes", report.availableBytes ?: 0)
            .put("sharedBytes", report.sharedBytes)
            .put("cacheBytes", report.cacheBytes)
            .put(
                "findings",
                org.json.JSONArray(
                    report.findings.map {
                        JSONObject().put("severity", it.severity).put("code", it.code).put("message", it.message)
                    },
                ),
            )
            .put(
                "packages",
                org.json.JSONArray(report.packages.map { JSONObject().put("state", describe(it)) }),
            )
            .put(
                "taskStates",
                org.json.JSONArray(report.taskStates.map { JSONObject().put("code", it.code).put("ref", it.ref.toString()) }),
            )
        report.probe?.let { probe ->
            json.put(
                "probe",
                JSONObject(probe.toJsonMap().mapValues { (_, value) ->
                    when (value) {
                        is List<*> -> org.json.JSONArray(value)
                        else -> value ?: JSONObject.NULL
                    }
                }),
            )
            log(
                "probe id=${probe.probeId} api=${probe.apiLevel} abis=${probe.supportedAbis.joinToString(",")} " +
                    "writable=${probe.writable} seekable=${probe.seekable} lock=${probe.lockSupported}",
            )
        }
        val dir = File(appContext.filesDir, "diagnostics").apply { mkdirs() }
        val file = File(dir, "report-${System.currentTimeMillis()}.json")
        runCatching {
            file.writeText(json.toString(2))
            reportPath = file.absolutePath
            log("诊断报告已写入 $file")
        }.onFailure { log("诊断报告写入失败：${it.message}") }
    }

    fun close() {
        runCatching { job.cancel() }
        library?.close()
        library = null
    }

    // ------------------------------------------------------------------ 工具

    private fun io(block: suspend () -> Unit) {
        scope.launch {
            try {
                block()
            } catch (error: Exception) {
                log("操作异常：${error.javaClass.simpleName}:${error.message}")
            }
        }
    }

    private fun fetchTarget(key: String): ModelTarget? = runCatching {
        val connection = URL("${serverBase.trimEnd('/')}/models/index.json").openConnection() as HttpURLConnection
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body).getJSONObject(key)
        val refText = json.getString("ref")
        val ref = ModelRef(
            modelId = refText.substringBefore('@'),
            compatVersion = refText.substringAfter('@').substringBefore('#').toInt(),
            packageDigest = refText.substringAfter('#'),
        )
        val totalBytes = json.optJSONObject("package")?.optLong("totalBytes", 0L) ?: 0L
        ModelTarget(key, ref, json.getString("dir"), totalBytes)
    }.onFailure { log("取模型 index 失败：${it.message}") }.getOrNull()

    private fun describe(state: PackageState): String = when (state) {
        is PackageState.Ready -> "${state.ref} ✓ 就绪 ${mib(state.bytes)}"
        is PackageState.Partial -> "${state.ref} ↓ 部分 ${mib(state.bytesWritten)} / ${mib(state.totalBytes)}"
        is PackageState.Missing -> "${state.ref} · 缺失"
        is PackageState.Deleting -> "${state.ref} · 删除中"
        is PackageState.Broken -> "${state.ref} ✕ ${state.error.code} ${state.error.message}"
    }

    /** 给界面用的体积文案；与日志里的 MiB 口径一致。 */
    fun describeBytes(bytes: Long): String = mib(bytes)

    private fun mib(bytes: Long): String = when {
        bytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GiB", bytes / 1024.0 / 1024.0 / 1024.0)
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MiB", bytes / 1024.0 / 1024.0)
        bytes >= 1024L -> String.format(Locale.US, "%.1f KiB", bytes / 1024.0)
        else -> "$bytes B"
    }

    private fun stamp(millis: Long): String = TIME.format(Date(millis))

    fun log(line: String) {
        val stamped = "${TIME.format(Date())} $line"
        Log.i(TAG, stamped)
        logs.add(stamped)
        if (logs.size > 400) logs.removeAt(0)
    }


    private companion object {
        const val TAG = "MANAGER"
        const val PREFS = "modelshelf-manager"
        const val KEY_TREE = "treeUri"
        const val REFRESH_DEBOUNCE_MILLIS = 1_000L
        const val KEY_RECOMMEND_DISMISSED = "recommend-dismissed"
        const val KEY_WIFI_ONLY = "wifiOnly"
        const val KEY_QUEUE = "queue"
        val TIME: SimpleDateFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    }
}
