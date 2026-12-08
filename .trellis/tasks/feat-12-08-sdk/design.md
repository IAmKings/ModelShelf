# 设计：迁移评估与带进度迁移

## 契约

```kotlin
// core
data class UpgradeOffer(
    val location: StorageLocation,
    val models: Int,
    val bytes: Long,
    val alreadySharedBytes: Long,
    val reason: String,
) { val benefitBytes get() = (bytes - alreadySharedBytes).coerceAtLeast(0) }

// sdk/ModelLibrary（都带默认实现）
suspend fun upgradeOffer(): UpgradeOffer? = null
suspend fun migrateToShared(
    policy: MigrationPolicy = MigrationPolicy(),
    onProgress: ((MigrationRecord) -> Unit)? = null,
): MigrationSummary = MigrationSummary.None
```

## 实现要点

- `upgradeOffer()`：`store.kind != APP_PRIVATE` → null；取 `persistedUriPermissions` 中 `isWritePermission` 且 scheme=content 的最新一条；用 `SafPathStore` 打开目标目录，累加 `packages/*/ready.json` 的 `totalBytes` 作为 `alreadySharedBytes`；私有侧 `list()` 里 `Ready` 的个数与字节即 `models/bytes`；`finally` 关目标 store。
- `migrateToShared()`：私有会话时打开目标 store，构造临时 `SafeModelLibrary(target, JSONObject(), location, AVAILABLE, context)` 并委托其 `migratePrivate()`——复用导入、标记、删源逻辑，避免第二套实现；非私有会话直接委托 `migratePrivate()`。
- 进度：`migratePrivate` 原本已有 `onProgress: ((MigrationRecord) -> Unit)?`，按包回调，`MigrationRecord.fraction` 提供百分比；管理 App 写进 `progressText` 并打 `upgrade progress …` 日志。
- 日志：`ModelLibrarySdk.autoMigrate` 对非共享库分支调用 `upgradeOffer()`，只打 `MODELSDK upgrade offer models=… bytes=… sharedBytes=… benefit=… opaque=…`。
- 保留 `pendingSharedUpgrade()`（管理 App 已切到 `upgradeOffer`；旧方法标注不再推荐）。

## 取舍

- `upgradeOffer` 定为 `suspend`：要看目标目录的 ready 总字节，必然有 IO；放主线程会卡。
- 用「临时 SafeModelLibrary」而不是抽公共函数：迁移的标记、锁、删源都在 `SafeModelLibrary` 内，抽接口改动面更大，收益不明显。
- 不新增设备用例：迁移行为已被 A64/A65/A66 覆盖，本次只加函数与文档，`benefitBytes` 由 2 条 JVM 用例覆盖。
