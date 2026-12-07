# ModelShelf 0.1.1

2026-12-08 · 上一版：[0.1.0](release_notes_v0.1.0.md)

功能新增，公开 API 只增不改（二进制兼容）。

## 新增

### 私有库迁移

已发布版本把模型下到 App 私有目录时，用户卸载就丢；0.1.0 里只能靠用户重下。

- `ModelLibrary.migratePrivate(context, policy, onProgress)`：把本 App 私有库里的包搬进当前共享库，
  返回 `MigrationSummary(imported, skipped, failed, bytes)`。
- `ModelLibrary.migrations()`：读共享库 `migrations/` 下的记录（谁迁的、哪个模型、成功/失败、字节数）。
- `ModelLibrarySdk.open(...)`：拿到 `SHARED_TREE` 库后在后台自动尝试一次迁移；失败只记
  `MODELSDK` 日志，不影响「库可用」。

```kotlin
val lib = (ModelLibrarySdk.open(ctx) as LibraryOpen.Ready).library
val s = lib.migratePrivate(ctx)     // imported=1 skipped=0 failed=0 bytes=66048
lib.migrations().forEach { println("${it.packageName} ${it.modelId} ${it.state}") }
```

**限制**：跨 App 不能代迁——沙箱不允许别的 App 读你的 `filesDir`；中心 App 只能展示共享库里的记录。
自动迁移只在「打开共享库」时触发一次，不重试、不阻塞主流程。

### 首屏推荐共享目录

未授权或正使用私有库时，存储位置页直接给出「推荐：共享目录 `Documents/ModelLibrary`」与
「使用推荐目录」按钮，并写明私有库「其它应用看不到这里的模型」。

## 从未发布过的改动（0.1.0 之后累积）

- ReleaseKite 0.2.0：更新下载失败时自动回退镜像；正式版仍走 SHA-256 + 签名校验。
- 管理 App 与 SDK 的版本号规则统一为 `versionCode = base*10 + 通道位`（正式版 0.1.1 → 1012）。

## 产物

| 文件 | 字节 | SHA-256 |
| --- | --- | --- |
| `modelshelf-core-0.1.1.jar` | 见 Release | `6f097add864f059b3f9f635697a92a9d6257148fa1e33e476fe5e3c5e0d4e840` |
| `modelshelf-manager-0.1.1.apk` | 见 Release | `eac06090748547bd9cae2ce1bfa00642e34ec23a3eaf43f4c7d4cec41270647a` |
| `modelshelf-sdk-0.1.1.aar` | 见 Release | `956d5404695edd1d71ac58d78daf34f445f213c9e1c7454cdd3c31cb8b3e07e6` |
| `SHA256SUMS` | — | 以 Release 附件为准 |

签名证书 `cd1485c5…fe1fd4`（与 0.1.0、0.1.0-beta.14 及以后一致，可覆盖安装）。

## 验证

- `./gradlew check` 绿；单测全绿；公开 API 基线 1776 行一致。
- A63（首屏推荐）、A64（私有库迁移）在真机通过，证据 `docs/acceptance/evidence/A63`、`A64`。
- 覆盖安装：从 0.1.0 直接 `adb install -r` 通过（同签名、versionCode 1012 > 1002）。

## 已知限制

- 自动迁移不重试、不计入失败汇总；需要可见进度就调 `migratePrivate(..., onProgress)`。
- 0.1.0 之前（beta.13 及更早）的包是 CI 一次性签名，升级必须先 `adb uninstall`。
- 其余限制与 0.1.0 相同，见 `docs/release_notes_v0.1.0.md` 与 `docs/acceptance/README.md`。
