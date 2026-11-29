# PRD：接入 ReleaseKite 更新并支持主题切换

## 背景

管理 App 已发到 `v0.1.0-beta.7`，更新目前靠用户自己下载 APK；`:design` 里备了
`NativeTokens.Dark`，但界面固定走 Light。两件事都在「产品可用」这一层，合到一个任务里做。

## 目标

1. 管理 App 接入 [ReleaseKite](https://github.com/IAmKings/ReleaseKite) `v0.1.0`，以本仓库
   GitHub Release 为版本源，完成「检查更新 → 更新弹窗 → 下载 → SHA-256/签名校验 → 系统安装」
   全链路；不引入自建更新服务。
2. Native 界面支持 **Light / Dark / 跟随系统** 三态切换，选择持久化，重启后保留，系统主题变化时
   Following 模式实时跟随。

## 非目标（本期不做）

- 灰度、强制更新、Beta 通道：ReleaseKite 的 `metadataAssetSuffix` 先置 `null`，后续按需开。
- 静默安装、绕过系统安装器。
- SDK（`:sdk`）内的更新能力：更新只属于管理 App。
- 自动检查的定时策略可先用库默认值，不在本期调参。

## 交付内容

### A. ReleaseKite 接入

| 项 | 内容 |
| --- | --- |
| 依赖 | `com.github.IAmKings.ReleaseKite:releasekite-compose:v0.1.0`（JitPack，CI 需要 `maven("https://jitpack.io")`） |
| 初始化 | 新增 `ModelShelfApp : Application`，`ReleaseKite.initialize(repository = "IAmKings/ModelShelf", apkAssetPattern = Regex("modelshelf-manager-.*\\.apk$"), metadataAssetSuffix = null)` |
| UI | 根 `setContent` 里挂 `ReleaseKiteHost()`；「关于」页放 `ReleaseKiteUpdateRow`（检查更新）与 `ReleaseKiteSettingsSection`（自动检查/线路） |
| 权限与清单 | `POST_NOTIFICATIONS`（Android 13+ 运行时申请）、FileProvider（库自带 provider 需要的配置按接入指南补）、`INTERNET` 已有 |
| R8 | 按 ReleaseKite 接入指南补 keep 规则，`minifyRelease` 后自检 |
| 资产约定 | GitHub Release 里已有 `modelshelf-manager-<version>.apk`；`versionCode` 递增、签名与已安装包一致才能装（CI 一次性测试签名与本地正式签名不同，属预期拒绝） |

### B. 主题切换

| 项 | 内容 |
| --- | --- |
| 状态 | `ThemeMode { SYSTEM, LIGHT, DARK }`，存 `SharedPreferences`（`modelshelf-theme`），默认 `SYSTEM` |
| 注入 | `CompositionLocal` 提供 `NativeColors` + `dark: Boolean`；`nativeColors()` 改为读 Local，`NativeTokens.Dark` 真正生效 |
| 页面 | 「关于」页加「外观」段：跟随系统 / 浅色 / 深色 三选一，切换立即生效，不重启 Activity |
| 系统联动 | `SYSTEM` 时监听 `isSystemInDarkTheme()`，系统切换即跟随；状态栏/导航栏图标按明暗调整对比 |
| 组件 | 玻璃、rim、阴影、暖光在深色下用 Dark token；禁止出现低对比灰（ink3 在深色底上需 ≥ 4.5:1） |

## 验收（真机 + 证据）

| 编号 | 判据 |
| --- | --- |
| A39 | 主题三态：分别切到 Light/Dark，截图与 token 对比；`SYSTEM` 下用 `cmd uimode night yes/no` 切换系统主题，界面跟随且无需重启；杀进程重开保留上次选择 |
| A40 | 更新检查：在已安装 `beta.7`（或更低）的包上点「检查更新」，对真实仓库断言「发现新版本」与版本号/体积；仓库无更新版本时提示已是最新；下载/安装链路只验证到「下载完成 + 签名/哈希校验」，不实际覆盖安装（CI 测试签名与已装包不一致，安装器会拒绝，属预期并写入证据） |
| 回归 | A25/A27/A28/A34/A35/A38 等与「关于/诊断/传输」页相关的用例复跑通过；`./gradlew check` 绿；公开 API 基线不变（更新与主题不进 SDK 契约） |

## 风险与取舍

- **JitPack 可用性**：首次解析该依赖需要公网；CI 需允许 jitpack。若不可用，退回「自行编译 AAR 并放 `libs/`」——作为备选但不首选。
- **签名不一致**：CI 产物用一次性测试签名，正式用户必须用与已装包相同的签名发布；`README` 与 `docs/ci_and_release.md` 写清楚。
- **深色对比度**：Dark token 需要逐页走查（玻璃底 + 琥珀在深色上偏亮，必要时把 tint 降到 `#D9A14A` 级别）。
- **主题不应污染 SDK**：`:design` 的 `NativeColors` 只服务界面，SDK 保持无 UI 依赖。

## 已确认（2026-11-29）

1. 更新范围：只做管理 App，不碰 SDK —— 已确认。
2. 主题默认值：`SYSTEM`（跟随系统）—— 已确认。
3. `dist/v0.1.0-beta.1…beta.5` 的夹具 APK 已删除并重算 `SHA256SUMS`；GitHub 侧只有 `v0.1.0-beta.7` 一个 Release，资产为 core jar / manager apk / sdk aar / SHA256SUMS，无夹具。
