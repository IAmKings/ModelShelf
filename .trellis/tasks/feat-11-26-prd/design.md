# 设计：PRD 剩余项（W1 先行）

## 状态模型（W1-01）

PRD §4.3 的十一态是**任务态**，不是磁盘态。现有 `PackageState`（Ready/Partial/Missing/
Deleting/Broken）描述「目录里有什么」，保留不动；新增 `core/.../TaskState.kt` 描述「这次操作走到哪」：

```
sealed interface TaskState {
  Queued(ref)
  Downloading(ref, bytesWritten, totalBytes)
  Paused(ref, bytesWritten, totalBytes)
  Verifying(ref, bytesChecked, totalBytes)
  Ready(ref, bytes)
  Incompatible(ref, reason)
  AccessLost(ref)
  Missing(ref)
  Deleting(ref)
  Broken(ref, error)
  Failed(ref, error)
}
```
- 每个子类带 `code: String`（`QUEUED`…`FAILED`），与 PRD 文案一一对应；`toJson()` 供诊断/队列/遥测共用。
- `PackageState.toTaskState()` 做磁盘态到任务态的单向映射（Partial→Paused，Broken→Broken）。
- 不把 `TaskState` 持久化到问句之外的地方：队列只用 `Queued/Downloading/Paused`。

## 引擎兼容（W1-02）

`PackageManifest.engine` 已有 name/version/requiredAbis。新增 `EngineCompatibility.check(engine, host)`：
- `requiredAbis` 与 `Build.SUPPORTED_ABIS` 无交集 → `ENGINE_INCOMPATIBLE`；
- 调用方可传期望的 `EngineInfo`（name/version），不匹配 → 同码；
- 在 `openModel` 前调用，失败不打开 FD，避免「读到了才发现引擎吃不下」。
JVM 侧用可注入的 `hostAbis`，便于单测。

## 重新授权身份校验（W1-03）

`LibraryIdentity` 已有 `libraryId`。新增 `lastLibraryId` 记录到 App 私有 prefs（不进共享目录，
避免多 App 互踩）；重新 `open(SharedTree)` 时若共享库的 `libraryId` 与记录不同 →
`LibraryOpen.Rejected(status=UNAVAILABLE, error=IO_ERROR)` 并附 finding
`DIRECTORY_IDENTITY_MISMATCH`，要求用户确认「这是我要的目录」后再写入新记录。
首次打开不校验（没有基线）。

## 无关文件引导（W1-04）

`probe()` 之前先 list 根目录：若存在非 SDK 条目且没有 `sdk-library.json`，
返回 `LibraryOpen.RequiresConfirmation(location, foreignEntries)`；调用方确认后
用 `open(selection, confirmForeign = true)` 继续初始化。A18 扩展用例覆盖：确认后
`user-data/notes.txt` 保持不变。

## 已核验缓存元数据（W1-05）

`ready.json` 增两个字段：`verifiedAtMillis`、`filesFingerprint`（每个文件 size+lastModified 的
RFC 8785 摘要）。`ensure` 命中条件从「ready 存在」升级为「ready 存在且指纹与当前文件一致」；
指纹不一致时不做静默复用，退回 Partial 并提示 `verify()`。`verify()` 成功后回写这两个字段。

## 峰值空间（W1-06）

`SpacePlan.peakBytes(manifest, alreadyStaged)` = `alreadyStaged + totalBytes + maxFileBytes`
（提交阶段复制一份最大文件的最坏情况）。`ensure` 开始前比较 `availableBytes`，
不足直接 `INSUFFICIENT_SPACE`，诊断报告展示 `peakBytes/availableBytes`。

## 契约冻结（W1-08）

- 新增 `docs/contract_freeze_v0_1.md`：公开类型、方法、线程与生命周期、错误码语义、schema 策略。
- 新增 `scripts/verify_public_api.py`：解压 AAR 的 `classes.jar`，用 `javap` 导出 public 签名，
  与清单比对；差异非空即失败。清单随版本更新，不允许「悄悄改签名」。

## 契约变化

- `ModelLibrary` 新增（全部有默认实现，二进制兼容）：
  `openModel(ref, requirements: EngineInfo? = null)`、`cleanup()`、`materialize(ref, budget)`、
  `telemetry()`。
- `ModelLibrarySdk.open(context, selection, confirmForeign: Boolean = false)`。
- `LibraryOpen` 新增 `RequiresConfirmation`。
- `ready.json` 与 `sdk-library.json` 增字段；旧版本读到新字段会忽略，新版本读到旧文件按缺省处理，
  `schemaVersion` 不变（只增不改）。

## 验证

- 单测：`TaskStateTest`、`EngineCompatibilityTest`、`SpacePlanTest`、`FilesFingerprintTest`。
- 真机：W1-03/W1-04 各一案；A02/A18 回归；`check` 绿；`verify_public_api.py` 通过。
