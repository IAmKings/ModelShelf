package com.modelshelf.sample

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.modelshelf.core.ModelRef
import com.modelshelf.core.ModelSource
import com.modelshelf.core.PackageState
import com.modelshelf.core.StorageSelection
import com.modelshelf.core.TransferPolicy
import com.modelshelf.sdk.LibraryOpen
import com.modelshelf.sdk.ModelLibrary
import com.modelshelf.sdk.ModelLibrarySdk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * 最小接入示例：只依赖发布坐标 `com.modelshelf:modelshelf-sdk`。
 *
 * 真实接入时把 [MANIFEST_URL] 换成你们自己的模型清单地址；示例里留空，避免默认就去下载。
 */
class MainActivity : Activity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var library: ModelLibrary? = null
    private lateinit var output: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        output = TextView(this).apply {
            textSize = 12f
            setPadding(32, 32, 32, 32)
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(output)
            addView(button("打开库（Auto）") { open(StorageSelection.Auto) })
            addView(button("选择共享目录") { pickDirectory() })
            addView(button("查看模型状态") { query() })
            addView(button("读 1 MiB") { read() })
            addView(button("下载示例模型") { ensure() })
        }
        setContentView(ScrollView(this).apply { addView(root) })
        open(StorageSelection.Auto)
    }

    private fun button(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { onClick() }
    }

    private fun pickDirectory() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_TREE)
    }

    @Deprecated("示例用旧 API 保持依赖最小；正式接入可直接用 ActivityResultContracts")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_TREE) return
        val uri: Uri? = data?.data
        if (resultCode != RESULT_OK || uri == null) {
            show("选择目录已取消：不会下载任何模型")
            return
        }
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
        )
        open(StorageSelection.SharedTree(uri.toString()))
    }

    private fun open(selection: StorageSelection) {
        scope.launch {
            when (val result = ModelLibrarySdk.open(this@MainActivity, selection)) {
                is LibraryOpen.Ready -> {
                    library = result.library
                    show("已打开：${result.status} ${result.location.kind} ${result.location.opaqueRootId}")
                }
                is LibraryOpen.Rejected -> show("打不开：${result.status} ${result.error.code}")
                is LibraryOpen.RequiresConfirmation -> show("目录里有无关文件，需要确认：${result.foreignEntries.take(3)}")
                is LibraryOpen.RequiresIdentityConfirmation -> show("目录的库身份变了，需要确认后继续")
            }
        }
    }

    private fun query() {
        val lib = library ?: return show("还没打开库")
        scope.launch {
            val state = runCatching { lib.query(SAMPLE_REF) }.getOrElse { return@launch show("查询失败：$it") }
            show("${state.ref} → ${describe(state)}")
        }
    }

    private fun read() {
        val lib = library ?: return show("还没打开库")
        scope.launch {
            runCatching {
                lib.openModel(SAMPLE_REF).use { handle ->
                    FileInputStream(handle.fileDescriptor).use { input ->
                        val buffer = ByteArray(1024 * 1024)
                        val read = input.read(buffer)
                        val digest = MessageDigest.getInstance("SHA-256").apply {
                            update(buffer, 0, maxOf(read, 0))
                        }.digest().take(8).joinToString("") { "%02x".format(it) }
                        show("读到 ${handle.entry} ${handle.sizeBytes} 字节，前 1 MiB 摘要 $digest")
                    }
                }
            }.onFailure { show("读取失败：${it.message}") }
        }
    }

    private fun ensure() {
        if (MANIFEST_URL.isBlank()) return show("示例没有配置 MANIFEST_URL：把你们自己的清单地址填进来再试")
        val lib = library ?: return show("还没打开库")
        scope.launch {
            runCatching {
                lib.ensure(SAMPLE_REF, ModelSource(MANIFEST_URL, SAMPLE_REF.packageDigest), TransferPolicy())
            }.onSuccess { show("下载结果：$it") }.onFailure { show("下载失败：${it.message}") }
        }
    }

    private fun describe(state: PackageState): String = when (state) {
        is PackageState.Ready -> "READY ${state.bytes} 字节"
        is PackageState.Partial -> "下载中 ${state.bytesWritten}/${state.totalBytes}"
        is PackageState.Missing -> "缺失"
        is PackageState.Deleting -> "删除中"
        is PackageState.Broken -> "损坏 ${state.error.code}"
    }

    private fun show(line: String) {
        Log.i(TAG, line)
        runOnUiThread {
            output.text = "${output.text}\n$line"
        }
    }

    private companion object {
        const val TAG = "CONSUMER"

        /** 替换成你们自己的清单地址；留空时「下载示例模型」只提示不联网。 */
        const val MANIFEST_URL = ""
        const val REQUEST_TREE = 1001

        /** 示例沿用仓库里的 smoke-tiny@1，接入时换成你们真实的 modelId/版本/摘要。 */
        val SAMPLE_REF = ModelRef(
            modelId = "smoke-tiny",
            compatVersion = 1,
            packageDigest = "21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c",
        )
    }
}
