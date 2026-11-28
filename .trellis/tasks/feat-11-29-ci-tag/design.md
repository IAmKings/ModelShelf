# 设计

## 触发与权限

- `ci.yml`：`on: push`（分支）、`pull_request`、`workflow_dispatch`；`permissions: contents: read`。
- `release.yml`：`on: push: tags: ["v*"]` + `workflow_dispatch`；`permissions: contents: write`（发 Release 必需）。

## 构建环境

- `ubuntu-latest` + JDK 21（`actions/setup-java@v4`，temurin）。
- Android SDK：`platforms;android-37.1` + `build-tools;36.0.0`。Compose BOM 2026.11 起
  要求 compileSdk 37.1，回落 36 会直接失败，所以不降级。
- `gradle/actions/setup-gradle@v4` 提供依赖缓存。

## 签名

- CI 用 `scripts/gen_ci_keystore.sh` 生成一次性 PKCS12（`CN=ModelShelf CI Demo`），
  四个签名前缀共用一把钥匙，只用于让 APK 可安装，不代表发布身份。
- 本地内测仍用 `keystore.properties` 指向的测试钥匙；两者签名不同，APK 不能互相覆盖安装，
  这是有意的：避免 CI 产物被误当正式包。

## 打包

- `scripts/package_release.sh <tag> [--with-fixtures]`：从 tag 推导 `versionName`/`versionCode`，
  跑 `:core:jar`、`:sdk:assembleRelease`、`:app-manager:assembleRelease`，复制到 `dist/<tag>/`
  并生成 `SHA256SUMS`。CI 调它时传 `--with-fixtures=false`。
- Release 资产：`modelshelf-sdk-<ver>.aar`、`modelshelf-core-<ver>.jar`、
  `modelshelf-manager-<ver>.apk`、`SHA256SUMS`。

## 消费方要求

AAR 元数据要求 compileSdk 37；Kotlin 元数据 2.4.0，因此接入方必须用 Kotlin 2.4.x。
AGP 9 内置 Kotlin 默认 2.2.0，需在根 `buildscript` 里 `classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")`。
已在独立工程实测通过。

## 取舍

- 不引入第三方发布 Action（如 `softprops/action-gh-release`），用 `gh release create`，
  少一个供应链依赖，也方便本地复现。
- 不做平台回落：降级构建出来的 AAR 与本地验证过的不是同一份，宁可失败也不发劣化产物。
