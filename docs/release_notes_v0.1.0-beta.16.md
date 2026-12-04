# ModelShelf v0.1.0-beta.16

**日期**：2026-12-04　**对应提交**：待补（见 tag `v0.1.0-beta.16`）

此前版本：`v0.1.0-beta.15`（已被本版取代）

## 本版变化

1. **应用内更新升级到 ReleaseKite 0.2.0**：`releasekite-compose:v0.2.0`。
2. **显式声明下载镜像**：`ReleaseKiteConfig.downloadMirrors = UpdateDefaults.DEFAULT_DOWNLOAD_MIRRORS`
   （`ghfast.top` / `gh-proxy.com` / `ghproxy.net`），直连失败两次后按序回退。
   这是 0.2.0 的默认值，我们在代码里写死，避免被上游默认值或第三方代理悄悄改成空列表。
3. 验收脚本 A40 适配 MIUI：期望版本改从 `SdkContract.SDK_VERSION` 读取；重装后用
   `appops set … REQUEST_INSTALL_PACKAGES allow` 恢复安装权限；识别 MIUI 的「危险确认」与
   「应用包管理组件」选择器。A40 真机通过（`0.1.0-beta.6 → 0.1.0-beta.15` 的更新弹窗与下载链路）。

## 产物（`dist/v0.1.0-beta.16/`，下载后请 `shasum -a 256 -c SHA256SUMS`）

| 文件 | 字节 |
| --- | --- |
| `modelshelf-core-0.1.0-beta.16.jar` | 208,970 左右 |
| `modelshelf-manager-0.1.0-beta.16.apk` | 2,027,491 左右 |
| `modelshelf-sdk-0.1.0-beta.16.aar` | 189,857 左右 |

本地构建哈希（CI 重签后 manager 会不同，以 Release 为准）：

```
fbd88103cd6d7140d49c2fa4ebee0f487b44b68e09e26059b77dbbbd35efc5d7  core
2dc832bc4b7166796049e12281a2d9bb33f3da0f8caa97d054f57184a31fd77f  manager
eb3342840db357caea172e438626724147b9b90018b740355e7182cad15319a9  sdk
```

## 升级须知

- `beta.13` 及更早的 manager 用的是旧签名，必须先 `adb uninstall com.modelshelf.manager` 再装本版；
  `beta.14` 起已使用项目专用签名，可直接覆盖安装。
- 更新检查走 `api.github.com`，中国大陆网络可能超时；下载会按上面的镜像列表回退。

## 验证

- `./gradlew check` 通过；公开 API 与基线（1554 行）完全一致。
- A40 真机通过（详见 `docs/acceptance/evidence/A40/`）；A02/A22/A35 在 beta.15 上已回归通过，
  本版只改更新依赖与验收脚本，SDK 行为无变化。
