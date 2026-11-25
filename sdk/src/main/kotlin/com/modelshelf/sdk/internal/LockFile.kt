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
     */
    fun tryExclusive(): LockHandle? = open(mode = "rw", shared = false)

    /** 取共享锁。用于「加载期间阻止删除」，允许并发读者。 */
    fun tryShared(): LockHandle? = open(mode = "rw", shared = true)

    fun exclusiveOrBusy(): LockHandle =
        tryExclusive() ?: throw LibraryException(
            LibraryError.of(ErrorCode.BUSY, "锁被其他进程持有：$path"),
        )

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
        return LockHandle(channel, lock, dup, pfd, path)
    }

    private fun closeQuietly(channel: FileChannel, dup: ParcelFileDescriptor, pfd: ParcelFileDescriptor) {
        runCatching { channel.close() }
        runCatching { dup.close() }
        runCatching { pfd.close() }
    }
}

/** 已持有的锁。`close()` 释放锁并关闭描述符；重复 close 安全。 */
internal class LockHandle(
    private val channel: FileChannel,
    private var lock: FileLock?,
    private val dup: ParcelFileDescriptor,
    private val pfd: ParcelFileDescriptor,
    val path: String,
) : AutoCloseable {

    val isShared: Boolean get() = lock?.isShared == true

    val isHeld: Boolean get() = lock?.isValid == true

    override fun close() {
        val current = lock ?: return
        lock = null
        runCatching { current.release() }
        runCatching { channel.close() }
        runCatching { dup.close() }
        runCatching { pfd.close() }
    }
}
