# Review：ReleaseKite 更新 + 主题三态

## 契约影响

- `:sdk` / `:core` 的公开 API 未变：`verify_public_api.py` 报「与基线完全一致」。
- `:design` 没有独立 API 基线（不进 AAR、不在 `maven-publish`），本次只新增 `NativeTheme.kt` 与
  `NativeTokens` 的读法，`nativeColors()` 由固定 Light 改为读 `CompositionLocal`，调用方全部在本仓库内。
- 新增第三方依赖仅 `:app-manager`：`com.github.IAmKings.ReleaseKite:releasekite-compose:v0.1.0`
  （JitPack，作用域限定 `com.github.IAmKings.*`），SDK 消费方不受影响。

## 实现要点

### 更新（ReleaseKite）

- `ModelShelfApp` 里 `ReleaseKite.initialize(...)`，`repository=IAmKings/ModelShelf`，
  `apkAssetPattern=modelshelf-manager-.*\.apk$`，`metadataAssetSuffix=null`（灰度/强制先不开）。
- `ReleaseKiteHost` 挂在根内容之上；「关于」页的「更新」面板用 `ReleaseKite.manager.state` 自绘行，
  与 Native 风格一致，不直接用库自带的 Material 组件（只借用状态与动作）。
- Manifest 合并确认拿到 `REQUEST_INSTALL_PACKAGES`、`ReleaseKiteFileProvider`（authority
  `com.modelshelf.manager.releasekite.updates`）与前台服务/通知权限。
- 资产命名沿用发布脚本：`modelshelf-manager-<versionName>.apk`；CI 用一次性签名，
  与本地 debug/正式签名不同，安装器拒绝覆盖属预期。

### 主题

- `ThemeMode { SYSTEM, LIGHT, DARK }` 存 `modelshelf-theme/mode`，默认 `SYSTEM`。
- `NativeTheme` 用 CompositionLocal 注入 `NativeColors` 与 `dark`；`SYSTEM` 走 `isSystemInDarkTheme()`。
- 状态栏/导航栏图标与底色随主题切换（`LaunchedThemeBars`），并打 `theme dark=` 日志供验收断言。
- 「关于」页的「外观」段三行单选，切换立即重组，不重启 Activity。

## 过程中修掉的问题

1. A39 首轮因为安装的是旧 debug 包（未含 `theme mode=`/`theme dark=` 日志）而全红——属于验收环境未刷新，
   重建并重装后 7/7 通过；用例保留日志断言，避免以后悄悄回退。
2. A40 阶段一假设设备上是「正式版本构建」，上轮留下的 `versionCode=99` 版本会直接让「已是最新」变红；
   用例开头先重建并重装正式构建，再跑三个阶段。
3. A40 首次点「立即更新」被 Android 13 通知权限弹窗挡住（`GrantPermissionsActivity`），
   用例显式处理「始终允许」；另发现 MIUI 的权限页也带 `packageinstaller` 字样，焦点判定排除 `GrantPermissions`。
4. GitHub 匿名 API 有 60 次/小时配额，连续验收会撞上「检查超时」；用例把这种情况写成 note 而不是假失败，
   并把 13:14 手工跑到「安装包无效或签名不一致」的截图留作证据。

## 有意不做

- 不做灰度/强制更新（`metadataAssetSuffix=null`），也不做自建更新服务。
- 不改 SDK：更新只是中心 App 的生命周期能力。
- 不做系统级深色自动化对比度检测；深色只走真机走查 + 截图留档。

## 风险

- JitPack 首次解析依赖依赖公网；CI 已允许该 maven 源，若 JitPack 超时可临时改用本地 AAR，但不作为默认路径。
- CI 签名与正式签名必须分开：README 与 `docs/ci_and_release.md` 已写明，正式发版要用自己的钥匙。
