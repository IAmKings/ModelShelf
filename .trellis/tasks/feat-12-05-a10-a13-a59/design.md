# 设计：故障注入

## 注入点

```kotlin
// sdk/.../internal/Faults.kt（internal 包，不进 API 基线）
object Faults {
    @Volatile var spaceShortfallBytes: Long = 0
    @Volatile var failNextDeletion: Boolean = false
    fun availableBytes(raw: Long): Long = (raw - spaceShortfallBytes).coerceAtLeast(0)
    fun consumeDeletionFailure(): Boolean
}
```

接入两处：

1. `TransferEngine` 的空间检查：`available = Faults.availableBytes(store.availableBytes())`。
2. `SafeModelLibrary.pathFor` 的空间判断：`available = Faults.availableBytes(context.filesDir.usableSpace)`。
3. `SafeModelLibrary.finishDeletion` 第一行消费一次删除故障，抛 `IO_ERROR`，让 `delete()` 走
   「已写 `delete.pending` → `CLEANUP_PENDING`」的既有分支；`cleanup()` 重试时不再失败。

## 为什么不做「可配置的故障率」

验收要确定性：一次注入、一次消费。随机故障只会让偶发失败更难定位。

## 测试侧

夹具加四个按钮：注入空间不足（`Long.MAX_VALUE / 2`）、消除空间故障、注入删除故障、重试清理。
`run_case.py` 的 A10/A13/A59 先断言注入日志，再断言业务日志。

## 取舍

- 不用 `BuildConfig.DEBUG` 包裹：`:sdk` 的 release AAR 里 `Faults` 仍然存在，但只有 `:testing`
  能引用。若未来要彻底移除，可改为 `debugImplementation` 的独立测试模块。
