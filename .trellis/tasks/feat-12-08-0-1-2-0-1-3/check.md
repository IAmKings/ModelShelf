# 检查：0.1.2 审查

| 项 | 命令 | 结果 |
| --- | --- | --- |
| 全量门禁 | `./gradlew clean check :core:jar :sdk:assembleRelease` | BUILD SUCCESSFUL（287 tasks） |
| 公开 API | `verify_public_api.py --core-jar core/build/libs/core-0.1.2.jar` | 与基线完全一致（1809 行） |
| 消费方 | `check_consumer.sh 0.1.2` | APK 3,296,692 字节 |
| 链接 | 人工核对 + 修复 5 处 | 无断链（脚本化列入 0.1.3） |
| 静态扫描 | TODO/`printStackTrace`/硬编码密钥 | 0 命中 |

P1：AUD13-01/02/03 已关闭。P2：AUD13-04/05/07 记录，AUD13-06/08 为 P3。

已知限制：本机 MIUI 不授予 `MANAGE_EXTERNAL_STORAGE`；设备类用例未在本轮重跑（0.1.2 已发，行为未变）。
