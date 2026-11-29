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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.modelshelf.design.NativeTheme
import com.modelshelf.design.ThemeMode

/**
 * 中心管理 App。六个页面全部通过 `:sdk` 公共接口操作共享库，不碰内部类——
 * 管理 App 与业务 App 走同一条代码路径，验收过的行为才对两者同时成立。
 */
class MainActivity : ComponentActivity() {

    private lateinit var controller: ManagerController

    /** 外观选择：进程内保持状态，落盘在 [ThemePrefs]，重启后恢复。 */
    private var themeMode by mutableStateOf(ThemeMode.SYSTEM)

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
        // 内容画到状态栏/导航栏底下：顶部冷雾要连续，不能留一条系统白条。
        WindowCompat.setDecorFitsSystemWindows(window, false)
        controller = ManagerController(applicationContext)
        controller.attach(applicationContext)
        themeMode = ThemePrefs.read(this)
        controller.log("theme mode=${themeMode.name}")
        setContent {
            NativeTheme(themeMode) {
                // 状态栏/导航栏图标跟着明暗走，否则深色界面上会看不见时间与电量。
                LaunchedThemeBars(themeMode)
                MaterialTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
                        ManagerApp(
                            controller,
                            onPickTree = { pickTree(DEFAULT_TREE, legacy = false) },
                            onPickLegacy = { pickTree(DOCUMENTS_ROOT, legacy = true) },
                            themeMode = themeMode,
                            onThemeMode = { mode ->
                                themeMode = mode
                                ThemePrefs.write(this@MainActivity, mode)
                                controller.log("theme mode=${mode.name}")
                            },
                        )
                        // 全局更新弹窗 + 冷启动检查 + 通知权限处理。
                        val colors = com.modelshelf.design.nativeColors()
                        io.github.releasekite.compose.ReleaseKiteHost(
                            style = io.github.releasekite.compose.ReleaseKiteDialogStyle(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(26f.dp),
                                containerColor = colors.canvas,
                            ),
                        )
                        }
                    }
                }
            }
        }
        controller.openSavedOrAuto()
    }

    /** 把深浅写进系统栏：深色用浅色图标，浅色用深色图标。 */
    @androidx.compose.runtime.Composable
    private fun LaunchedThemeBars(mode: ThemeMode) {
        val dark = when (mode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        }
        androidx.compose.runtime.LaunchedEffect(dark) {
            controller.log("theme dark=$dark")
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
            // 系统栏透明，让顶部的冷雾渐变真正延伸到屏幕边缘。
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            @Suppress("DEPRECATION")
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
        }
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

    private fun pickTree(initial: String, legacy: Boolean) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            putExtra("android.provider.extra.INITIAL_URI", Uri.parse(initial))
        }
        // 两个入口都带 INITIAL_URI，必须由调用方说明意图：
        // 早先按 `initial != null` 分派，导致「选导入来源」也被当成「换库根」。
        if (legacy) legacyPicker.launch(intent) else treePicker.launch(intent)
    }

    private companion object {
        /** 选择器直接落到品牌目录，少点两层；目录不存在时系统会显示 Documents 根。 */
        const val DEFAULT_TREE =
            "content://com.android.externalstorage.documents/document/primary%3ADocuments%2FModelLibrary"

        /** 导入来源固定在 Documents 根，少点一层且不依赖上次位置。 */
        const val DOCUMENTS_ROOT =
            "content://com.android.externalstorage.documents/document/primary%3ADocuments"
    }
}

/** 外观选择只属于界面，不进 SDK；单独一份 prefs，清数据才会回到跟随系统。 */
internal object ThemePrefs {
    private const val FILE = "modelshelf-theme"
    private const val KEY = "mode"

    fun read(context: android.content.Context): ThemeMode =
        ThemeMode.parse(
            context.getSharedPreferences(FILE, android.content.Context.MODE_PRIVATE).getString(KEY, null),
        )

    fun write(context: android.content.Context, mode: ThemeMode) {
        context.getSharedPreferences(FILE, android.content.Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, mode.name)
            .apply()
    }
}
