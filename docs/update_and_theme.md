# 更新与外观

## 应用内更新（ReleaseKite）

管理 App 用 [ReleaseKite](https://github.com/IAmKings/ReleaseKite) `v0.1.0` 做应用内更新，
版本源就是本仓库的 GitHub Release，没有自建更新服务。

- 初始化：`app-manager/src/main/kotlin/com/modelshelf/manager/ModelShelfApp.kt`
  （`repository = "IAmKings/ModelShelf"`，`apkAssetPattern = Regex("modelshelf-manager-.*\\.apk$")`，
  首版 `metadataAssetSuffix = null`，即不启用灰度/强制）。
- UI：根布局挂 `ReleaseKiteHost()`，「关于」页放检查更新行与设置区。
- 依赖：JitPack 坐标 `com.github.IAmKings.ReleaseKite:releasekite-compose:v0.1.0`，
  仓库声明在 `settings.gradle.kts`，只放行 `com.github.IAmKings.*` 这一组。

### 发布侧约定

| 项 | 要求 |
| --- | --- |
| tag | `v<versionName>`，例如 `v0.1.0-beta.7` |
| APK 资产 | 文件名 `modelshelf-manager-<versionName>.apk`，且同一个 Release 里只能匹配到一个 |
| 完整性 | GitHub 给资产自动算 `digest`（ReleaseKite 直接读），无需额外上传 `.sha256` |
| 版本 | APK 的 `versionCode` 必须大于已安装版本 |
| 签名 | 必须与已安装包一致；CI 用一次性测试签名，只用于验证链路，不能覆盖正式安装 |

发布流水线 `.github/workflows/release.yml` 已经按这个形状产出资产；本地
`scripts/package_release.sh <tag>` 生成同样的文件名。**夹具 APK 不进发布资产**，
`release.yml` 里有一道 `modelshelf-fixture-*` 守卫。

### 局限

- 首次安装未知来源需要用户授权；Android 12+ 会跳系统设置页。
- 未启用灰度/强制与 Beta 通道；需要时先补 `-update.json` 资产，再把
  `metadataAssetSuffix` 打开，并在「关于」页暴露通道开关。
- 通知权限被拒时下载仍继续，回到前台会自动校验并拉起安装器。

## 外观（Light / Dark / 跟随系统）

- Token：`design/src/main/kotlin/com/modelshelf/design/NativeTokens.kt`（`Light` / `Dark` 两套色板）。
- 注入：`design/src/main/kotlin/com/modelshelf/design/NativeTheme.kt` 的 `NativeTheme(mode)`，
  通过 `LocalNativeColors` 提供当前色板，组件统一从 `nativeColors()` 取色。
- 三态：`ThemeMode { SYSTEM, LIGHT, DARK }`，默认 `SYSTEM`，存
  `SharedPreferences("modelshelf-theme")`；入口在「关于 → 外观」。
- 系统栏：切主题时同步 `isAppearanceLightStatusBars/NavigationBars` 与两条栏底色，避免深色内容
  配白色状态栏。
- 验收：A39（三态、落盘、重启保留、系统深色跟随）；截图在 `docs/design/shots/`。

## 验收编号

- A39：主题三态与跟随系统，见 `docs/acceptance/evidence/A39`。
- A40：ReleaseKite 检查、下载与安装器拒绝，见 `docs/acceptance/evidence/A40`。

## 更新包下载线路（0.1.4 起）

「关于」页把**更新**与**关于**拆成两个面板。「更新」面板底部默认只显示**一行摘要**——
当前优先线路 + 状态，点一下展开明细（`rememberSaveable`，切页不丢）：

| 行 | 含义 |
| --- | --- |
| 直连 GitHub | `api.github.com` / `github.com` 直连 |
| 镜像 · ghfast.top | `downloadMirrors` 的第 1 项 |
| 镜像 · gh-proxy.com | 第 2 项 |
| 镜像 · ghproxy.net | 第 3 项 |

- 状态来自 ReleaseKite 的 `UpdateUiState.routeHealth`：`尚未使用` / `正常 · N ms` /
  `最近失败 N 次` / `冷却中 · 连续失败 N 次`。
- 摘要取 `routeHealth` 中第一条「有成功记录且不在冷却」的线路，都没有则回落「直连 GitHub」。
- 线路**不可手动选择**：ReleaseKite 只提供「直连失败两次后按序回退 + 失败线路冷却 6 小时」，
  没有运行时切换 API；因此本页不放下拉框，只在有失败记录时出现「重置线路状态」（清冷却与计数）。
- 镜像清单一处定义：`ModelShelfApp.DOWNLOAD_MIRRORS`，界面与 `ReleaseKiteConfig` 读同一份。

## 首屏动作按钮（0.1.4 起）

`选择共享目录 / 重新打开(Auto) / 改用私有目录 / 撤销本 App 授权` 改成 2×2 按钮网格，
左图标 + 文案，`NativePanelButton` 统一 44dp 高、22dp 圆角、well 底 + 0.6dp 边。

之前按钮与外层卡片「重叠」的根因不是间距或固定宽度，而是 **`ButtonGrid` 直接
`fillMaxWidth()`，没有跟随面板 18dp 内边距**：按钮左右边缘顶到卡片圆角上。
现在 `ButtonGrid` 自己加 `horizontal = Space.panelPad`，按钮宽度自然收到内容区宽，
不再需要单独压窄。

## 更新开关的默认值与状态

| 开关 | 默认 | 状态来源 |
| --- | --- | --- |
| 自动检查更新 | **关**（首次安装写入一次） | `UpdateUiState.autoCheckEnabled` |
| 接收预发布版本（Beta） | **关**（`UpdateChannel.STABLE`） | `UpdateUiState.channel == BETA` |

- 之前 Beta 行读的是 `betaChannelEnabled`（配置能力，恒 `true`），所以永远显示「开」、点了也没变化；
  现在读真实 `channel`，切换走 `UpdateManager.setChannel(...)`，日志打 `预发布通道 target=BETA|STABLE`。
- 自动检查默认由 `ModelShelfApp.defaultAutoCheckOff()` 在首次启动写一次 `setAutoCheckEnabled(false)`，
  本地标记 `modelshelf-update/auto-check-defaulted`；之后用户手动打开不会被覆盖。
- `betaChannelEnabled=false` 时整行隐藏（配置不允许 Beta）。

线路健康只在下载更新包时记录（失败/成功/延迟），版本检查固定直连 `api.github.com`，
所以没有新版本可下时四条线路都会显示「首次下载后显示」。

## 首页联动与共享说明（0.1.4 起）

- 首页「已发布模型」行可点，直接切到「模型列表」；行尾显示 `chevron`。
- 「目录与授权」标题右侧的 `!` 按钮打开共享说明框（四层：一份实体 / 管理 App / 业务 App / 私有与缓存），
  关闭时打 `共享模式说明 关闭`。说明只用一次，不写 prefs。

## 首页信息收敛（方案 A）

一屏只回答「共不共享、库在哪、去哪看模型」，操作留在第二块：

| 信息 | 现在只出现在 |
| --- | --- |
| 状态「已就绪」 | hero 面板摘要（页副标题改为「一份模型，多个应用共用」） |
| 模型数量 | hero 行副标题「N 个模型 · 其他 App 可直接复用」 |
| 目录 | hero 行标题（`location.displayName`） |
| 动作 | 「目录与授权」按钮区（删掉重复的「当前位置」行与重复状态摘要） |

术语统一：首页与列表用「模型」；「模型包」只保留在导入/诊断等技术文案里。

## 首页视觉主角（模型数量）

- 删除底部两块 `NativeStatTile`（模型包 / 存储位置），它们与 hero 重复。
- hero 改为：库名一行 → 大号 `N` + 「个模型」+ 「已发布 · 校验后只读」→ 「查看模型列表」。
- 理由：目录授权是一次性动作，模型数量与状态才是每次打开都要看的信息。

## 命令样式规则（0.1.4 起）

- `ButtonGrid`（2×2 玻璃按钮）：会改状态或发起任务的命令——刷新列表、校验所选、查看详情、删除所选、
  选择共享目录、重新打开(Auto)、改用私有目录、撤销本 App 授权。
- `ActionRow`（文字行）：导航、次级动作、开关类——查看模型列表、准备路径、读取/保存策略、不再提示。
- 新加命令先判断属于哪一类，不再逐页自选样式。
