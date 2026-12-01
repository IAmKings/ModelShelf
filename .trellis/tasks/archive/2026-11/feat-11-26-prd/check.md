# 验收检查（feat-11-26-prd，W1+W2，beta.4）

## 构建与静态检查

| 命令 | 结果 |
| --- | --- |
| `./gradlew check` | 绿（单测 + lint） |
| `python3 scripts/verify_public_api.py` | 「公开 API 与基线完全一致」（140 行） |
| `./gradlew :sdk:assembleRelease` 等五个 release 目标 | 绿 |

## 真机验收

`python3 scripts/acceptance/run_case.py --all` → **33/33**（A01–A20、A22–A35）。

release 包抽查（`dist/v0.1.0-beta.4/` 安装后）：A02 `network=0 elapsedMs=60`；A22 `handles result=PASS`；A34 前台服务退后台继续至 `bytes=461373440`；A35 默认不落盘、`clean=true`、样本 `ensure:21fcd133aaa4:OK:66048`（release 上跳过两项 `run-as` 文件断言，已记为限制 13）。

## 交付物

- `dist/v0.1.0-beta.4/`：aar 169 KB、manager 1.6 MB、三个夹具各 1.4 MB，`SHA256SUMS` 校验通过。
- 版本：四份 APK `versionCode=100 versionName=0.1.0-beta.4`。
- 签名：四份互不相同（Manager/Alpha/Beta/Gamma）。
- 文档：`docs/release_notes_v0.1.0-beta.4.md`、`docs/invitation_v0.1.0-beta.4.md`、`docs/prd_completion_v0.1.0-beta.4.md`、`docs/acceptance/README.md`、`docs/prd_remaining_work.md`。

## 已知限制

沿用验收索引的 13 条；W2 剩 W2-10（云盘单文件导入）与 W2-15（只能用路径的引擎），均依赖外部输入或测量，已写入 `docs/prd_remaining_work.md`。
