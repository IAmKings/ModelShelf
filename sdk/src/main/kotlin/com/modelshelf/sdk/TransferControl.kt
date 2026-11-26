package com.modelshelf.sdk

import java.util.concurrent.atomic.AtomicBoolean

/**
 * 传输的暂停开关。
 *
 * 语义刻意做得很窄：只表达「用户在界面上按了暂停/继续」，不承载进度，也不做排队。
 * `ensure` 拿到它之后会在**缓冲区边界**检查一次：暂停时写完检查点、释放包锁、返回
 * [com.modelshelf.core.EnsureResult.Paused]；再次调用 `ensure` 会从检查点续传。
 *
 * 线程安全：任意线程都可以 `pause()`/`resume()`，与传输线程无锁交互。
 */
class TransferControl {

    private val pausedFlag = AtomicBoolean(false)

    val isPaused: Boolean get() = pausedFlag.get()

    fun pause() {
        pausedFlag.set(true)
    }

    fun resume() {
        pausedFlag.set(false)
    }
}
