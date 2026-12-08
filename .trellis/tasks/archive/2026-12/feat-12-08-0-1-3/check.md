# 检查：0.1.3

| 项 | 命令 | 结果 |
| --- | --- | --- |
| 全量门禁 | `./gradlew check :core:jar :sdk:assembleRelease` | 绿 |
| 公开 API | `verify_public_api.py --core-jar core-0.1.3.jar` | 与基线一致 |
| 消费方 | `check_consumer.sh 0.1.3` | APK 3,297,250 字节 |
| 文档链接 | `check_doc_links.py` | 120 个文件通过（负向用例退出码 1） |
| 设备 | A69、A70 | 均通过，证据在 `docs/acceptance/evidence/A69|A70/` |
| 发布复核 | `dist/v0.1.3` | `shasum -c` OK；jar 内 `SDK_VERSION=0.1.3` |

## 已知限制

- `DataExtractionRules` 保留 1 条 lint 提示（`allowBackup=false` 时规则冗余）。
- 本轮未重跑全部 60+ 设备用例；A69/A70 覆盖本次改动，其余用例在 0.1.2 已通过且未触及。
