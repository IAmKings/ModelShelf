# CI 与发布

两条 GitHub Actions 流水线，都只依赖仓库自带的脚本，不额外保存构建密钥。

## `ci.yml`（push / PR / 手动）

1. JDK 21（temurin）+ Gradle 缓存；
2. 安装 Android SDK：`platforms;android-37.1` 与 `build-tools;36.0.0`。
   Compose BOM 2026.11 起要求 compileSdk 37.1，回落 36 会直接失败，因此不再做降级；
3. 删掉 `gradle.properties` 里 macOS 专用的 `org.gradle.java.home`；
4. `./gradlew check`（单测 + lint）；
5. `:sdk:assembleRelease` 后用 `scripts/verify_public_api.py` 校验公开 API 没有删改；
6. 构建管理 App 与夹具的 debug APK 作冒烟，产物上传为构建附件。

`compileSdk` 仍可通过属性覆盖，供本地在没有 37.1 平台时单独构建 `:sdk`：

```bash
./gradlew :sdk:assembleRelease -PmodelshelfCompileSdk=36 -PmodelshelfCompileSdkMinor=0
```

`:app-manager` 依赖 Compose BOM 2026.11，必须 37.1，不能这样降级。

## `release.yml`（tag `v*` 或手动指定 tag）

1. 检出该 tag；
2. 与 CI 相同的 JDK/SDK 准备；
3. `scripts/gen_ci_keystore.sh` 生成**一次性测试签名**（CN 明确标注 CI）；
4. `scripts/package_release.sh <tag>` 构建并打包到 `dist/<tag>/`：
   - `modelshelf-sdk-<ver>.aar`
   - `modelshelf-core-<ver>.jar`
   - `modelshelf-manager-<ver>.apk`（demo，可选）
   - `SHA256SUMS`
5. 用 `aapt2` 校验 `versionName` 等于 tag，用 `apksigner` 打印签名；
6. `gh release create`（已存在则 `upload --clobber` + 更新说明），优先用
   `docs/release_notes_v<ver>.md`，没有就生成一份通用说明。

夹具（alpha/beta/gamma）**不进发布资产**：它们依赖 ONNX Runtime，release 包约 127MB，
且只在真机验收里用。需要时本地跑 `scripts/package_release.sh <tag> --with-fixtures`。

## 本地复现

```bash
# 与 CI 相同的检查
./gradlew check && ./gradlew :sdk:assembleRelease
python3 scripts/verify_public_api.py

# 与 release 相同的打包（用本地四把测试钥匙，产物带真实测试签名）
bash scripts/package_release.sh v0.1.0-beta.6

# 复现 GitHub 上那份（一次性 CI 签名）
bash scripts/gen_ci_keystore.sh
bash scripts/package_release.sh v0.1.0-beta.6
```

## 已知边界

- **签名**：CI 每次构建都重新生成钥匙，产物签名与上一次不同，因此 demo APK
  不能覆盖安装正式包；正式内测包仍由本地四把钥匙签出（见 `docs/release_notes_*.md`）。
- **`run-as`**：release 构建不可 `run-as`，A33/A36/A38 的文件系统断言以 debug 证据为准。
- **Android SDK**：`compileSdk 37.1` 属于较新平台；runner 尚未提供时自动回落 36，
  两者都通过同一套 `check`。
- **模型资产**：`models/` 是本地生成的合成/真实模型，已 gitignore；CI 不需要它们，
  验收用例在真机上另行准备。

## 消费方要求（实测）

| 项 | 要求 | 说明 |
| --- | --- | --- |
| JDK | 21 | 与构建流水线一致 |
| compileSdk | 37.1 | Compose BOM 2026.11 与 AAR 元数据都要求 37.1 |
| Kotlin | 2.4.21 | SDK 元数据版本 2.4.0；AGP 9 默认 2.2.0 读不了 |
| AGP | 8.13+ 或 9.5.2 | 8.x 需显式 apply Kotlin 插件；9.x 走内置 Kotlin |
| 依赖 | `kotlinx-coroutines-android:1.11.0` | AAR 不带传递依赖 |

AGP 9 提 Kotlin 版本的写法（不用 apply 插件）：

```kotlin
buildscript { dependencies { classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21") } }
```

已在独立工程（`compileSdk 37.1` + AGP 9.5.2 + JDK 21）实测：引用 Release 里的
`modelshelf-sdk-*.aar` 与 `modelshelf-core-*.jar` 后 `assembleDebug` 通过，
`ModelLibrarySdk.open` / `LibraryOpen` / `TransferPolicy` 可直接调用。

## versionCode 规则

`versionCode = (major*10000 + minor*100 + patch) * 10 + 通道位`，通道位 `beta=0 / rc=1 / 正式=2`。
由 `scripts/package_release.sh` 计算，`-PmodelshelfVersionCode` 可覆盖（仅用于演练）。

示例：`0.1.0-beta.20` → 100，`0.1.0-rc.3` → 1001，`0.1.0` → 1002，`0.1.1-beta.1` → 1010。
这样正式版一定高于同号 beta，下一条 beta 也高于上一个正式版，升级链不倒退。
