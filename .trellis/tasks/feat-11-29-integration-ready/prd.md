# PRD：SDK 接入就绪包

## 背景

SDK 契约已经冻结（`docs/api_contract_v0.1.0.md`，基线 143 行），管理 App 与三个夹具在真机上把
A01–A40 跑通。但业务方要接入，还缺四样「拿起来就能用」的东西：可运行的示例工程、一页接入指南、
兼容矩阵与自检脚本、安全评审材料。本期把这些补齐，并把「外部消费方能编译」变成 CI 门禁。

## 目标

1. `samples/consumer/`：一个最小 Android App，只通过发布坐标（`mavenLocal` 中的
   `com.modelshelf:modelshelf-sdk`/`modelshelf-core`）引用 SDK，演示 open → ensure → openModel 全链路，
   **不引用本仓库任何 project 依赖**；`./scripts/check_consumer.sh` 一条命令能构建它。
2. `docs/integration_guide.md`：一页接入指南（依赖坐标、申请目录、打开库、确保模型、读 FD、错误处理、
   权限、R8 规则），配可复制片段；README 链过去。
3. `docs/compat_matrix.md`：AGP（8.13+ / 9.5.2）、Kotlin 2.4.21、compileSdk 37.1、JDK 21、
   coroutines 1.11.0、minSdk 26 的兼容矩阵与已知坑（AGP 9 内置 Kotlin 读不了 2.4 元数据等）。
4. `docs/security_review_package.md`：给业务方安全评审的材料清单——签名与校验、错误码、
   目录布局与可见性规则、诊断报告字段、威胁模型与不做什么（不静默降级、不绕过系统安装器）。
5. CI 增 `consumer` job：`publishToMavenLocal` → 构建 `samples/consumer`，失败即红。

## 非目标

- 不引入新依赖、不改 SDK 契约（任何契约变化都另开任务）。
- 不把 sample 打包成发布资产。
- 不写业务方应用代码；示例只到「拿到可读文件」为止。

## 验收

| 编号 | 判据 |
| --- | --- |
| C1 | `./gradlew :core:publishToMavenLocal :sdk:publishToMavenLocal` 后，`samples/consumer` 在独立 Gradle 配置下 `assembleDebug` 成功，APK 产出且不含本仓库 project 依赖 |
| C2 | `scripts/check_consumer.sh` 一条命令跑完「发布 → 构建 → 断言 APK 存在」，退出码 0 |
| C3 | CI `consumer` job 在 PR/推送上绿；故意把 sample 的依赖版本写错能让它红（人工验证一次并记录） |
| C4 | 三份文档齐全、链接可达；`docs/api_contract` 与兼容矩阵中的版本号一致 |
| C5 | `./gradlew check` 与公开 API 基线不变 |

## 风险

- `samples/consumer` 若把 sample 的 `settings.gradle.kts` 纳入根构建会污染依赖图 → 用独立
  `settings.gradle.kts` 并把它从根 `settings` 排除（`samples/` 不 include）。
- `mavenLocal` 坐标版本随 `SdkContract.SDK_VERSION` 变化 → 脚本从 `libs.versions.toml` 或
  `SdkContract` 取值，避免硬编码。
- CI 上 `mavenLocal` 与 Gradle 缓存路径不同 → job 里显式 `publishToMavenLocal` 并设 `GRADLE_USER_HOME`。
