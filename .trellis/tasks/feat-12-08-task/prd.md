# PRD：公开默认共享目录位置与按路径打开

## 背景

接入方拿到 SDK 后常见两个问题：

1. 有 SAF 授权时，系统选择器可以一键落到推荐目录，但「推荐目录长什么样」只有管理 App 知道；
2. 只有 `MANAGE_EXTERNAL_STORAGE`、没有 SAF 授权时，SDK 没有「按路径打开」的入口，
   全盘权限在本项目里只用于「把 SAF docId 换成真实路径」，等于白拿。

`SdkContract.DEFAULT_BRAND_DIR` 只有目录名 `ModelLibrary`，缺卷与父路径，无法单独使用。

## 目标

提供一处公开、可测试的默认位置约定，并为全盘权限提供受守卫的按路径打开入口。

## 非目标

- 不猜用户想用哪张 SD 卡/工作资料：默认只覆盖 `primary`，其它卷必须显式传。
- 不自动申请权限，不建影子目录。
- 不改共享库内部布局与内容标识。

## 契约

```kotlin
// core/DefaultLocation.kt
object DefaultLocation {
    const val BRAND_DIR: String = "ModelLibrary"          // 与 SdkContract 同值
    const val RELATIVE_DIR: String = "Documents/ModelLibrary"
    fun treeUri(volume: String = "primary"): String        // externalstorage provider URI
    fun filePath(volume: String = "primary"): String       // /storage/emulated/0/Documents/ModelLibrary
}
```

```kotlin
// sdk
fun openSharedAtDefaultPath(
    context: Context,
    volume: String = "primary",
    confirmForeign: Boolean = false,
): LibraryOpen
```

- 仅当 `Environment.isExternalStorageManager()` 为真、且 `filePath` 存在并可写时可用；
  否则返回 `Rejected(UNSUPPORTED 或 DIRECTORY_AUTH_REQUIRED)`，不静默回落到私有库。
- 打开的是「真实路径库」：`StorageLocation.kind = SHARED_TREE`，但 `displayName` 标为
  `Documents/ModelLibrary (全盘权限)`，诊断里说明「依赖全盘权限，卸载/撤销后失效」。
- 库布局与共享库完全一致，别的 App 仍可用 SAF 授权到同一目录读取。

## 管理 App

- `DEFAULT_TREE` 改为 `DefaultLocation.treeUri()`；
- 存储位置页展示 `DefaultLocation.RELATIVE_DIR`，不再硬编码字符串。

## 验收

| 编号 | 判据 |
| --- | --- |
| A67 | 未获全盘权限：`openSharedAtDefaultPath` 返回 `Rejected`，日志含 `allFiles=false`；授予后（若 ROM 允许）打开成功并能读到已有 `ready.json`；ROM 拒绝时按既有 `docs/all_files_permission.md` 记 note 不判失败 |
| A68 | `DefaultLocation.treeUri()` 与设备实际选择器落点一致（`primary:Documents/ModelLibrary`），`filePath()` 以 `/storage/emulated/0` 开头 |

## 风险

- `Documents/` 由系统 UI 创建，用户可改名/删除；入口必须校验存在与可写，失败给稳定错误码。
- Play 政策对 `MANAGE_EXTERNAL_STORAGE` 有审查，默认关闭。
- 多用户/工作资料下 `primary` 不等于用户想要的位置，文档写明「默认值只作推荐」。
