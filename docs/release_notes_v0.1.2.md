# ModelShelf v0.1.2

> 契约只增不改；从 0.1.1 覆盖安装即可，无需迁移数据。

## 新增

- **默认共享位置公开常量** `com.modelshelf.core.DefaultLocation`：
  `RELATIVE_DIR = "Documents/ModelLibrary"`、`treeUri(volume = "primary")`、
  `filePath(volume = "primary")`、`describe(volume)`。接入方不再自己拼
  `content://…/tree/primary%3ADocuments%2FModelLibrary`。
- **按路径打开入口** `ModelLibrarySdk.openSharedAtDefaultPath(context, volume, confirmForeign)`：
  仅在 Android 11+ 且已获 `MANAGE_EXTERNAL_STORAGE` 时可用，返回与 SAF 一致的库布局
  （`kind = SHARED_TREE`，显示名 `Documents/ModelLibrary (全盘权限)`）。无权限时返回
  `Rejected(UNSUPPORTED, UNSUPPORTED_STORAGE)`，**不会**静默回落私有库。

## 修复

- `scripts/package_release.sh` 的 core jar 选择：此前用 `ls | head -1`，会拿到历史版本
  （本次曾选中 `core-0.1.0-beta.20.jar`）。改为精确取 `core-<版本>.jar`，找不到即失败。
  已核对 0.1.0 / 0.1.1 的 jar 内 `SDK_VERSION` 与版本一致。

## 产物

| 文件 | 字节 |
| --- | --- |
| `modelshelf-core-0.1.2.jar` | 233,005（`22dd58d5…`） |
| `modelshelf-manager-0.1.2.apk` | 1,621,235（`fdcf526d…`） |
| `modelshelf-sdk-0.1.2.aar` | 221,319（`68b087b4…`） |

`SHA256SUMS` 随附；`versionCode = 1022`、`versionName = 0.1.2`，签名证书 SHA-256
`cd1485c5af451ba4708b928e597fcb2640542f2cb8b115eabd66b53275fe1fd4`。

## 验收

- A67（无全盘权限时明确拒绝）与 A68（常量自洽）通过，证据在 `docs/acceptance/evidence/A67|A68/`。
- 新增 `DefaultLocationTest` 4 例；`./gradlew check` 绿；公开 API 基线 1809 行一致。

## 已知限制

- 全盘权限是逐 App 授权、卸载重置、Play 有审查；本机 MIUI 拒绝 shell 授予
  `MANAGE_EXTERNAL_STORAGE`，只验了拒绝分支（见 `docs/all_files_permission.md`）。
- `volume` 默认 `primary`；SD 卡/工作资料必须显式传，SDK 不猜。
- `Documents/ModelLibrary` 被改名或删除时按路径打开返回 `DIRECTORY_UNAVAILABLE`，不替你建目录。
