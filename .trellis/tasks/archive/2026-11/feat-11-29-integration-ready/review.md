# Review：SDK 接入就绪包

## 结构

- `samples/consumer/` 是**独立 Gradle 工程**（自带 `settings.gradle.kts`），不在根 `settings.gradle.kts`
  的 include 列表里，因此不会反向依赖 `:sdk`/`:core` 工程，只认 `mavenLocal()` 里的发布坐标。
- `scripts/check_consumer.sh` 是唯一入口：读 `SdkContract.SDK_VERSION` → `publishToMavenLocal`
  → `./gradlew -p samples/consumer :app:assembleDebug` → 断言 APK 存在。CI 与本地同一套逻辑。
- `samples/consumer/build.gradle.kts` 用 `buildscript { classpath(kotlin-gradle-plugin:2.4.21) }`
  提升编译期 Kotlin——AGP 9 内置版本读不了 SDK 的 2.4 元数据，这是消费方最小修复，已写进兼容矩阵。

## 有意选择

- 示例**不下载真实模型**：`MANIFEST_URL` 留空，点「下载示例模型」只提示；这样 CI/开发者不会因
  外部网络或模型体积把构建卡住。要演示下载，填上自己的清单地址即可。
- 示例用 `startActivityForResult`（旧 API）而不是 `ActivityResultContracts`，为了不额外引入
  `androidx.activity` 依赖；正式接入方用新 API 更合适，指引里已说明。
- 三份文档故意分开：接入指南面向开发者，兼容矩阵面向构建负责人，安全材料包面向评审。

## 风险

- `mavenLocal` 解析有缓存：同名版本重发后消费方要 `--refresh-dependencies`（已写进文档）。
- 消费方若继承本仓库的 `gradle.properties`（含 macOS JDK 路径）会出问题；CI 已删该行，文档有提示。
