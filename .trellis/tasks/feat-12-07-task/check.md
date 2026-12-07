# 检查：私有库迁移（A63/A64）

## 门禁

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | EXIT=0（单测全绿、lint 无 error） |
| `:core:test` | 108+ 全绿（`ContractModelTest` 的根条目集合已含 `migrations`） |
| `verify_public_api.py` | 重冻 **1776 行**，再跑「与基线完全一致」 |
| `:sdk:assembleRelease` | 成功 |

## 设备验收

| 用例 | 判据 | 结果 |
| --- | --- | --- |
| A63 | 首屏推荐共享目录，未授权时给「使用推荐目录」，私有库有「其它应用看不到」提示 | 通过 |
| A64 | shell 造私有库 → 拿共享授权冷启动 → `migrations/<pkg>-21fcd133.json`、`state=completed`、共享 `ready.json`、管理端 `migrations count=1` | 通过 |

A64 证据：`docs/acceptance/evidence/A64/result.json`（5/5）。

## 没做的事（写进文档）

- 自动迁移只在 `open` 拿到共享库时触发一次，不重试、不阻塞主路径；失败只记 `MODELSDK` 日志。
- 跨 App 仍不能代迁：沙箱不允许别的 App 读私有 `filesDir`，中心 App 只能展示记录。
