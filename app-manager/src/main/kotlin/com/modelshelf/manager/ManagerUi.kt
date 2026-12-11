package com.modelshelf.manager

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.size
import com.modelshelf.design.GlassPanel
import com.modelshelf.design.NativeDivider
import com.modelshelf.design.NativeFigure
import com.modelshelf.design.NativeProgressRibbon
import com.modelshelf.design.NativeRow
import com.modelshelf.design.NativeScreen
import com.modelshelf.design.NativePanelButton
import com.modelshelf.design.NativeSecondaryButton
import com.modelshelf.design.NativeIcons
import com.modelshelf.design.NativeSectionLabel
import com.modelshelf.design.NativeTokens
import com.modelshelf.design.ThemeMode
import com.modelshelf.design.PanelGap
import com.modelshelf.design.PanelHeader
import com.modelshelf.design.nativeColors
import com.modelshelf.sdk.ModelLibrarySdk

private val PAGES = listOf("存储位置", "模型列表", "传输", "导入", "诊断", "关于")
private val TABS = listOf(
    "存储位置" to NativeIcons.Storage,
    "模型列表" to NativeIcons.List,
    "传输" to NativeIcons.Transfer,
    "导入" to NativeIcons.Import,
    "诊断" to NativeIcons.Diagnose,
    "关于" to NativeIcons.About,
)
private val MODEL_KEYS = listOf("embedding-large", "asr-streaming", "smoke-tiny", "embedding-large-v2")

/**
 * 中心管理 App 的六个页面（Native 风格）。
 *
 * 页面只做两件事：把按钮点击转成 [ManagerController] 的调用，把 controller 的状态渲染出来。
 * 没有业务逻辑——所有判定都在 SDK 里，管理 App 不重复实现一套。
 * 验收脚本按文本点击，因此按钮与页签的字符串保持历史文案不变。
 */
@Composable
internal fun ManagerApp(
    controller: ManagerController,
    onPickTree: () -> Unit,
    onPickLegacy: () -> Unit,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeMode: (ThemeMode) -> Unit = {},
) {
    var page by remember { mutableIntStateOf(0) }
    var resetKey by remember { mutableIntStateOf(0) }
    var showSharing by remember { mutableStateOf(false) }
    NativeScreen(
        tabs = TABS,
        selectedIndex = page,
        onSelect = {
            if (it == page) resetKey += 1 else page = it
        },
        resetKey = resetKey,
        scenic = page == 0,
    ) { modifier ->
        Column(modifier) {
            Text(
                PAGES[page],
                style = NativeTokens.title(),
                color = nativeColors().ink,
            )
            Spacer(Modifier.height(4.dp))
            PanelNote(
                if (page == 0) "一份模型，多个应用共用" else "共享模型库 · ${friendlyStatus(controller.statusText)}",
            )
            Spacer(Modifier.height(18.dp))
            when (page) {
                0 -> StoragePage(
                    controller = controller,
                    onPickTree = onPickTree,
                    onOpenModels = {
                        page = 1
                        controller.log("首页 已发布模型 → 模型列表")
                    },
                    onShowSharing = {
                        showSharing = true
                        controller.log("共享模式说明 打开")
                    },
                )
                1 -> ModelsPage(controller)
                2 -> TransferPage(controller)
                3 -> ImportPage(controller, onPickLegacy)
                4 -> DiagnosePage(controller)
                else -> AboutPage(controller, themeMode, onThemeMode)
            }
        }
        if (showSharing) {
            SharingDialog {
                showSharing = false
                controller.log("共享模式说明 关闭")
            }
        }
    }
}

// --------------------------------------------------------------------- 页面


/** 两列按钮网格：动作类操作统一用按钮，避免和只读行混在一起。 */
private fun friendlyStatus(status: String): String = when (status) {
    "AUTH_REQUIRED" -> "未授权"
    "UNCONFIGURED" -> "未选择目录"
    "AVAILABLE" -> "已就绪"
    "UNSUPPORTED" -> "不支持共享读写"
    "UNAVAILABLE" -> "目录不可用"
    else -> status
}

@Composable
private fun ButtonGrid(items: List<Triple<String, androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>>) {
    Column(
        modifier = Modifier.padding(horizontal = NativeTokens.Space.panelPad, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { (label, icon, action) ->
                    NativePanelButton(
                        text = label,
                        icon = icon,
                        onClick = action,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StoragePage(
    controller: ManagerController,
    onPickTree: () -> Unit,
    onOpenModels: () -> Unit = {},
    onShowSharing: () -> Unit = {},
) {
    val shared = controller.locationKind == com.modelshelf.core.StorageKind.SHARED_TREE &&
        controller.statusText == "AVAILABLE"
    controller.upgradeAvailable?.let { target ->
        Panel("可以搬到共享目录", "检测到共享目录授权 · ${target.displayName}") {
            PanelNote(
                "当前模型在私有目录里，其他接入方看不到。搬到共享目录后大家读同一份，" +
                    "卸载本 App 也不会丢。",
            )
            Spacer(Modifier.height(10.dp))
            PrimaryAction("迁移并切换") { controller.migrateToShared() }
            PanelNote("不想搬可以继续用私有目录；下次打开仍会提示，迁移只在你点按钮时发生。")
        }
        PanelGap()
    }
    val published = controller.models.count { !it.startsWith("（") }
    if (controller.showRecommendation) {
        Panel("推荐：共享目录", "Documents/ModelLibrary") {
            PanelNote(
                "所有接入方读同一份已发布模型，只需下载一次。推荐用这个目录；" +
                    "首次使用需要你在系统选择器里点一次「使用此文件夹」，之后本机长期有效。",
            )
            Spacer(Modifier.height(10.dp))
            PrimaryAction("使用推荐目录") { onPickTree() }
            Spacer(Modifier.height(4.dp))
            ActionRow("不再提示" to { controller.dismissRecommendation() })
        }
        PanelGap()
    } else if (shared) {
        Panel("共享模型库", friendlyStatus(controller.statusText)) {
            NativeRow(
                controller.locationName,
                subtitle = "共享目录 · 其他 App 绑定同一目录即可复用",
                icon = NativeIcons.Storage,
            )
            NativeDivider()
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NativeTokens.Space.panelPad, vertical = 6.dp),
            ) {
                Column {
                    NativeFigure(published.toString(), "个模型", size = 56.dp)
                    Text(
                        if (published == 0) "还没有模型，去模型列表下载" else "已发布 · 校验后只读",
                        style = NativeTokens.caption(),
                        color = nativeColors().ink3,
                    )
                }
            }
            NativeDivider()
            NativeRow(
                "查看模型列表",
                subtitle = "下载、校验、删除都在这里",
                chevron = true,
                onClick = onOpenModels,
            )
        }
        PanelGap()
    }
    Panel(
        "目录与授权",
        if (controller.grantCount == 0) "未授权 · 重新选一次目录即可恢复" else "换目录或撤销授权，不影响已发布模型",
        headerAction = { InfoDot(onShowSharing) },
    ) {
        ButtonGrid(
            listOf(
                Triple("选择共享目录", NativeIcons.Folder, onPickTree),
                Triple("重新打开(Auto)", NativeIcons.Refresh, { controller.openAuto() }),
                Triple("改用私有目录", NativeIcons.Lock, { controller.openPrivate() }),
                Triple("撤销本 App 授权", NativeIcons.Undo, { controller.revokeShare() }),
            ),
        )
    }
    if (controller.libraries.isNotEmpty()) {
        PanelGap()
        Panel("已知库根", "${controller.libraries.size} 个 · 只列本 App 用过的目录") {
            PanelNote("切换会复用该目录的持久授权；授权丢了会提示重新授权，不会显示空列表。移除条目不会撤销授权、不会删文件。")
            Spacer(Modifier.height(8.dp))
            val current = controller.openSharedFromPrefs()
            controller.libraries.forEachIndexed { index, root ->
                if (index > 0) NativeDivider()
                NativeRow(
                    title = root.displayName,
                    subtitle = "${root.opaqueId} · " + if (root.treeUri == current) "当前" else "最近使用",
                    trailing = if (root.treeUri == current) "当前" else null,
                    current = root.treeUri == current,
                    onClick = { controller.switchLibrary(root) },
                )
            }
            NativeDivider()
            ActionRow(
                "移除当前库根" to {
                    controller.libraries.firstOrNull { it.treeUri == current }?.let { controller.forgetLibrary(it) }
                },
                "清空库根列表" to { controller.libraries.forEach { controller.forgetLibrary(it) } },
            )
        }
    }
    if (controller.foreignEntries.isNotEmpty()) {
        PanelGap()
        Panel("目录里有无关内容", "${controller.foreignEntries.size} 项") {
            PanelNote(
                "这个目录里已有 ${controller.foreignEntries.size} 项不属于模型库的内容：" +
                    controller.foreignEntries.take(5).joinToString("、") +
                    "。可以换一个目录，也可以确认继续——继续只会在旁边新建库文件，不会动这些内容。",
            )
            Spacer(Modifier.height(10.dp))
            ActionRow(
                "在该目录继续" to { controller.confirmForeign() },
                "换一个目录" to onPickTree,
            )
        }
    }
}

@Composable
private fun ModelsPage(controller: ManagerController) {
    Panel("已安装的模型包", "${controller.models.size} 个") {
        ButtonGrid(
            listOf(
                Triple("刷新列表", NativeIcons.Refresh, { controller.refreshModels() }),
                Triple("校验所选", NativeIcons.Check, { controller.verify(controller.selectedModel) }),
                Triple("查看详情", NativeIcons.Eye, { controller.showDetails(controller.selectedModel) }),
                Triple("删除所选", NativeIcons.Trash, { controller.delete(controller.selectedModel) }),
            ),
        )
        ActionRow(
            "准备路径" to { controller.preparePath(controller.selectedModel) },
        )
        if (controller.pathProgressFraction > 0f || controller.pathProgressText != "—") {
            PanelNote(controller.pathProgressText)
            NativeProgressRibbon(controller.pathProgressFraction)
        }
        NativeDivider()
        if (controller.models.isEmpty()) {
            NativeRow("尚未读取", subtitle = "点「刷新列表」从共享目录读取")
        }
        controller.models.forEachIndexed { index, line ->
            if (index > 0) NativeDivider()
            val modelId = line.substringBefore('@')
            val rest = line.substringAfter('#', "").substringAfter(' ', "")
            NativeRow(
                title = modelId,
                subtitle = rest.ifBlank { "已发布" },
                trailing = if (controller.selectedModel == modelId) "当前" else null,
                current = controller.selectedModel == modelId,
                onClick = { controller.selectModel(modelId) },
            )
        }
        NativeDivider()
        PanelNote("共享模型策略写入库根 models.policy.json；所有 App 读到同一份，SDK 不强制启用/禁用。")
        NativeRow(
            "策略：启用",
            subtitle = "点一下切换（当前 ${if (controller.policyEnabled) "启用" else "停用"}）",
            trailing = if (controller.policyEnabled) "是" else "否",
            onClick = { controller.togglePolicyEnabled() },
        )
        NativeField(controller.policyVersion, { controller.policyVersion = it }, "默认版本（留空=不指定）")
        NativeField(controller.policyMirrors, { controller.policyMirrors = it }, "镜像地址（逗号分隔）")
        ActionRow(
            "读取策略" to { controller.loadPolicy() },
            "保存策略" to { controller.savePolicy() },
        )
        NativeDivider()
        NativeRow("所选模型", trailing = controller.selectedModel)
        NativeDivider()
        NativeRow("详情", subtitle = controller.detailsText)
    }
}

@Composable
private fun TransferPage(controller: ManagerController) {
    // 确认面板放在最上面：点「开始下载」之后，用户第一眼要看到的就是「要不要下」。
    controller.pendingDownload?.let { pending ->
        PanelGap()
        Panel("确认下载", controller.describeBytes(pending.totalBytes)) {
            PanelNote(
                "将向共享目录下载「${pending.key}」，约 ${controller.describeBytes(pending.totalBytes)}。" +
                    if (controller.wifiOnly) "当前设置为仅 Wi-Fi。" else "当前允许移动网络。",
            )
            Spacer(Modifier.height(10.dp))
            ActionRow(
                "确认并下载" to { controller.confirmDownload() },
                "取消" to { controller.cancelPendingDownload() },
            )
        }
    }


    Panel("服务端与目标", controller.selectedModel) {
        NativeField(
            value = controller.serverBase,
            onValueChange = { controller.serverBase = it },
            label = "服务端地址",
        )
        Spacer(Modifier.height(10.dp))
        NativeSectionLabel("下载目标", Modifier.padding(horizontal = NativeTokens.Space.panelPad))
        MODEL_KEYS.forEach { key ->
            NativeRow(
                title = key,
                current = controller.selectedModel == key,
                trailing = if (controller.selectedModel == key) "当前" else null,
                onClick = { controller.selectModel(key) },
            )
        }
        NativeDivider()
        NativeRow(
            "仅 Wi-Fi 下载",
            subtitle = if (controller.wifiOnly) "移动网络下不发请求" else "允许移动网络",
            trailing = if (controller.wifiOnly) "开" else "关",
            onClick = { controller.updateWifiOnly(!controller.wifiOnly) },
        )
        NativeDivider()
        ActionRow(
            "开始下载" to { controller.requestDownload(controller.selectedModel) },
            "暂停" to { controller.pauseDownload() },
        )
        ActionRow(
            "继续" to { controller.resumeDownload(controller.selectedModel) },
            "取消下载" to { controller.cancelDownload() },
        )
    }

    PanelGap()
    Panel("进度", controller.progressText) {
        NativeRow("本机进度", subtitle = controller.progressText, icon = NativeIcons.Transfer)
        NativeProgressRibbon(fraction = fractionOf(controller.progressText))
        Spacer(Modifier.height(10.dp))
        NativeRow("其它 App 的进度", subtitle = controller.crossProgressText)
        ActionRow("跨 App 进度" to { controller.readProgresses() })
    }

    PanelGap()
    Panel("下载队列（${controller.queue.size}）", null) {
        if (controller.queue.isEmpty()) {
            PanelNote("队列为空。下载正在进行时再点「开始下载」，新任务会排在后面。")
        } else {
            controller.queue.forEachIndexed { index, item ->
                if (index > 0) NativeDivider()
                NativeRow(
                    "${item.ref.modelId}@${item.ref.compatVersion}",
                    subtitle = controller.describeBytes(item.bytes),
                    trailing = "#${index + 1}",
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        ActionRow("清空队列" to { controller.clearQueue() })
    }
}

@Composable
private fun ImportPage(controller: ManagerController, onPickLegacy: () -> Unit) {
    Panel("从旧目录导入", controller.selectedModel) {
        PanelNote(
            "旧版本 App 把模型放在自己的私有目录里。选择那个目录后，" +
                "SDK 会校验内容标识再复制进共享库；校验不通过就整包拒绝，绝不混入。",
        )
        Spacer(Modifier.height(10.dp))
        NativeSectionLabel("导入目标（选一个要写入共享库的包）", Modifier.padding(horizontal = NativeTokens.Space.panelPad))
        MODEL_KEYS.forEach { key ->
            NativeRow(
                title = key,
                current = controller.selectedModel == key,
                icon = NativeIcons.Import,
                trailing = if (controller.selectedModel == key) "当前" else null,
                onClick = { controller.selectModel(key) },
            )
        }
        NativeDivider()
        NativeRow(
            "来源",
            subtitle = if (controller.legacyUsePrivate) "私有 filesDir/${controller.legacyPrivatePath}" else "共享目录（需选择）",
            trailing = if (controller.legacyUsePrivate) "私有" else "共享",
        )
        ActionRow(
            "来源：共享目录" to { controller.toggleLegacyUsePrivate(false) },
            "来源：私有旧目录" to { controller.toggleLegacyUsePrivate(true) },
        )
        NativeRow(
            "删旧副本：${if (controller.deleteAfterImport) "开" else "关"}",
            subtitle = "仅对私有旧目录生效",
            onClick = { controller.toggleDeleteAfterImport(!controller.deleteAfterImport) },
        )
        if (controller.legacyUsePrivate) {
            NativeField(
                value = controller.legacyPrivatePath,
                onValueChange = { controller.legacyPrivatePath = it },
                label = "相对 filesDir 的路径",
            )
        } else {
            ActionRow("选择旧目录" to onPickLegacy)
        }
        NativeDivider()
        NativeRow(
            "旧目录",
            subtitle = controller.legacySource?.let { "已选择（不显示原文）" } ?: "未选择",
        )
        Spacer(Modifier.height(10.dp))
        PrimaryAction("导入为 ${controller.selectedModel}") {
            controller.importLegacy(controller.legacySource, controller.selectedModel)
        }
    }
}

@Composable
private fun DiagnosePage(controller: ManagerController) {
    Panel("诊断", controller.statusText) {
        ActionRow("运行诊断并导出报告" to { controller.diagnose() })
        ActionRow(
            "清理残留" to { controller.cleanup() },
            "读取各 App 探针" to { controller.readProbes() },
        )
        NativeDivider()
        NativeRow("报告路径", subtitle = controller.reportPath ?: "（尚未生成）")
        NativeDivider()
        if (controller.findings.isEmpty()) {
            NativeRow("尚未运行", subtitle = "诊断不会改动任何模型文件")
        }
        controller.findings.take(30).forEachIndexed { index, line ->
            if (index > 0) NativeDivider()
            NativeRow(line, subtitle = null)
        }
        Spacer(Modifier.height(8.dp))
        PanelNote("报告里不含目录 URI 原文，只保留不透明标识；可以直接发给支持人员。")
    }
    // 日志是排障信息，只在诊断页出现；其余五页保持干净。
    PanelGap()
    LogPanel(controller)
}

@Composable
private fun AboutPage(
    controller: ManagerController,
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
) {
    // 品牌区：与启动器图标同一标志（icons/android/res/drawable/ic_modelshelf_mark.xml）。
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_modelshelf_mark),
            contentDescription = "ModelShelf 标志",
            modifier = Modifier.size(34.dp),
            colorFilter = ColorFilter.tint(nativeColors().ink),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "ModelShelf",
                style = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Medium, color = nativeColors().ink),
            )
            Text(
                text = "一份模型，多个应用共用",
                style = TextStyle(fontSize = 13.sp, color = nativeColors().ink3),
            )
        }
    }
    PanelGap()

    Panel("外观", "跟随系统时随手机深色模式自动切换") {
        NativeRow(
            "跟随系统",
            subtitle = "手机切换深色时自动跟随",
            current = themeMode == ThemeMode.SYSTEM,
            chevron = true,
            onClick = { onThemeMode(ThemeMode.SYSTEM) },
        )
        NativeDivider()
        NativeRow(
            "浅色",
            current = themeMode == ThemeMode.LIGHT,
            chevron = true,
            onClick = { onThemeMode(ThemeMode.LIGHT) },
        )
        NativeDivider()
        NativeRow(
            "深色",
            current = themeMode == ThemeMode.DARK,
            chevron = true,
            onClick = { onThemeMode(ThemeMode.DARK) },
        )
    }
    PanelGap()

    PanelGap()
    UpdatePanel(controller)
    Panel("关于", ModelLibrarySdk.version) {
        NativeRow("SDK 版本", trailing = ModelLibrarySdk.version)
        NativeDivider()
        NativeRow("库协议版本", trailing = "1")
        NativeDivider()
        NativeRow("存储契约", subtitle = "共享 SAF 目录优先，私有目录仅在用户显式选择时使用")
        Spacer(Modifier.height(10.dp))
        PanelNote(
            "本 App 与业务 App 使用同一个 SDK。区别只在于它把选择目录、下载、校验、删除" +
                "这些动作做成了可点的界面。",
        )
    }

}


/** 更新入口用 Native 行重画，不把库自带的 Material 控件塞进 Native 页面。 */
@Composable
private fun UpdatePanel(controller: ManagerController) {
    val manager = io.github.releasekite.ReleaseKite.manager
    val state by manager.state.collectAsState()
    var routesExpanded by rememberSaveable { mutableStateOf(false) }
    val health = state.routeHealth
    val routes = listOf(io.github.releasekite.core.UpdateRouteSelector.DIRECT_ID) + ModelShelfApp.DOWNLOAD_MIRRORS
    val preferredId = routes.firstOrNull {
        val item = health[it]
        item != null && item.lastSuccessAt > 0 && !item.isCoolingDown
    } ?: io.github.releasekite.core.UpdateRouteSelector.DIRECT_ID
    val preferredLabel = routeLabel(preferredId)
    Panel("更新", updatePhaseLabel(state.phase)) {
        NativeRow(
            "检查更新",
            subtitle = "当前版本 ${state.currentVersionName}",
            trailing = updatePhaseLabel(state.phase),
            chevron = true,
            onClick = {
                controller.log("检查更新 phase=${state.phase}")
                manager.checkNow()
            },
        )
        NativeDivider()
        NativeRow(
            "自动检查更新",
            subtitle = "启动时检查（24 小时内不重复）",
            trailing = if (state.autoCheckEnabled) "开" else "关",
            onClick = { manager.setAutoCheckEnabled(!state.autoCheckEnabled) },
        )
        if (state.betaChannelEnabled) {
            NativeDivider()
            NativeRow(
                "接收预发布版本（Beta）",
                subtitle = "可提前体验新功能，但可能不稳定",
                trailing = if (state.channel == io.github.releasekite.core.UpdateChannel.BETA) "开" else "关",
                onClick = {
                    val target = if (state.channel == io.github.releasekite.core.UpdateChannel.BETA) {
                        io.github.releasekite.core.UpdateChannel.STABLE
                    } else {
                        io.github.releasekite.core.UpdateChannel.BETA
                    }
                    manager.setChannel(target)
                    controller.log("预发布通道 target=${target.name}")
                },
            )
        }
        NativeDivider()
        NativeRow(
            "更新包下载线路",
            subtitle = preferredLabel + " · " + routeStatus(health[preferredId]),
            chevron = true,
            onClick = {
                routesExpanded = !routesExpanded
                controller.log("更新线路 toggle expanded=$routesExpanded")
            },
        )
        if (routesExpanded) {
            PanelNote("线路健康只在下载更新包时记录；版本检查始终直连 GitHub。", alignRowTitle = true)
            routes.forEach { id ->
                NativeDivider()
                NativeRow(routeLabel(id), subtitle = routeStatus(health[id]))
            }
            if (health.isNotEmpty()) {
                NativeDivider()
                ActionRow("重置线路状态" to {
                    manager.resetRouteHealth()
                    controller.log("更新线路已重置 routes=${health.size}")
                })
            }
        }
    }
    PanelGap()
}

private fun routeLabel(id: String): String =
    if (id == io.github.releasekite.core.UpdateRouteSelector.DIRECT_ID) {
        "直连 GitHub"
    } else {
        "镜像 · " + id.removePrefix("https://").removePrefix("http://").trimEnd('/')
    }

private fun routeStatus(health: io.github.releasekite.core.RouteHealth?): String = when {
    health == null -> "首次下载后显示"
    health.isCoolingDown -> "冷却中 · 连续失败 ${health.consecutiveFailures} 次"
    health.consecutiveFailures > 0 -> "最近失败 ${health.consecutiveFailures} 次" + if (health.lastLatencyMs > 0) " · ${health.lastLatencyMs} ms" else ""
    health.lastSuccessAt > 0 -> "正常" + if (health.lastLatencyMs > 0) " · ${health.lastLatencyMs} ms" else ""
    else -> "首次下载后显示"
}

private fun updatePhaseLabel(phase: io.github.releasekite.core.UpdatePhase): String = when (phase) {
    is io.github.releasekite.core.UpdatePhase.Idle -> "未检查"
    is io.github.releasekite.core.UpdatePhase.Checking -> "检查中"
    is io.github.releasekite.core.UpdatePhase.Available -> "发现新版本"
    is io.github.releasekite.core.UpdatePhase.UpToDate -> "已是最新"
    is io.github.releasekite.core.UpdatePhase.CheckFailed -> "检查失败"
    is io.github.releasekite.core.UpdatePhase.Downloading -> "下载中"
    is io.github.releasekite.core.UpdatePhase.Verifying -> "校验中"
    is io.github.releasekite.core.UpdatePhase.DownloadFailed -> "下载失败"
    is io.github.releasekite.core.UpdatePhase.NeedInstallPermission -> "需要安装权限"
    is io.github.releasekite.core.UpdatePhase.RolloutPending -> "分批推送中"
    else -> phase.javaClass.simpleName
}

// --------------------------------------------------------------------- 基础件

/** 面板里的说明文字：左右各留 18dp，不贴面板边缘。 */
@Composable
private fun PanelNote(text: String, alignRowTitle: Boolean = false) {
    Text(
        text,
        style = NativeTokens.caption(),
        color = nativeColors().ink2,
        modifier = Modifier.padding(
            start = NativeTokens.Space.panelPad + if (alignRowTitle) 42.dp else 0.dp,
            end = NativeTokens.Space.panelPad,
            top = 2.dp,
            bottom = 6.dp,
        ),
    )
}

/** 玻璃面板 + 标题行 + 内容。 */
@Composable
private fun Panel(
    title: String,
    summary: String?,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 6.dp)) {
            Box(Modifier.padding(horizontal = NativeTokens.Space.panelPad, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { PanelHeader(title, summary) }
                    headerAction?.invoke()
                }
            }
            content()
        }
    }
}

/** 面板标题右端的小提示按钮：20dp 玻璃圆点，点击弹出说明。 */
@Composable
private fun InfoDot(onClick: () -> Unit) {
    val c = nativeColors()
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(c.well)
            .border(0.5.dp, c.rimTop, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text("!", style = NativeTokens.caption().copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = c.tint)
    }
}

/** 共享模式说明：用一屏讲清“一份实体 / 管理 App / 业务 App / 私有与缓存”四层。 */
@Composable
private fun SharingDialog(onDismiss: () -> Unit) {
    val c = nativeColors()
    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = NativeTokens.Space.panelPad, vertical = 18.dp)) {
                Text("共享是怎么工作的", style = NativeTokens.title(), color = c.ink)
                Spacer(Modifier.height(6.dp))
                PanelNote("这里说的“共享”有四层，平时只看到其中一层是正常的。")
                Spacer(Modifier.height(12.dp))
                SharingPoint("① 一份实体", "模型只存在你授权的共享目录里，按内容摘要分目录；发布后只读，所有 App 读的是同一份。")
                Spacer(Modifier.height(10.dp))
                SharingPoint("② 管理 App", "负责选目录、下载、校验、删除。它不保存模型的第二份副本。")
                Spacer(Modifier.height(10.dp))
                SharingPoint("③ 业务 App", "通过 SDK 绑定同一个目录；不同签名的 App 也能共用，不需要重复下载。")
                Spacer(Modifier.height(10.dp))
                SharingPoint("④ 私有与缓存", "没选共享目录时用私有目录；pathFor 的副本和缓存只为本 App 提速，不是第二份共享实体。")
                Spacer(Modifier.height(16.dp))
                PrimaryAction("知道了", onDismiss)
            }
        }
    }
}

@Composable
private fun SharingPoint(label: String, body: String) {
    val c = nativeColors()
    Text(label, style = NativeTokens.caption(), color = c.ink2)
    Spacer(Modifier.height(2.dp))
    Text(body, style = NativeTokens.body(), color = c.ink)
}

/** 两个次要按钮一行；文字保持原样供验收脚本定位。 */
@Composable
private fun ActionRow(vararg actions: Pair<String, () -> Unit>) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = NativeTokens.Space.panelPad, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        actions.forEach { (label, action) ->
            NativeSecondaryButton(label, action, Modifier.weight(1f))
        }
    }
}

/** 一屏一个的主按钮：琥珀填充、ink 文字。 */
@Composable
private fun PrimaryAction(label: String, action: () -> Unit) {
    val c = nativeColors()
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = NativeTokens.Space.panelPad, vertical = 10.dp)
            .height(50.dp)
            .clip(CircleShape)
            .background(c.glow)
            .clickable(onClick = action),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = NativeTokens.body(FontWeight.SemiBold), color = c.ink)
    }
}

/** 表单字段：玻璃底 + 0.6pt rim，保持可编辑（服务端地址、私有路径）。 */
@Composable
private fun NativeField(value: String, onValueChange: (String) -> Unit, label: String) {
    val c = nativeColors()
    Column(Modifier.padding(horizontal = NativeTokens.Space.panelPad, vertical = 6.dp)) {
        Text(label, style = NativeTokens.label(FontWeight.Normal), color = c.ink2)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(NativeTokens.Radius.ribbon))
                .background(c.well)
                .border(0.6.dp, c.hairline, RoundedCornerShape(NativeTokens.Radius.ribbon))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = NativeTokens.Type.bodySize,
                    color = c.ink,
                ),
                cursorBrush = SolidColor(c.tint),
            )
        }
    }
}

/** 运行日志：最后 40 行等宽小字。 */
@Composable
private fun LogPanel(controller: ManagerController) {
    val c = nativeColors()
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(NativeTokens.Space.panelPad)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("运行日志", style = NativeTokens.body(FontWeight.SemiBold), color = c.ink)
                Spacer(Modifier.width(8.dp))
                Text("logcat · MANAGER", style = NativeTokens.caption(), color = c.ink3)
            }
            Spacer(Modifier.height(8.dp))
            if (controller.logs.isEmpty()) {
                Text("（暂无）", style = NativeTokens.caption(), color = c.ink2)
            }
            controller.logs.takeLast(40).forEach { line ->
                Text(
                    line,
                    style = NativeTokens.caption().copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    ),
                    color = c.ink2,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }
        }
    }
}

/**
 * 从「12.3 MiB / 43.9 MiB」这类进度文案里抠出比例；抠不出来就返回 0，
 * 进度带只是辅助，不能因为它崩掉整个页面。
 */
private fun fractionOf(text: String): Float {
    val match = Regex("""([\d.]+)\s*MiB\s*/\s*([\d.]+)\s*MiB""").find(text) ?: return 0f
    val (a, b) = match.destructured
    val total = b.toFloatOrNull() ?: return 0f
    if (total <= 0f) return 0f
    return ((a.toFloatOrNull() ?: 0f) / total).coerceIn(0f, 1f)
}
