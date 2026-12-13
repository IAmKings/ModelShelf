# ModelShelf

共享模型库：把大模型下载一次，放到用户授权的共享目录里，让多个不同签名的 Android App
读同一份实体。需求与验收口径见 [PRD](docs/Android_Shared_Model_Library_PRD_v1.0.md)，
当前交付为 `v0.1.4`。

[![ci](https://github.com/IAmKings/ModelShelf/actions/workflows/ci.yml/badge.svg)](https://github.com/IAmKings/ModelShelf/actions/workflows/ci.yml)

## 组成

| 模块 | 产物 | 说明 |
| --- | --- | --- |
| `:core` | `modelshelf-core-<ver>.jar` | 纯 Kotlin/JVM：内容标识、状态与错误模型、协议常量 |
| `:sdk` | `modelshelf-sdk-<ver>.aar` | Android 库：SAF 目录、续传下载、并发协调、只读加载、缓存与诊断 |
| `:app-manager` | `modelshelf-manager-<ver>.apk` | 集中管理 App（demo，可选）：配置目录、下载/校验/删除、诊断 |
| `:fixtures:{alpha,beta,gamma}` | 三个独立签名 APK | 验收夹具，不随发布资产分发 |
| `:testing` | — | 合成模型与验收辅助，不进入发布依赖图 |

## 业务 App 接入 SDK

同一个版本号的 `modelshelf-sdk-*.aar` 与 `modelshelf-core-*.jar` 必须成对使用；
它们都作为 GitHub Release 资产发布，SHA-256 在 `SHA256SUMS` 里。

### 方式一：直接引用 Release 里的 AAR（不需要仓库账号）

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(files("libs/modelshelf-sdk-0.1.4.aar"))
    implementation(files("libs/modelshelf-core-0.1.4.jar"))
    // SDK 的协程依赖需要业务侧显式声明（AAR 不带传递依赖）
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
}
```

```kotlin
val open = ModelLibrarySdk.open(context)          // 或 StorageSelection.SharedTree(uri)
when (open) {
    is LibraryOpen.Ready -> open.library.ensure(ref, source, TransferPolicy()) { result -> }
    is LibraryOpen.Rejected -> Log.w(TAG, "库不可用：${open.error.code}")
    is LibraryOpen.RequiresConfirmation -> showDirectoryConfirm(open.foreignEntries)
}
```

### 方式二：发布到本机 Maven 仓库

```bash
./gradlew :core:publishToMavenLocal :sdk:publishToMavenLocal -PmodelshelfVersionName=0.1.4
```

```kotlin
repositories { mavenLocal() }
dependencies { implementation("com.modelshelf:modelshelf-sdk:0.1.4") }
```

> **Kotlin 版本要求**：SDK 用 Kotlin 2.4.21 编译，class 元数据版本 2.4.0。
> AGP 9 的内置 Kotlin 默认是 2.2.0，直接引用会报
> `Module was compiled with an incompatible version of Kotlin`。在根 `build.gradle.kts` 里把
> Kotlin 插件版本提上去即可（实测 AGP 9.5.2 + compileSdk 37.1 + JDK 21 构建通过）：
>
> ```kotlin
> // 根 build.gradle.kts，不需要 apply 到模块
> buildscript {
>     repositories { google(); mavenCentral() }
>     dependencies { classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21") }
> }
> ```
>
> 若接入方仍在 AGP 8.x，直接 apply `org.jetbrains.kotlin.android` 2.4.21 即可，无需上面这段。

公开 API 只在补丁版本里新增、不改签名，基线见 [docs/api/public_api.txt](docs/api/public_api.txt)，
接入方可以用 `python3 scripts/verify_public_api.py --aar <aar>` 自查。

## 构建与验收

```bash
./gradlew check                                   # 单测 + lint
./gradlew :sdk:assembleRelease                    # AAR
./gradlew :app-manager:assembleRelease            # 管理 App
./gradlew :sdk:connectedDebugAndroidTest          # 真机 instrumented
python3 scripts/verify_public_api.py              # 公开 API 与基线比对
```

验收证据在 `docs/acceptance/`（A01–A20、A22–A38），逐条含执行命令、日志与已知限制。


## 存储与拷贝：谁占空间、谁复制

| 场景 | 模型存在哪 | 额外占几份 |
| --- | --- | --- |
| 共享库（SAF 授权 / 全盘路径） | 用户目录 `Documents/ModelLibrary` | 1 份，多个 App 共用同一份 |
| 私有库（`AppPrivate`） | 本 App `filesDir/ModelLibrary` | 每个 App 各 1 份 |
| 直接读 fd / 流 | 不复制 | 0 份 |
| 引擎只吃路径 → `cache()`（默认关） | 本 App `files/model-cache` | 1 份额外，>64MiB 才开、TTL 7 天、LRU 淘汰 |
| `pathFor()` 按需子集 | 同上 | 1 份额外，有上限 |
| `migrateToShared()` / `migratePrivate()`（显式） | 搬到共享目录，成功后删私有副本 | 迁移完成后 1 份 |
| `open(SharedTree)` 成功后的后台迁移 | 同上；每次 open 都会尝试，已迁移的包跳过 | 迁移完成后 1 份 |

三条边界：

1. **卸载 App 会删掉它的私有库和缓存，不会动共享目录。**
2. **SDK 不会为了省空间去删别的 App 的东西**，只淘汰自己的缓存。
3. **迁移 = 显式动作 + 一次自动兜底**：`upgradeOffer()` 只评估（不写、不弹窗、不申请权限）；
   `migrateToShared()` / `migratePrivate()` 真正搬。
   **每次 `open(SharedTree)` 成功后，SDK 都会在后台尝试对本 App 私有库执行 `migratePrivate()`**
   （已迁移的包会跳过）：
   默认 `deleteSourceAfterImport=true`，导入成功后删除私有副本；失败只记日志，不影响「库可用」。
   当前版本没有参数可以关掉这次自动迁移。

   因此**不要长期缓存私有库的绝对路径**：切到共享库（或首次拿到共享授权）后重新 `ensure()` /
   `pathFor()` 再取路径；升级 SDK 后做一次冷启动验证。A64 的验收记录已经把这次自动迁移列为预期行为。

## 仓库体积

构建产物与测试模型都不入库；需要腾空间时跑：

```bash
scripts/clean_intermediate.sh   # 删 build/、models/、.gradle/，保留 dist 与验收证据
python3 scripts/gen_models.py && python3 scripts/gen_real_models.py   # 几秒重建模型
```

## 发布

> **从 `beta.13` 及更早版本升级**：那一批包用一次性签名，装 `beta.18` 前需先
> `adb uninstall com.modelshelf.manager` 再装；共享目录里的模型不会丢，重新授权即可。
> `beta.14` 起共用项目签名，可直接覆盖。细节见
> [docs/release_notes_v0.1.0.md](docs/release_notes_v0.1.0.md)。


推 `v*` tag 即触发 [release workflow](.github/workflows/release.yml)：构建 AAR、core jar
与 demo APK，生成 `SHA256SUMS`，发布到 GitHub Release。细节见
[docs/ci_and_release.md](docs/ci_and_release.md)。

## 文档

- [PRD v1.0](docs/Android_Shared_Model_Library_PRD_v1.0.md)
- [SDK 公开 API 契约](docs/api_contract_v0.1.0.md)
- [验收索引](docs/acceptance/README.md)
- [PRD 完成情况](docs/prd_completion_v0.1.0-beta.20.md)
- [开工输入清单](docs/inputs_request_v0.1.0.md)（§9.1 五项，外部输入待业务方给齐）

- [更新与外观](docs/update_and_theme.md)：应用内更新（ReleaseKite）与 Light/Dark/跟随系统。

- [接入指南](docs/integration_guide.md)：一页讲清依赖、目录授权、ensure 与读 FD。
- [兼容矩阵](docs/compat_matrix.md)：AGP/Kotlin/compileSdk/JDK 版本要求与已知坑。
- [安全评审材料包](docs/security_review_package.md)：签名、数据落点、校验链与不做什么。
- [接入示例](samples/consumer/)：只引用发布坐标的最小工程，`scripts/check_consumer.sh` 一条命令构建。
- [品牌标志](docs/brand.md)：图标源文件、颜色与使用规则。

## 签名

正式包用项目专用钥匙，托管与轮换见 [docs/release_signing.md](docs/release_signing.md)。

## 许可

- 本项目以 **MIT** 发布，版权归 `IAmKings`：见 [LICENSE](LICENSE)。
- 第三方组件与资产许可见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
- 测试模型（`models/`）与验收用的真实模型不入库、不随发布资产分发。
