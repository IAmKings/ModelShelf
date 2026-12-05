# 设计：结构化身份确认

## 类型

```kotlin
sealed interface LibraryOpen {
    data class RequiresIdentityConfirmation(
        val location: StorageLocation,
        val storedLibraryId: String,
        val currentLibraryId: String,
    ) : LibraryOpen
}
```

`LibraryOpener.initialize` 由「返回库或抛异常」改为 `InitResult { Opened, Conflict }`；
`open()` 在 `Conflict` 时关闭 store 并返回结构化结果，不再借用 `DIRECTORY_UNAVAILABLE`。

## 便捷入口

`openWithConfirmation` 是一个循环：`open()` → 若是 `Requires*` 调 `onConfirm` → true 则置对应
标志重开，false 则原样返回；最多 2 次。`selection` 留在本地，杜绝「从 location 反推 selection」。

## 管理 App

`pendingIdentity` 保存冲突结果，存储页出现「确认库身份并继续」，点击后带 `confirmIdentity=true` 重开。

## 取舍

- 不改 `open()` 的签名：四个重载全保留，接入方升级 SDK 不需要改代码。
- `onConfirm` 是 suspend 但可能跑在任意线程：KDoc 明确要求 UI 自行切主线程，SDK 不引入 Android 主线程依赖。
