package com.modelshelf.manager

import androidx.core.content.edit
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.modelshelf.core.EnsureResult
import com.modelshelf.core.ModelRef
import com.modelshelf.core.ModelSource
import com.modelshelf.core.StorageSelection
import com.modelshelf.core.TransferPolicy
import com.modelshelf.sdk.LibraryOpen
import com.modelshelf.sdk.ModelLibrary
import com.modelshelf.sdk.ModelLibrarySdk
import com.modelshelf.sdk.TransferControl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 前台服务：把一次 `ensure` 放到服务里跑，App 退到后台也不中断。
 *
 * SDK 保持纯挂起函数，不感知进程生命周期；「后台」是宿主 App 的职责——
 * 这也是 PRD 里「SDK 不做常驻」的边界。服务只负责执行与通知，锁、续传、
 * 校验仍然全部由 SDK 保证。
 */
class TransferService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var library: ModelLibrary? = null
    private val control = TransferControl()
    private var currentLabel: String = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                control.pause()
                log("后台服务 暂停")
                return START_NOT_STICKY
            }
            ACTION_RESUME -> {
                control.resume()
                log("后台服务 继续")
                return START_NOT_STICKY
            }
            ACTION_CANCEL -> {
                intent.getStringExtra(EXTRA_DIGEST)?.let { publish(it, "cancelled") }
                log("后台服务 取消（已写入的字节保留）")
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> start(intent)
        }
        return START_NOT_STICKY
    }

    private fun start(intent: Intent) {
        val modelId = intent.getStringExtra(EXTRA_MODEL_ID) ?: return stopSelf()
        val version = intent.getIntExtra(EXTRA_VERSION, 0)
        val digest = intent.getStringExtra(EXTRA_DIGEST) ?: return stopSelf()
        val url = intent.getStringExtra(EXTRA_URL) ?: return stopSelf()
        val allowMetered = intent.getBooleanExtra(EXTRA_ALLOW_METERED, true)
        val reference = ModelRef(modelId, version, digest)
        currentLabel = "$modelId@$version"
        getSharedPreferences(PREFS, MODE_PRIVATE).edit { remove("result:$digest") }
        startForeground(NOTIFICATION_ID, notification("正在准备下载 $currentLabel", 0, 0))
        log("后台服务 启动 $reference")

        job?.cancel()
        job = scope.launch {
            val lib = openLibrary() ?: run {
                log("后台服务 打开库失败，结束")
                stopSelf()
                return@launch
            }
            library = lib
            while (true) {
                if (control.isPaused) {
                    awaitResume()
                    continue
                }
                when (val result = lib.ensure(
                    reference,
                    ModelSource(url, digest),
                    TransferPolicy(allowMeteredNetwork = allowMetered),
                    control,
                )) {
                    is EnsureResult.Ready -> {
                        log(
                            "下载完成 $reference bytes=${result.bytes} network=${result.networkBytes} " +
                                "resumedFrom=${result.resumedFromBytes}",
                        )
                        notify("下载完成 $currentLabel", 100, 100)
                        publish(digest, "ready")
                        break
                    }
                    is EnsureResult.Paused -> {
                        log("后台服务 已暂停 ${result.bytesWritten}/${result.totalBytes}")
                        notify("已暂停 $currentLabel", result.bytesWritten, result.totalBytes)
                    }
                    is EnsureResult.Failed -> {
                        log("下载失败 $reference：${result.error.code} ${result.error.message}")
                        notify("下载失败 $currentLabel", 0, 0)
                        publish(digest, "failed:${result.error.code}")
                        break
                    }
                }
            }
            lib.close()
            library = null
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private suspend fun awaitResume() {
        while (control.isPaused) delay(200)
        log("后台服务 恢复下载")
    }

    private fun openLibrary(): ModelLibrary? {
        val saved = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_TREE, null)
        val selection = if (saved != null) StorageSelection.SharedTree(saved) else StorageSelection.Auto
        return when (val open = ModelLibrarySdk.open(this, selection)) {
            is LibraryOpen.Ready -> open.library
            is LibraryOpen.Rejected -> {
                log("后台服务 open rejected status=${open.status} code=${open.error.code}")
                null
            }
            is LibraryOpen.RequiresConfirmation -> null
            is LibraryOpen.RequiresIdentityConfirmation -> {
                log("后台服务 open requires identity confirmation")
                null
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        library?.close()
        super.onDestroy()
    }

    private fun ensureChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(CHANNEL, "模型下载", NotificationManager.IMPORTANCE_LOW)
        manager.createNotificationChannel(channel)
    }

    private fun notification(text: String, bytes: Long, total: Long): Notification {
        val builder = NotificationCompat.Builder(this, CHANNEL)
            .setContentTitle("模型共享库")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
        if (total > 0) {
            builder.setProgress(100, ((bytes * 100) / total).toInt(), false)
        }
        return builder.build()
    }

    private fun notify(text: String, bytes: Long, total: Long) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification(text, bytes, total))
    }

    private fun publish(digest: String, value: String) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit { putString("result:$digest", value) }
    }

    private fun log(line: String) = Log.i(TAG, line)

    companion object {
        const val TAG = "MANAGER"
        const val ACTION_START = "com.modelshelf.manager.START"
        const val ACTION_PAUSE = "com.modelshelf.manager.PAUSE"
        const val ACTION_RESUME = "com.modelshelf.manager.RESUME"
        const val ACTION_CANCEL = "com.modelshelf.manager.CANCEL"
        const val EXTRA_MODEL_ID = "modelId"
        const val EXTRA_VERSION = "version"
        const val EXTRA_DIGEST = "digest"
        const val EXTRA_URL = "url"
        const val EXTRA_ALLOW_METERED = "allowMetered"
        private const val CHANNEL = "modelshelf-transfer"
        private const val NOTIFICATION_ID = 4101
        private const val PREFS = "modelshelf-manager"
        private const val KEY_TREE = "treeUri"

        fun start(context: Context, modelId: String, version: Int, digest: String, url: String, allowMetered: Boolean) {
            val intent = Intent(context, TransferService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_MODEL_ID, modelId)
                putExtra(EXTRA_VERSION, version)
                putExtra(EXTRA_DIGEST, digest)
                putExtra(EXTRA_URL, url)
                putExtra(EXTRA_ALLOW_METERED, allowMetered)
            }
            context.startForegroundService(intent)
        }

        fun control(context: Context, action: String, digest: String? = null) {
            val intent = Intent(context, TransferService::class.java).setAction(action)
            if (digest != null) intent.putExtra(EXTRA_DIGEST, digest)
            context.startService(intent)
        }

        /** 服务把终态写进 prefs，控制器轮询它决定队列是否继续（跨进程也能读到）。 */
        fun resultOf(context: Context, digest: String): String? =
            context.getSharedPreferences(PREFS, MODE_PRIVATE).getString("result:$digest", null)
    }
}
