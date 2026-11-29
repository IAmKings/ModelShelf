# Check：ReleaseKite 更新 + 主题三态

## 门禁

| 检查 | 结果 |
| --- | --- |
| `./gradlew check` | EXIT=0（单测 + lint，含 `:design` 与 `:app-manager`） |
| `python3 scripts/verify_public_api.py --aar sdk/build/outputs/aar/sdk-release.aar` | 「公开 API 与基线完全一致」（143 行） |
| `:app-manager:assembleRelease` | 通过，1,965,915 字节，`versionCode=100` / `versionName=0.1.0-beta.7` |
| `aapt2 dump badging` | `application-label:'ModelShelf'` |

## 新增验收

| 编号 | 结果 | 关键证据 |
| --- | --- | --- |
| A39 主题三态 | 7/7 通过 | `evidence/A39/result.json`；`theme mode=SYSTEM/DARK/LIGHT`、`theme dark=true/false`；`cmd uimode night yes|no` 跟随；`prefs` 落盘、杀进程重开保留；`dark.png` / `light.png` |
| A40 应用内更新 | 7/7 通过 | `evidence/A40/result.json`；同版本「已是最新」；`versionCode=99` 构建冷启动「发现新版本 0.1.0-beta.7 / 1.6 MB」；下载后安装器回显「安装包无效或签名不一致，已拒绝安装」（CI 测试签名 vs 本地 debug，预期） |

## 回归

| 编号 | 结果 |
| --- | --- |
| A25 诊断探针 | 通过（`probe id=… writable/seekable/lock=true`、报告含 `probe` 段、两次 ID 一致） |
| A27 详情与跨 App 进度 | 通过（`progresses count=1 … 12500992/461373440`；`详情 smoke-tiny@1 state=READY entry=weights.bin files=2`） |
| A28 下载确认与仅 Wi-Fi | 通过（确认前零请求、取消后零请求、确认后 `network=66048`） |
| A34 后台前台服务 | 通过（`后台服务 启动 embedding-large@1`、`bytes=461373440`、staging 清空） |
| A35 遥测 | 通过（默认不落盘、`count=1`、样本不含 URI/包名/路径、自检后清空） |
| A38 缓存默认策略 | 通过（`smoke-tiny Disabled`、`sensevoice Ready reused=false→true`、只缓存 `319459fd…`） |

## 已知限制（已写入 `docs/acceptance/README.md` 18–20）

- GitHub 匿名 API 配额会限流「检查更新」，A40 用 note 记录，不当假失败。
- CI 测试签名与本地签名不同，安装器拒绝覆盖是预期，只证明「已下载校验并交给安装器」。
- 深色对比度只做人工走查，没有自动化检测。
