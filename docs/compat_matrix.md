# 兼容矩阵与自检

## 已验证组合（2026-11-29，v0.1.0-beta.8）

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| Gradle | 9.9.2 | wrapper 固定 |
| AGP | 9.5.2 | Android 模块使用 AGP 内置 Kotlin，不再 apply `kotlin.android` |
| Kotlin | 2.4.21 | 消费方需显式提升（见下方坑 1） |
| compileSdk | 37 + minor 1 | Compose BOM 2026.11 的依赖要求 37.1，回落 36 会失败 |
| targetSdk | 35 | 管理 App / 夹具 |
| minSdk | 26 | SDK 与示例一致 |
| JDK | 21（编译目标 17） | CI 用 temurin 21 |
| kotlinx-coroutines | 1.11.0 | `ensure` 是挂起函数 |
| Compose BOM | 2026.11.01 | 仅管理 App 与夹具使用，SDK 无 Compose 依赖 |

## 消费方自检

```bash
./scripts/check_consumer.sh                # 发布到 mavenLocal → 构建 samples/consumer → 断言 APK
./gradlew -p samples/consumer --refresh-dependencies -PmodelshelfVersion=9.9.9 :app:assembleDebug
# ↑ 应当失败（Could not resolve com.modelshelf:modelshelf-sdk:9.9.9），用来确认门禁真的在解析依赖
```

CI 的 `consumer` job 每次 push/PR 都跑第一条。

## 已知坑

1. **AGP 9 内置 Kotlin 版本偏低**：直接依赖 AAR 会报
   `Module was compiled with an incompatible version of Kotlin`。在消费方根
   `buildscript { dependencies { classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21") } }`
   即可；不要用 `android.builtInKotlin=false`（会连带要求 `newDsl=false`）。
2. **`plugins { id("org.jetbrains.kotlin.android") }` 在 AGP 9 上报「no longer required」**，
   不要加；用 builtin Kotlin + 上面的 classpath 提升版本。
3. **compileSdk 必须是 37.1**：`compileSdk = 37` + `compileSdkMinor = 1`，
   否则 `checkDebugAarMetadata` 会列出一串「requires libraries and applications that depend on it to compile against version 37 or later」。
4. **JDK 路径**：本机 `gradle.properties` 里可能写着 `org.gradle.java.home`（macOS 专用），
   CI 会先删掉这一行；消费方工程不要继承该配置。
5. **`mavenLocal` 是构建产物缓存**：改完 SDK 重新发布同名版本后，消费方需要
   `--refresh-dependencies` 才会重新解析。
6. **不要用 `java.io.File` 直接拼共享目录路径**：SAF 提供方路径与设备路径不同，
   一律走 `ModelLibrary` 的句柄/缓存路径。

## 版本策略

- SDK 语义化版本；`docs/api_contract_v0.1.0.md` 记录「只增不改」，破坏性变更只能主版本 +1。
- 错误码顺序稳定（`SdkContract.errorCodes`），新增只追加到末尾。
