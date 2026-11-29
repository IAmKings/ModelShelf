> 已被 **v0.1.0-beta.9** 取代（界面边缘、深色色带与品牌图标）。

# ModelShelf v0.1.0-beta.8（内测）

这一版只有两件事：**应用内更新**与**主题三态**。SDK 行为未变，接入方不需要改代码。

## 变化

### 1. 应用内更新（ReleaseKite）

- 管理 App 接入 [ReleaseKite](https://github.com/IAmKings/ReleaseKite) `v0.1.0`，以本仓库 GitHub Release 为版本源。
- 「关于」页新增「更新」面板：检查更新、自动检查、接收预发布（Beta）、更新线路重置；相位直接显示在行尾。
- 首次下载会请求通知权限（Android 13+），随后由系统安装器接管；不做静默安装。
- 资产约定：`modelshelf-manager-<versionName>.apk`。CI 发布用一次性测试签名，与本地/正式签名不同，
  覆盖安装会被系统拒绝——这是预期行为，正式发版必须用与已装包一致的签名。

### 2. 主题三态

- 新增 `design/.../NativeTheme.kt`：`ThemeMode { SYSTEM, LIGHT, DARK }`，默认跟随系统，选择持久化到 `modelshelf-theme/mode`。
- `NativeColors` 通过 CompositionLocal 注入，`NativeTokens.Dark` 真正生效；状态栏/导航栏图标与底色随主题切换。
- 「关于 → 外观」三行单选，切换立即生效，不重启 Activity。

## 产物

| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `modelshelf-sdk-0.1.0-beta.8.aar` | 170K | `a9ae86dca5c595247d8dd8ca87034d7eb2bcf579f40925040184dd3637c7c94f` |
| `modelshelf-core-0.1.0-beta.8.jar` | 189K | `52fad7fabef12da9bd062d9667160696357854b6e3de9fcfca8b54df6396b266` |
| `modelshelf-manager-0.1.0-beta.8.apk` | 1.9M | `8310f44bfc40527b0eccf24039f64c061a3a5cc1be07aa268bf850a9d8c65b9c` |

- `versionCode=100`、`versionName=0.1.0-beta.8`、`application-label='ModelShelf'`。
- 管理 App 签名 `SHA-256 6d80e5e4…a4f7`（与 beta.7 相同，可覆盖安装）。

## 验证

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | EXIT=0 |
| 公开 API 基线 | 与 143 行基线完全一致（SDK 契约未变） |
| A39 主题三态 | 7/7：浅/深切换、`SYSTEM` 跟随系统、重启保留、截图留档 |
| A40 应用内更新 | 7/7：同版本「已是最新」；低版本冷启动弹出「发现新版本 0.1.0-beta.7 / 1.6 MB」；下载后安装器回显「安装包无效或签名不一致」 |
| 回归 | A25 / A27 / A28 / A34 / A35 / A38 通过 |

## 已知限制

- GitHub 匿名 API 60 次/小时，连续检查会撞「检查超时」；面板可直接重试。
- CI 测试签名与本地签名不同，安装器拒绝覆盖属预期；正式分发请用自己的钥匙按 `docs/ci_and_release.md` 发布。
- 深色主题只做过真机目测走查，没有自动化对比度检测。
- 其余限制见 `docs/acceptance/README.md` 的 1–20 条。

## 复现

```bash
./gradlew check
./scripts/package_release.sh v0.1.0-beta.8
```

CI 在推 `v*` tag 时自动执行同一套 `scripts/package_release.sh` 并创建 Release。
