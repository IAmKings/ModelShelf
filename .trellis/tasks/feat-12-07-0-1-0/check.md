# 检查结论（check）

| 项 | 命令 | 结果 |
| --- | --- | --- |
| 全量门禁 | `./gradlew clean check` | 通过（262 tasks；审计后复跑 `./gradlew check` 254 tasks 通过） |
| 单测 | 同上 | 108 个用例，0 失败 |
| Release 构建 | `:core:jar :sdk:assembleRelease` | 通过 |
| 公开 API | `python3 scripts/verify_public_api.py` | 完全一致（1700 行） |
| 消费方 | `./scripts/check_consumer.sh 0.1.0-beta.20` | 通过 |
| lint | `./gradlew check` | 0 error；manager 19→18 条 warning（`NotShrinkingResources` 已消除） |
| 发布演练 | `./scripts/package_release.sh v0.1.0-rc.3` | 通过；versionCode 1001，签名 `cd1485c5…` |
| 资产守卫 | `.github/workflows/release.yml` | 命中 `modelshelf-fixture-*` 即失败 |

## 未覆盖

- AUD-01 的修复没有专门的 SAF 真机用例（`verify` 需要真实共享目录）；改动只涉及错误码选择，
  由 `A18`（篡改后 `verify` 失败）间接覆盖路径，本次以代码审查为准。
- 未重跑 61 条设备用例：审计只改错误码与打包脚本，运行时行为不变；正式版发布前若要求，
  可再跑一轮 `run_case.py --all`。
