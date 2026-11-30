# 设计：Auto 不静默降级

## 改动点

`sdk/src/main/kotlin/com/modelshelf/sdk/internal/LibraryOpener.kt` 的 `createStore()`：

```kotlin
StorageSelection.Auto -> {
    val granted = contentResolver.persistedUriPermissions.firstOrNull { it.isWritePermission }
    if (granted != null) SafPathStore(context, granted.uri)
    else throw Rejection(
        StorageStatus.AUTH_REQUIRED,
        LibraryError.of(
            ErrorCode.DIRECTORY_AUTH_REQUIRED,
            "Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，" +
                "或显式使用 StorageSelection.AppPrivate",
        ),
    )
}
```

`Rejection` 已被 `open()` 统一转成 `LibraryOpen.Rejected(status, error)`，不需要新分支。

## 为什么不加 `fellBackToPrivate` 字段

字段只让调用方「能看见」降级，仍会拿到一个私有库继续跑；用户真正会踩的坑是
「以为在共享、其实没共享」。直接报错把选择权交回调用方，且不改签名，比新增标志位更彻底。

## 兼容性

- 行为破坏：此前「Auto 无授权 → 私有库」的调用方会拿到 `Rejected`。这类调用方本来就在用
  私有目录，改成显式 `AppPrivate` 即可；已写进 `api_contract` 的「行为变更」小节。
- 错误码集合、方法签名、`packageDigest` 均不变；基线校验通过。

## 验证

- 新增 A48；回归 A03/A04/A15；`./gradlew check`；`verify_public_api.py`。
- 夹具的 `Rejected` 日志补上 `message=`，让验收能断言提示内容可操作。
