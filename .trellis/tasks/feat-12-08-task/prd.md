# PRD：私有库检测共享授权并提示迁移

## 背景

0.1.1 的自动迁移只在 `open` 拿到 `SHARED_TREE` 库时触发。实际接入里有一种常见错配：
用户已经授予了共享目录的持久写权限，但 App 仍然以 `AppPrivate` 打开（旧版本沿用的参数、
或接入方图省事默认传私有）。结果模型留在私有目录，其它 App 看不到，用户再装一次又重下。

这不是「能不能迁移」的技术问题——迁移能力已经有了；是**库自己该不该提醒**的问题。

## 目标

`AppPrivate` 库在打开后，如果本 App 已持有共享目录写授权，调用方可以拿到一个「可升级位置」，
用它一次性切到共享库并迁移，不需要用户再走一遍系统选择器。

## 非目标

- 不自动切换。私有库仍然是私有库，只有调用方明确选择才升级（避免行为突变与循环迁移）。
- 不改 `LibraryOpen` 的 sealed 结果（新增分支会让下游穷举 `when` 源码级失败）。
- 不做「全盘权限按默认路径打开」；那是下一个任务（默认位置常量）。
- 不改共享库已有的迁移记录格式。

## 契约

```kotlin
// sdk/ModelLibrary.kt
fun pendingSharedUpgrade(): StorageLocation? = null
```

- 返回非空表示：当前库 `kind == APP_PRIVATE`，且 `contentResolver.persistedUriPermissions`
  里存在一个**带写权限**的 tree URI。
- 返回的 `StorageLocation` 只带对外标识（`SHARED_TREE`、显示名、`opaqueRootId`），不带原始路径。
- 多个授权时取 `lastUsedAt` 最新的一条（`UriPermission` 自带 `persistedTime`），不猜。
- 没有授权、或当前已是共享库：返回 `null`。

调用方典型用法：

```kotlin
val lib = open(ctx, AppPrivate).libraryOrNull() ?: return
lib.pendingSharedUpgrade()?.let { target ->
    // 展示一次提示：「检测到共享目录授权，迁移后其它应用可复用」
    // 用户同意后：
    val shared = open(ctx, SharedTree(uriOf(target))) as LibraryOpen.Ready
    shared.library.migratePrivate(ctx)
}
```

`uriOf(target)` 的取得方式：`StorageLocation` 本身不含 URI；管理 App 自己持有授权时可直接从
`persistedUriPermissions` 取。SDK 侧为了不给别处增加隐式状态，不反向暴露 URI。

## 管理 App

- 打开成功后调用一次 `pendingSharedUpgrade()`；非空时在「存储位置」页顶部显示一次性提示：
  「检测到共享目录授权，可迁移 N 个模型让其它应用复用」+「迁移并切换」+「保持私有」。
- 选「保持私有」后本次会话不再提示（不写持久偏好，避免以后授权变了还沉默）。
- 选「迁移并切换」：用当前授权 `open(SharedTree)` → `migratePrivate` → 成功切到共享库并刷新列表。

## 验收

| 编号 | 判据 |
| --- | --- |
| A65 | 私有库下载一个小包 → 给管理 App 共享授权 → 以私有库重开：日志出现 `upgrade available=…`；点「迁移并切换」后共享库 `ready.json` 存在、`migrations count>=1`、管理端列表出现该模型 |
| A66 | 未授予共享目录时 `pendingSharedUpgrade()` 为 null（日志 `upgrade available=none`） |

## 风险

- **循环迁移**：用户选「保持私有」后不能每次打开都弹；用会话内标记。
- **多授权**：设备上可能同时有多个 tree 授权（含测试夹具），取最新一条，并在日志打印 `opaqueRootId` 方便排查。
- **迁移失败**：保持私有库不变，提示改为「迁移失败：CODE」，不切换。
