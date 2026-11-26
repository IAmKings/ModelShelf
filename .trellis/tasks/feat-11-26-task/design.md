# 设计：传输指数退避与暂停恢复

## 结论

在传输层加两个**可组合但互不依赖**的能力：

1. **退避**只影响「失败之后等多久再试」，由 `RetryPolicy` 描述，纯数据，放在 `:core`；
2. **暂停**只影响「当前这一轮还继续不继续」，由 `TransferControl` 描述，进程内状态，放在 `:sdk`。

两者交点只有一处：退避等待必须可被打断，否则用户点了暂停还要等 16 秒才停。

## RetryPolicy（:core）

```kotlin
data class RetryPolicy(
    val initialDelayMillis: Long = 1_000,
    val multiplier: Double = 2.0,
    val maxDelayMillis: Long = 30_000,
    val maxAttempts: Int = 5,
)
```

- `delayAfterFailure(failure)`：`failure <= 0` 返回 0；否则 `min(initial * multiplier^(failure-1), max)`，
  计算用 `Double` 后向下取整，避免溢出；仅作为「下一次之前等多久」的纯函数，便于单测。
- `allowsAttempt(attempt)`：`attempt <= maxAttempts`。第 n 次失败后先等，再决定要不要第 n+1 次。
- 参数校验在 `init`：初始延迟为正、倍率 ≥ 1、封顶 ≥ 初始、`maxAttempts ≥ 1`。

`TransferPolicy` 增加 `retry: RetryPolicy = RetryPolicy()`，老调用方不传即得默认曲线。

## TransferControl（:sdk）

```kotlin
class TransferControl {
    fun pause()
    fun resume()
    val isPaused: Boolean
}
```

只持有一个 `AtomicBoolean`。**不做** 阻塞队列、不做回调——传输线程每读一个 128 KiB 缓冲区检查一次，
暂停最多延迟一个缓冲区的写盘时间（实测 ~1 秒内）。

暂停状态不落盘：进程死亡后恢复传输靠检查点（A08 已验证），不需要也不应该把「用户想暂停」写进共享目录。

## 引擎改动（TransferEngine）

### 循环结构

```
ensure:
  若 control.isPaused → 直接返回 Paused(检查点进度)
  循环：
    queryReady 命中 → Ready(networkBytes=0)
    拿独占锁（拿不到 → BUSY）
    download():
      requireNetwork
      取清单并核对 digest
      读检查点、查空间、准备 staging
      逐文件：
        position = 已有字节（断点）
        while 还有剩余:
          if control.isPaused → 写检查点 → 返回 Paused
          读 128 KiB → 写盘
          每 1 MiB 落检查点
        校验该文件 SHA-256（不符 → HASH_MISMATCH，删 staging）
      commit()：manifest → ready（最后）
      return Ready
    异常：
      不可重试 → Failed
      可重试但超次数 → Failed
      否则 backoff（可被暂停打断）→ continue
```

### 两个容易写错的点

1. **断流后不能盲目追加**：服务端可能已经发了半截而我们没落盘，`store.stat` 得到的 `onDisk` 可能大于检查点
   `position`。此时必须 `createFile` 重写该文件，否则「旧半截 + 新补发」会拼出重复字节。
2. **暂停要落检查点**：只在内存里记住进度不够——下一次 `ensure` 是新进程/新对象，只能靠 `download.json`。

### 错误分类

| 情形 | 处理 |
| --- | --- |
| `NETWORK_DISALLOWED`、`INSUFFICIENT_SPACE`、`HASH_MISMATCH`、`MODEL_MISSING` | 不可重试，直接 `Failed` |
| `TRANSFER_FAILED`、`IO_ERROR`、`BUSY` | 可重试，走退避；`BUSY` 仍先用锁等待吸收 |
| 416（`RANGE_UNSATISFIABLE`） | 检查点归零后重试，不计入「内容错误」 |
| 206 起点不符 | 不静默接受，包装成 `TRANSFER_FAILED` 交给退避 |

## 对外契约变化

```kotlin
suspend fun ensure(
    ref: ModelRef,
    source: ModelSource,
    policy: TransferPolicy = TransferPolicy(),
    control: TransferControl? = null,
): EnsureResult
```

- 新增 `EnsureResult.Paused(ref, bytesWritten, totalBytes)`。
- `control = null` 时行为与旧版一致（不可暂停），只是失败重试间隔按默认曲线拉长。
- 兼容性：`ModelLibrary` 是接口，默认参数让旧的二参/三参调用继续编译；中心 App 与夹具同步升级。

## UI

- 夹具：「下载440MB可暂停」「暂停」「继续」。**「继续」必须重新调 `ensure`**——控制位只负责让下一轮不立刻再暂停，
  它不会把已经返回的 `ensure` 唤醒（A23 第一版就栽在这）。
- 管理 App：传输页加「暂停」「继续」，`resumeDownload(key)` 就是 `resume()` + `startDownload(key)`。

## 验证

| 用例 | 判据 |
| --- | --- |
| `RetryPolicyTest`（9 个） | 曲线、倍率 1、非正失败、次数上限、参数校验、默认策略、进度夹取 |
| A23 | 暂停时 `0<written<total`；暂停 4 秒服务端零字节；恢复 `resumedFrom>0`；`ready.json`；暂存清空 |
| A07/A08/A09/A12/A14 | 并发单传输、跨进程续传、四种服务端故障、删除互斥、内核释放锁均不回归 |

## 取舍

- **不做抖动（jitter）**：单机验收要可复现的等待曲线；多 App 同时重试的惊群风险在「同包只有一把锁」下已被抑制。
- **不把暂停做成 `ensure` 的第二把锁**：暂停是协作式的，允许在任意缓冲区边界停下，比强杀连接更可控。
- **不持久化暂停**：暂停是「这一刻的意愿」，不是模型库的状态；持久化会让另一个 App 困惑于「为什么它不下载」。
