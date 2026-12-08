# 检查

| 项 | 结果 |
| --- | --- |
| `./gradlew check :core:jar :sdk:assembleRelease` | BUILD SUCCESSFUL |
| `:core:test` | 绿，含新增 `UpgradeOfferTest` 2 例 |
| `verify_public_api.py --update` 后复跑 | 「公开 API 与基线完全一致」，基线 1839 行 |
| `:app-manager:assembleDebug` | 绿（`upgradeOffer` + 迁移进度接线） |
| `:fixtures:alpha:assembleDebug` | 绿（新增「评估迁移」按钮） |
| 文档 | README「存储与拷贝」、guide §21、api_contract 增量 |

未覆盖：真机上的 `upgradeOffer` 私有库 + 授权组合没有新增用例，沿用 A64/A65 的迁移证据；`benefitBytes` 由 JVM 用例覆盖。
