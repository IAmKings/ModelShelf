package com.modelshelf.manager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modelshelf.sdk.ModelLibrarySdk

private val PAGES = listOf("存储位置", "模型列表", "传输", "导入", "诊断", "关于")
private val MODEL_KEYS = listOf("embedding-large", "asr-streaming", "smoke-tiny", "embedding-large-v2")

/**
 * 中心管理 App 的六个页面。
 *
 * 页面只做两件事：把按钮点击转成 [ManagerController] 的调用，把 controller 的状态渲染出来。
 * 没有业务逻辑——所有判定都在 SDK 里，管理 App 不重复实现一套。
 */
@Composable
internal fun ManagerApp(
    controller: ManagerController,
    onPickTree: () -> Unit,
    onPickLegacy: () -> Unit,
) {
    var page by remember { mutableStateOf(0) }
    Column(modifier = Modifier.padding(12.dp)) {
        Text("共享模型库", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("状态：${controller.statusText}", fontSize = 13.sp)
        Text(controller.locationText, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        // 六个页签在窄屏上放不下一行。ScrollableTabRow 会把后两个页签推到屏幕外，
        // 变成一个必须横向滑动才发现的隐藏入口——改成两行三列，谁都看得见。
        Column(modifier = Modifier.fillMaxWidth()) {
            PAGES.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { title ->
                        val index = PAGES.indexOf(title)
                        Tab(
                            selected = page == index,
                            onClick = { page = index },
                            modifier = Modifier.weight(1f),
                            text = { Text(title, fontSize = 12.sp) },
                        )
                    }
                    repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            when (page) {
                0 -> StoragePage(controller, onPickTree)
                1 -> ModelsPage(controller)
                2 -> TransferPage(controller)
                3 -> ImportPage(controller, onPickLegacy)
                4 -> DiagnosePage(controller)
                else -> AboutPage(controller)
            }
            Spacer(Modifier.height(12.dp))
            LogPanel(controller)
        }
    }
}

@Composable
private fun StoragePage(controller: ManagerController, onPickTree: () -> Unit) {
    Section("共享目录") {
        Text(
            "业务 App 与中心 App 读同一份已发布内容。目录由系统选择器授权，" +
                "撤销授权后本 App 立刻失去访问，其他 App 的授权不受影响。",
            fontSize = 12.sp,
        )
        Buttons(
            "选择共享目录" to onPickTree,
            "重新打开(Auto)" to { controller.openAuto() },
            "改用私有目录" to { controller.openPrivate() },
            "撤销本 App 授权" to { controller.revokeShare() },
        )
    }
    if (controller.foreignEntries.isNotEmpty()) {
        Section("目录里有无关内容") {
            Text(
                "这个目录里已有 ${controller.foreignEntries.size} 项不属于模型库的内容：" +
                    controller.foreignEntries.take(5).joinToString("、") +
                    "。可以换一个目录，也可以确认继续——继续只会在旁边新建库文件，不会动这些内容。",
                fontSize = 12.sp,
            )
            Buttons(
                "在该目录继续" to { controller.confirmForeign() },
                "换一个目录" to onPickTree,
            )
        }
    }
    Section("当前状态") {
        KeyValue("状态", controller.statusText)
        KeyValue("位置", controller.locationText)
        KeyValue("上次选择的目录", controller.openSharedFromPrefs()?.let { "已记住（不显示原文）" } ?: "无")
    }
}

@Composable
private fun ModelsPage(controller: ManagerController) {
    Section("已安装的模型包") {
        // 四个按钮一行会超出窄屏：两行两列，保证「查看详情」永远可点
        Buttons(
            "刷新列表" to { controller.refreshModels() },
            "校验所选" to { controller.verify(controller.selectedModel) },
        )
        Buttons(
            "删除所选" to { controller.delete(controller.selectedModel) },
            "查看详情" to { controller.showDetails(controller.selectedModel) },
        )
        KeyValue("详情", controller.detailsText)
        if (controller.models.isEmpty()) Text("（尚未读取，点刷新列表）", fontSize = 12.sp)
        controller.models.forEach { Text(it, fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp)) }
        Text("所选模型：${controller.selectedModel}", fontSize = 12.sp)
    }
}

@Composable
private fun TransferPage(controller: ManagerController) {
    Section("服务端与目标") {
        OutlinedTextField(
            value = controller.serverBase,
            onValueChange = { controller.serverBase = it },
            label = { Text("服务端地址") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text("下载目标", fontSize = 12.sp)
        MODEL_KEYS.forEach { key ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { controller.selectedModel = key },
                    modifier = Modifier.padding(end = 6.dp, top = 4.dp),
                ) { Text(if (controller.selectedModel == key) "● $key" else key, fontSize = 12.sp) }
            }
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("仅 Wi-Fi 下载", fontSize = 12.sp)
            Switch(
                checked = controller.wifiOnly,
                onCheckedChange = { controller.updateWifiOnly(it) },
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Buttons(
            "开始下载" to { controller.requestDownload(controller.selectedModel) },
            "暂停" to { controller.pauseDownload() },
        )
        controller.pendingDownload?.let { pending ->
            Section("确认下载") {
                Text(
                    "将向共享目录下载「${pending.key}」，约 ${controller.describeBytes(pending.totalBytes)}。" +
                        if (controller.wifiOnly) "当前设置为仅 Wi-Fi。" else "当前允许移动网络。",
                    fontSize = 12.sp,
                )
                Buttons(
                    "确认并下载" to { controller.confirmDownload() },
                    "取消" to { controller.cancelPendingDownload() },
                )
            }
        }
        Buttons(
            "继续" to { controller.resumeDownload(controller.selectedModel) },
            "取消下载" to { controller.cancelDownload() },
            "跨 App 进度" to { controller.readProgresses() },
        )
        KeyValue("进度", controller.progressText)
        KeyValue("其它 App 的进度", controller.crossProgressText)
        Section("下载队列（${controller.queue.size}）") {
            if (controller.queue.isEmpty()) {
                Text("队列为空。下载正在进行时再点「开始下载」，新任务会排在后面。", fontSize = 12.sp)
            } else {
                controller.queue.forEach { item ->
                    Text(
                        "${item.ref.modelId}@${item.ref.compatVersion} · ${controller.describeBytes(item.bytes)}",
                        fontSize = 12.sp,
                    )
                }
            }
            Buttons("清空队列" to { controller.clearQueue() })
        }
    }
}

@Composable
private fun ImportPage(controller: ManagerController, onPickLegacy: () -> Unit) {
    Section("从旧目录导入") {
        Text(
            "旧版本 App 把模型放在自己的私有目录里。选择那个目录后，" +
                "SDK 会校验内容标识再复制进共享库；校验不通过就整包拒绝，绝不混入。",
            fontSize = 12.sp,
        )
        Text("导入目标（选一个要写入共享库的包）", fontSize = 12.sp)
        MODEL_KEYS.forEach { key ->
            OutlinedButton(
                onClick = { controller.selectedModel = key },
                modifier = Modifier.padding(end = 6.dp, top = 4.dp),
            ) { Text(if (controller.selectedModel == key) "● $key" else key, fontSize = 12.sp) }
        }
        Buttons(
            "来源：共享目录" to { controller.toggleLegacyUsePrivate(false) },
            "来源：私有旧目录" to { controller.toggleLegacyUsePrivate(true) },
            "删旧副本：${if (controller.deleteAfterImport) "开" else "关"}" to {
                controller.toggleDeleteAfterImport(!controller.deleteAfterImport)
            },
        )
        KeyValue("当前来源", if (controller.legacyUsePrivate) "私有 filesDir/${controller.legacyPrivatePath}" else "共享目录（需选择）")
        if (controller.legacyUsePrivate) {
            OutlinedTextField(
                value = controller.legacyPrivatePath,
                onValueChange = { controller.legacyPrivatePath = it },
                label = { Text("相对 filesDir 的路径") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            OutlinedButton(onClick = onPickLegacy) { Text("选择旧目录") }
        }
        Button(onClick = {
            controller.importLegacy(controller.legacySource, controller.selectedModel)
        }) { Text("导入为 ${controller.selectedModel}") }
        KeyValue("旧目录", controller.legacySource?.let { "已选择（不显示原文）" } ?: "未选择")
    }
}

@Composable
private fun DiagnosePage(controller: ManagerController) {
    Section("诊断") {
        Buttons(
            "运行诊断并导出报告" to { controller.diagnose() },
            "清理残留" to { controller.cleanup() },
            "读取各 App 探针" to { controller.readProbes() },
        )
        KeyValue("报告路径", controller.reportPath ?: "（尚未生成）")
        if (controller.findings.isEmpty()) Text("（尚未运行）", fontSize = 12.sp)
        controller.findings.forEach { Text(it, fontSize = 12.sp, modifier = Modifier.padding(vertical = 1.dp)) }
        Text(
            "报告里不含目录 URI 原文，只保留不透明标识；可以直接发给支持人员。",
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun AboutPage(controller: ManagerController) {
    Section("关于") {
        KeyValue("SDK 版本", ModelLibrarySdk.version)
        KeyValue("库协议版本", "1")
        KeyValue("存储契约", "共享 SAF 目录优先，私有目录仅在用户显式选择时使用")
        Text(
            "本 App 与业务 App 使用同一个 SDK。区别只在于它把选择目录、下载、校验、删除" +
                "这些动作做成了可点的界面。",
            fontSize = 12.sp,
        )
        Buttons("回到 Auto" to { controller.openAuto() })
    }
}

// --------------------------------------------------------------------- 基础件

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun Buttons(vararg actions: Pair<String, () -> Unit>) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
        actions.forEach { (label, action) ->
            OutlinedButton(onClick = action) { Text(label, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun KeyValue(key: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text("$key：", fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 12.sp)
    }
}

@Composable
private fun LogPanel(controller: ManagerController) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text("运行日志（同时写入 logcat 标签 MANAGER）", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Divider()
            if (controller.logs.isEmpty()) Text("（暂无）", fontSize = 11.sp)
            controller.logs.forEach { Text(it, fontSize = 10.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) }
        }
    }
}
