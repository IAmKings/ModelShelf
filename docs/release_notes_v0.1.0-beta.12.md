> 已被 `v0.1.0-beta.13` 取代。

# ModelShelf v0.1.0-beta.12 发布说明

> 这一版只有一件事：`StorageSelection.Auto` 不再静默落到私有目录。

## 行为变更

`Auto` 现在只恢复本 App **已持久化**的共享目录授权；没有授权时返回：

```kotlin
LibraryOpen.Rejected(
    status = AUTH_REQUIRED,
    error  = DIRECTORY_AUTH_REQUIRED,
    message = "Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate"
)
```

- 私有目录只能显式 `StorageSelection.AppPrivate`
- `SharedTree` 语义、错误码集合、方法签名、`packageDigest` 均未变

**接入方迁移**：如果此前用默认 `open(context)` 且一直落在私有目录，升级后会拿到 `AUTH_REQUIRED`。二选一：

```kotlin
// 共享（推荐）
val uri = pickerResult // ACTION_OPEN_DOCUMENT_TREE
contentResolver.takePersistableUriPermission(uri, READ or WRITE)
ModelLibrarySdk.open(context, StorageSelection.SharedTree(uri.toString()))

// 或明确私有
ModelLibrarySdk.open(context, StorageSelection.AppPrivate)
```

卸载重装后持久授权由系统清空，重新选同一目录即可零网络复用（数据仍在共享目录）。

## 验证

| 项 | 结论 |
| --- | --- |
| A48（新增） | `Auto` → `AUTH_REQUIRED` 且提示可操作；`AppPrivate` → `AVAILABLE/APP_PRIVATE`；恢复授权后 `SHARED_TREE` |
| A03 / A04 / A15 回归 | 通过（A04 首轮因 `adb reverse` 丢失导致 `index_unavailable`，恢复后通过） |
| `./gradlew check` | 绿 |
| 公开 API 基线 | 一致（1497 行） |

## 产物（GitHub Release 实际文件；CI 重签，core/manager 与本地构建不同）

| 文件 | SHA-256 |
| --- | --- |
| `modelshelf-core-0.1.0-beta.12.jar` | `d303c1de214e94d692e87a6c522409c1ed068e5ae157d707837b99d965e4aeaa` |
| `modelshelf-manager-0.1.0-beta.12.apk` | `8fd96a476cfebbf60d1b6b46e79bc30945476bc0ec3fba574e930ac122d1098f` |
| `modelshelf-sdk-0.1.0-beta.12.aar` | `549120c025ba94645a7e5694004618a784e8d72b2753f3c8b41f00c1787cff29` |

## 已知限制

- 仓库不托管模型权重；示例用合成数据。
- CI 用一次性测试签名，与本地正式签名不同，跨签名覆盖安装会被系统拒绝（预期）。
