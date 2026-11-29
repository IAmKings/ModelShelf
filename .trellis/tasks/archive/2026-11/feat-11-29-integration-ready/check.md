# Check：SDK 接入就绪包

## 门禁

| 检查 | 结果 |
| --- | --- |
| `./gradlew check` | EXIT=0 |
| `scripts/verify_public_api.py --aar sdk/build/outputs/aar/sdk-release.aar` | 「公开 API 与基线完全一致」（143 行，SDK 契约未变） |
| CI run `46237233424` | `check` success、`consumer` success（新增 job） |

## 验收

| 编号 | 结果 | 证据 |
| --- | --- | --- |
| C1 消费方独立构建 | 通过 | `./scripts/check_consumer.sh 0.1.0-beta.8` → `samples/consumer/app/build/outputs/apk/debug/app-debug.apk`（1,643,305 字节），只引用 `com.modelshelf:modelshelf-sdk` / `modelshelf-core` |
| C2 一条命令 | 通过 | 脚本从 `SdkContract.SDK_VERSION` 取版本，发布 + 构建 + 断言，退出码 0 |
| C3 负向验证 | 通过 | 删掉本地坐标后 `-PmodelshelfVersion=9.9.9 --refresh-dependencies` → EXIT=1，`Could not resolve com.modelshelf:modelshelf-sdk:9.9.9`；把用例写进文档与脚本注释 |
| C4 文档齐全 | 通过 | `docs/integration_guide.md`、`docs/compat_matrix.md`、`docs/security_review_package.md`，README 已加链接，版本号与 `docs/api_contract_v0.1.0.md` 一致 |
| C5 门禁不变 | 通过 | check 绿；公开 API 基线未变 |

## 已知限制

- 示例只演示到「读 1 MiB」；引擎按路径加载的场景指向 `library.cache(ref)` 与上游文档，不在示例里跑真实引擎。
- 兼容矩阵只列已实测组合（AGP 9.5.2 / Kotlin 2.4.21 / compileSdk 37.1 / JDK 21）；AGP 8.13 只做过 AAR 元数据读取验证，未跑完整 sample。
- CI 的 consumer job 与 check job 共用 `~/.gradle` 缓存但相互独立，重复发布一次 mavenLocal（约 20 秒），暂不合并。
