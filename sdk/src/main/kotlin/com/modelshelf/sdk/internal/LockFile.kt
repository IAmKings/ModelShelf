package com.modelshelf.sdk.internal

import android.os.ParcelFileDescriptor
import com.modelshelf.core.ErrorCode
import com.modelshelf.core.LibraryError
import com.modelshelf.core.LibraryException
import com.modelshelf.sdk.internal.store.PathStore
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException

/**
 * 基于 SAF 文件描述符的进程间锁。
 *
 * T1 真机结论（`docs/acceptance/evidence/T1/`）：
 * - FUSE 上共享/独占锁语义完整，跨进程生效，进程被杀由内核释放；
 * - **共享锁必须用可读通道**（`FileInputStream`），用可写通道会抛 `NonReadableChannelException`；
 * - 独占锁要求可写通道；
 * - 同一进程内同时持有同一文件的共享与独占锁会抛 `OverlappingFileLockException`。
 *
 * 因此这里对「打开一次、按需包成读/写通道」做统一封装，调用方拿到的永远是已经校验过模式的手柄。
 */
internal class LockFile(
    private val store: PathStore,
    private val path: String,
) {

    /**
     * 尝试取独占锁。返回 null 表示锁被其他进程持有（调用方据此返回 BUSY，
     * 不做阻塞排队——排队在多 App 并发下不可解释，A07/A12 需要明确可解释的失败）。
     *
     * 同进程已持有任何锁时同样返回 null：`delete` 必须能拿到 `DeleteResult.Busy`，
     * 而不是让 `OverlappingFileLockException` 冒泡成异常。
     */
    fun tryExclusive(): LockHandle? = open(mode = "rw", shared = false)

    /** 取共享锁。用于「加载期间阻止删除」，允许并发读者。 */
    fun tryShared(): LockHandle? = open(mode = "rw", shared = true)

    fun exclusiveOrBusy(): LockHandle =
        tryExclusive() ?: throw LibraryException(
            LibraryError.of(ErrorCode.BUSY, "锁被其他进程持有：$path"),
        )

    /** 共享锁的进程内登记键：同一个库根 + 同一个锁文件才算同一把锁。 */
    fun sharedKey(): String = "${store.opaqueRootId}|$path"

    private fun open(mode: String, shared: Boolean): LockHandle? {
        val pfd = store.openFileDescriptor(path, mode)
        val dup = try {
            pfd.dup()
        } catch (error: IOException) {
            pfd.close()
            throw LibraryException(LibraryError.of(ErrorCode.IO_ERROR, "复制描述符失败：$path", error))
        }
        // 共享锁需要可读通道，独占锁需要可写通道：两条路径分别包流，见类注释。
        val channel: FileChannel = if (shared) {
            FileInputStream(dup.fileDescriptor).channel
        } else {
            FileOutputStream(dup.fileDescriptor).channel
        }
        val lock: FileLock? = try {
            channel.tryLock(0L, Long.MAX_VALUE, shared)
        } catch (busy: OverlappingFileLockException) {
            // 同进程内已持有：与「别的进程持有」同等对待——返回 null，
            // 由调用方按自身语义收敛（delete → DeleteResult.Busy，ensure → 重试后 BUSY），
            // 不能抛出异常，否则 API 的「返回结果」契约被破坏（A12 实测）。
            closeQuietly(channel, dup, pfd)
            return null
        } catch (nonSeekable: IOException) {
            // 不支持随机访问/锁的提供方：明确报 NON_SEEKABLE，绝不静默放弃互斥
            closeQuietly(channel, dup, pfd)
            val message = nonSeekable.message.orEmpty()
            val code = if (message.contains("seek", ignoreCase = true) || message.contains("lock", ignoreCase = true)) {
                ErrorCode.NON_SEEKABLE
            } else {
                ErrorCode.IO_ERROR
            }
            throw LibraryException(LibraryError.of(code, "无法加锁：$path（$message）", nonSeekable))
        }
        if (lock == null) {
            closeQuietly(channel, dup, pfd)
            return null
        }
        return FileLockHandle(channel, lock, dup, pfd, path)
    }

    private fun closeQuietly(channel: FileChannel, dup: ParcelFileDescriptor, pfd: ParcelFileDescriptor) {
        runCatching { channel.close() }
        runCatching { dup.close() }
        runCatching { pfd.close() }
    }
}

/** 已持有的锁。`close()` 释放锁并关闭描述符；重复 close 安全。 */
internal interface LockHandle : AutoCloseable {
    val path: String
    val isShared: Boolean
    val isHeld: Boolean
    override fun close()
}

/** 底层 `FileLock` 的真实持有者，一次 `tryLock` 对应一个实例。 */
internal class FileLockHandle(
    private val channel: FileChannel,
    private var lock: FileLock?,
    private val dup: ParcelFileDescriptor,
    private val pfd: ParcelFileDescriptor,
    override val path: String,
) : LockHandle {

    override val isShared: Boolean get() = lock?.isShared == true

    override val isHeld: Boolean get() = lock?.isValid == true

    override fun close() {
        val current = lock ?: return
        lock = null
        runCatching { current.release() }
        runCatching { channel.close() }
        runCatching { dup.close() }
        runCatching { pfd.close() }
    }
}

/**
 * 进程内共享锁的引用计数。
 *
 * 为什么要它：`FileLock` 是**按进程 + 文件**判重的，同一进程对同一个包开第二个句柄时，
 * 第二次 `tryLock(shared=true)` 会抛 `OverlappingFileLockException`，被上层当成 BUSY——
 * 于是「同一个 App 同时用两个模型句柄」这种完全合法的事会失败（PRD §5.1.3 明确要求
 * 应用内引用计数与同进程重入）。
 *
 * 做法：同一把锁在进程内只保留**一个**底层 `FileLock`，后到的读者共享它并给引用计数 +1；
 * 最后一个持有者关闭时才真正释放。排他锁不进这里——它必须保持「单持有者」语义，
 * 否则同进程两个下载就会同时写同一个包。
 */
internal object SharedLockRegistry {

    private val guard = Any()
    private val entries = HashMap<String, Entry>()

    private class Entry(val handle: LockHandle, var refs: Int)

    /**
     * 取共享锁。[open] 只在进程内还没有这把锁时执行。
     * 返回 null 表示取不到（被其他进程独占，或提供方不支持锁）。
     */
    fun acquire(key: String, open: () -> LockHandle?): LockHandle? = synchronized(guard) {
        val existing = entries[key]
        if (existing != null && existing.handle.isHeld) {
            existing.refs += 1
            return SharedLease(key)
        }
        if (existing != null) {
            // 底层锁已意外失效：清掉登记，重新争取一次
            entries.remove(key)
            runCatching { existing.handle.close() }
        }
        val handle = open() ?: return null
        entries[key] = Entry(handle, 1)
        SharedLease(key)
    }

    private fun release(key: String) {
        synchronized(guard) {
            val entry = entries[key] ?: return
            entry.refs -= 1
            if (entry.refs > 0) return
            entries.remove(key)
            runCatching { entry.handle.close() }
        }
    }

    /** 仅供测试：清空登记并释放底层锁，避免用例之间互相影响。 */
    internal fun resetForTest() {
        synchronized(guard) {
            entries.values.forEach { runCatching { it.handle.close() } }
            entries.clear()
        }
    }

    internal fun refCountForTest(key: String): Int = synchronized(guard) {
        entries[key]?.refs ?: 0
    }

    internal fun backingCountForTest(): Int = synchronized(guard) { entries.size }

    /** 一次引用。关闭即减一，重复关闭安全。 */
    private class SharedLease(override val path: String) : LockHandle {
        private var closed = false

        override val isShared: Boolean = true

        override val isHeld: Boolean get() = !closed

        override fun close() {
            if (closed) return
            closed = true
            release(path)
        }
    }
}
