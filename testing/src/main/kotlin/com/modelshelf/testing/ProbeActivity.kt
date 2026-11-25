package com.modelshelf.testing

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.system.Os
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.FileOutputStream

/**
 * 平台能力探针（T1）。回答两个决定架构的问题：
 *
 * 1. SAF 授权能否跨 App 重启持久化，以及两个**不同签名**的 App 能否各自持久持有同一目录。
 * 2. 共享目录（FUSE 之上的外部存储）上，`FileChannel.tryLock()` 是否提供跨进程排他，
 *    以及持锁进程被杀后锁是否由内核释放。
 *
 * 结论只以真机实测为准，探针结果同时写 logcat（tag=PROBE）与屏幕，便于宿主脚本采集。
 */
class ProbeActivity : Activity() {

    private lateinit var output: TextView
    private lateinit var status: TextView
    private var pendingChildName: String? = null

    private val prefs by lazy { getSharedPreferences("probe", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "app=${packageName} pid=${android.os.Process.myPid()} 探针启动")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        status = TextView(this).apply { textSize = 15f }
        output = TextView(this).apply {
            textSize = 12f
            setTextIsSelectable(true)
        }

        root.addView(status)
        root.addView(button("1. 绑定共享目录（系统选择器）") { pickTree() })
        root.addView(button("2. 查看当前授权与目录内容") { dumpState() })
        root.addView(button("3. 独占锁：立即尝试（不持锁）") { probeExclusiveLock(holdSeconds = 0) })
        root.addView(button("4. 独占锁：持锁 20 秒（供另一个 App 竞争）") { probeExclusiveLock(holdSeconds = 20) })
        root.addView(button("5. 共享锁：立即尝试") { probeSharedLock(holdSeconds = 0) })
        root.addView(button("5b. 共享锁：持锁 15 秒") { probeSharedLock(holdSeconds = 15) })
        root.addView(button("6. 写入-读回-删除自检") { writeReadDelete() })

        setContentView(ScrollView(this).apply { addView(root) })
        refreshStatus()
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false // 默认全大写会改写 ASCII 标签，导致脚本定位不稳定
        gravity = Gravity.START or Gravity.CENTER_VERTICAL
        setOnClickListener { action() }
    }

    // ---------- 授权 ----------

    private fun pickTree() {
        val start = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION,
            )
            // 直接落到目标目录，避免在系统选择器里逐层导航（验收脚本需要可重复）
            putExtra(
                "android.provider.extra.INITIAL_URI",
                Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADocuments%2FModelLibrary"),
            )
        }
        startActivityForResult(start, REQUEST_TREE)
    }

    @Deprecated("平台探针沿用经典回调，避免为测试代码引入 activity-ktx")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_TREE) return
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) {
            record("pick_tree result=CANCELED（用户取消，应给出指引而不是直接下载）")
            return
        }
        // 只申请读+写，不接受提供方塞进来的其它位：lint 的 WrongConstant 指的就是这件事。
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        try {
            contentResolver.takePersistableUriPermission(uri, flags)
            prefs.edit().putString(KEY_TREE, uri.toString()).putInt(KEY_FLAGS, flags).apply()
            record("pick_tree result=OK uri=$uri flags=$flags persist=OK")
        } catch (e: SecurityException) {
            record("pick_tree persist=FAIL ${e.javaClass.simpleName}: ${e.message}")
        }
        refreshStatus()
    }

    private fun treeUri(): Uri? = prefs.getString(KEY_TREE, null)?.let(Uri::parse)

    private fun refreshStatus() {
        val uri = treeUri()
        status.text = if (uri == null) {
            "未绑定目录（app=${packageName}）"
        } else {
            "已绑定：$uri\napp=${packageName} pid=${android.os.Process.myPid()}"
        }
    }

    // ---------- 目录访问 ----------

    private fun rootDocumentUri(tree: Uri): Uri =
        DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))

    private fun childUri(tree: Uri, name: String): Uri? {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(
            tree,
            DocumentsContract.getTreeDocumentId(tree),
        )
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        )
        contentResolver.query(children, projection, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                if (c.getString(1) == name) {
                    return DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0))
                }
            }
        }
        return null
    }

    private fun ensureChildUri(tree: Uri, name: String): Uri? =
        childUri(tree, name) ?: DocumentsContract.createDocument(
            contentResolver,
            rootDocumentUri(tree),
            "application/octet-stream",
            name,
        )

    private fun dumpState() {
        val tree = treeUri() ?: return record("dump: 未绑定目录")
        val perms = contentResolver.persistedUriPermissions.map {
            "${it.uri} r=${it.isReadPermission} w=${it.isWritePermission}"
        }
        record("dump: persisted=${perms.size} $perms")
        record("dump: provider=${DocumentsContract.getTreeDocumentId(tree)}")
        record("dump: lockFile=${childUri(tree, "sdk-library.lock")}")
        record("dump: mountInfo=" + mountInfoOf(tree))
    }

    /** 从 /proc/mounts 找出该树 URI 的提供方落到的挂载点与文件系统类型。 */
    private fun mountInfoOf(tree: Uri): String {
        val snapshot = try {
            java.io.File("/proc/mounts").readText()
        } catch (e: Exception) {
            return "unreadable(${e.javaClass.simpleName})"
        }
        val lines = snapshot.lineSequence().filter { it.contains("fuse") || it.contains("/storage") }
        return lines.joinToString(" | ") { it.trim() }.take(400)
    }

    // ---------- 锁探针 ----------

    private fun probeExclusiveLock(holdSeconds: Int) {
        val tree = treeUri() ?: return record("lock: 未绑定目录")
        val lockUri = ensureChildUri(tree, "sdk-library.lock") ?: return record("lock: 无法创建锁文件")
        runInBackground("exclusive") {
            var pfd: ParcelFileDescriptor? = null
            try {
                pfd = contentResolver.openFileDescriptor(lockUri, "rw")
                if (pfd == null) return@runInBackground record("lock: openFileDescriptor 返回 null")
                val fdLink = try {
                    Os.readlink("/proc/self/fd/${pfd.fd}")
                } catch (e: Exception) {
                    "unreadable(${e.javaClass.simpleName})"
                }
                val channel = FileOutputStream(pfd.fileDescriptor).channel
                val lock = try {
                    channel.tryLock()
                } catch (e: Exception) {
                    record("lock: exclusive acquired=EXCEPTION ${e.javaClass.name}: ${e.message} fd=$fdLink")
                    return@runInBackground
                }
                if (lock == null) {
                    record("lock: exclusive acquired=false（被其他进程持有） fd=$fdLink")
                    return@runInBackground
                }
                record("lock: exclusive acquired=true shared=${lock.isShared} fd=$fdLink hold=${holdSeconds}s")
                if (holdSeconds > 0) {
                    Thread.sleep(holdSeconds * 1000L)
                    record("lock: exclusive hold完成，即将释放")
                }
                lock.release()
                record("lock: exclusive released")
            } finally {
                try {
                    pfd?.close()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun probeSharedLock(holdSeconds: Int) {
        val tree = treeUri() ?: return record("lock: 未绑定目录")
        val lockUri = ensureChildUri(tree, "sdk-library.lock") ?: return record("lock: 无法创建锁文件")
        runInBackground("shared") {
            var pfd: ParcelFileDescriptor? = null
            try {
                pfd = contentResolver.openFileDescriptor(lockUri, "rw")
                // 共享锁要求通道可读；独占锁要求可写。同一 FD 用不同流包裹即可。
                val channel = java.io.FileInputStream(pfd!!.fileDescriptor).channel
                val lock = try {
                    channel.tryLock(0L, Long.MAX_VALUE, true)
                } catch (e: Exception) {
                    record("lock: shared acquired=EXCEPTION ${e.javaClass.name}: ${e.message}")
                    return@runInBackground
                }
                if (lock == null) {
                    record("lock: shared acquired=false")
                    return@runInBackground
                }
                record("lock: shared acquired=true isShared=${lock.isShared} hold=${holdSeconds}s")
                if (holdSeconds > 0) {
                    Thread.sleep(holdSeconds * 1000L)
                    record("lock: shared hold完成，即将释放")
                }
                lock.release()
                record("lock: shared released")
            } finally {
                try {
                    pfd?.close()
                } catch (_: Exception) {
                }
            }
        }
    }

    // ---------- 基本写入 ----------

    private fun writeReadDelete() {
        val tree = treeUri() ?: return record("io: 未绑定目录")
        runInBackground("io") {
            val name = "probe-${System.currentTimeMillis()}.bin"
            val uri = ensureChildUri(tree, name) ?: return@runInBackground record("io: 创建失败")
            try {
                contentResolver.openOutputStream(uri, "w")?.use { it.write(ByteArray(4096) { b -> (b % 251).toByte() }) }
                val back = contentResolver.openInputStream(uri)?.use { it.readBytes() }?.size
                record("io: write=4096 read=$back uri=$uri")
                val deleted = DocumentsContract.deleteDocument(contentResolver, uri)
                record("io: delete=$deleted")
            } catch (e: Exception) {
                record("io: FAIL ${e.javaClass.name}: ${e.message}")
            }
        }
    }

    // ---------- 工具 ----------

    private fun runInBackground(tag: String, block: () -> Unit) {
        Thread {
            try {
                block()
            } catch (e: Exception) {
                record("$tag: 未捕获 ${e.javaClass.name}: ${e.message}")
            }
        }.start()
    }

    private fun record(line: String) {
        Log.i(TAG, line)
        runOnUiThread {
            output.text = "${output.text}\n$line"
        }
    }

    private companion object {
        const val TAG = "PROBE"
        const val REQUEST_TREE = 1001
        const val KEY_TREE = "tree"
        const val KEY_FLAGS = "flags"
    }
}
