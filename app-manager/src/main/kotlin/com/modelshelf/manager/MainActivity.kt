package com.modelshelf.manager

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

/**
 * 中心管理 App。六个页面全部通过 `:sdk` 公共接口操作共享库，不碰内部类——
 * 管理 App 与业务 App 走同一条代码路径，验收过的行为才对两者同时成立。
 */
class MainActivity : ComponentActivity() {

    private lateinit var controller: ManagerController

    private val treePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = grantedUri(result.resultCode, result.data)
        if (uri == null) {
            controller.log("选择目录已取消")
            return@registerForActivityResult
        }
        controller.onTreeGranted(uri)
    }

    private val legacyPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = grantedUri(result.resultCode, result.data)
        if (uri == null) {
            controller.log("选择旧目录已取消")
            return@registerForActivityResult
        }
        controller.legacySource = uri
        controller.log("已选择旧目录（不记录原文），可从「导入」页发起导入")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = ManagerController(applicationContext)
        controller.attach(applicationContext)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ManagerApp(controller, onPickTree = { pickTree(DEFAULT_TREE) }, onPickLegacy = { pickTree(null) })
                }
            }
        }
        controller.openAuto()
    }

    override fun onDestroy() {
        controller.close()
        super.onDestroy()
    }

    /** 成功则取持久授权并返回 URI 字符串；取消或授权失败返回 null。 */
    private fun grantedUri(resultCode: Int, data: Intent?): String? {
        if (resultCode != Activity.RESULT_OK) return null
        val uri = data?.data ?: return null
        return try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
            uri.toString()
        } catch (error: SecurityException) {
            controller.log("授权失败：${error.message}")
            null
        }
    }

    private fun pickTree(initial: String?) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            if (initial != null) putExtra("android.provider.extra.INITIAL_URI", Uri.parse(initial))
        }
        if (initial != null) treePicker.launch(intent) else legacyPicker.launch(intent)
    }

    private companion object {
        /** 选择器直接落到品牌目录，少点两层；目录不存在时系统会显示 Documents 根。 */
        const val DEFAULT_TREE =
            "content://com.android.externalstorage.documents/document/primary%3ADocuments%2FModelLibrary"
    }
}
