# 检查：私有库检测共享授权

## 门禁

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | 绿（单测 + lint 无 error） |
| `:core:jar` / `:sdk:assembleRelease` | 成功 |
| `verify_public_api.py` | 重冻 **1795 行**，再跑「与基线完全一致」 |

## 设备验收

| 用例 | 判据 | 结果 |
| --- | --- | --- |
| A65 | 私有库 + 共享授权：`upgrade available=<opaque>`；点「迁移并切换」→ `upgrade migrated imported=0 skipped=1`、`migrations count=2`、共享库 `ready.json` 在 | 通过 |
| A66 | 撤销授权后私有库：`upgrade available=none` | 通过 |

A65 用 `run-as` 直接往管理 App 私有库塞一份实体，避免依赖 UI 下载链路；`skipped=1` 表示共享库
已有同 digest 实体，迁移按设计跳过复制并写 completed 记录。

## 未做 / 偏离

- 面板里没有「保持私有」按钮：Compose 行点击在扫码式自动化里容易误触，改成一段说明文字；
  `keepPrivate()` 仍保留在 controller（会话内抑制），需要时可接回按钮。
- 自动切换仍然不做：`pendingSharedUpgrade()` 只提供位置，切换由调用方显式发起。
