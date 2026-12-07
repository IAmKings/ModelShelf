# 检查：0.1.0 正式版

## 门禁

| 项 | 结果 |
| --- | --- |
| `./gradlew clean check` | BUILD SUCCESSFUL，262 tasks |
| JVM 单测 | 108 个，0 失败 |
| `:core:jar :sdk:assembleRelease` | 成功 |
| `python3 scripts/verify_public_api.py` | 与基线完全一致（1700 行） |
| `./scripts/check_consumer.sh 0.1.0` | 退出码 0，示例 APK 1,675,021 字节 |
| `aapt2 dump badging` | `versionCode=1002`、`versionName=0.1.0`、`application-label='ModelShelf'` |
| `apksigner verify --print-certs` | `cd1485c5af451ba4708b928e597fcb2640542f2cb8b115eabd66b53275fe1fd4` |

## 设备回归

- 全量 `run_case.py --all`：59 条用例，最后一轮 **57/59**；A14/A50 的失败是脚本自身的两个问题（持锁点击无重试、重绑后仍停留在存储页），修复后单跑通过。
- 其余 57 条在同一轮内通过，证据在 `docs/acceptance/evidence/`。
- 本轮端到端修掉的产品缺陷：超长暂存自愈（A08 恢复 `resumedFrom=9437184`）；`verify()` 损坏清单报 `IO_ERROR`。

## 产物

`dist/v0.1.0/`：core 223,326 / manager 1,604,851 / sdk 209,181 + `SHA256SUMS`，`shasum -c` 三条 OK。

## 已知限制（摘）

合成模型、release 包不可 `run-as`、MIUI 拒绝 shell 授予 `MANAGE_EXTERNAL_STORAGE`（A55 只验回落）、A54 用 mock 镜像、A20 只有四个测试签名、A40 依赖 GitHub 匿名配额。完整列表见 `docs/acceptance/README.md`。
