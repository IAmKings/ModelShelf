# ModelShelf v0.1.0-beta.7

这一版没有改 SDK 行为，只补发布通道：`v*` tag 现在会自动构建并发布 GitHub Release，
业务方可以直接下载 AAR 引用，不必先在本机构建。

## 新增

- `.github/workflows/ci.yml`：push / PR 跑 `check`、公开 API 基线校验、debug APK 冒烟。
- `.github/workflows/release.yml`：推 `v*` tag 自动打包并发布：
  - `modelshelf-sdk-<ver>.aar`（SDK）
  - `modelshelf-core-<ver>.jar`（SDK 的运行时依赖）
  - `modelshelf-manager-<ver>.apk`（demo，可选）
  - `SHA256SUMS`
- `:core` / `:sdk` 支持 `maven-publish`：`./gradlew :core:publishToMavenLocal :sdk:publishToMavenLocal`。
- `README.md` 与 `docs/ci_and_release.md`：接入方式与流水线说明。

## 接入方式

```kotlin
dependencies {
    implementation(files("libs/modelshelf-sdk-0.1.0-beta.7.aar"))
    implementation(files("libs/modelshelf-core-0.1.0-beta.7.jar"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
}
```

公开 API 与 beta.6 完全一致（基线 140 行，`scripts/verify_public_api.py` 通过）。

## 产物

本次由 GitHub Actions 在 Ubuntu + JDK 21 上构建，APK 使用**一次性 CI 测试签名**
（CN 标注 `ModelShelf CI Demo`），不能覆盖安装本地测试钥匙签出的内测包；
SDK 的 AAR 与 core jar 不受签名影响。

| 文件 | SHA-256 |
| --- | --- |
| 见 Release 资产 `SHA256SUMS` | — |

## 已知限制

沿用 beta.6：release 构建不可 `run-as`，因此 A33/A36/A38 的文件系统断言以 debug 证据为准；
夹具不随发布资产分发（依赖 ONNX Runtime，release 包约 127MB）。
