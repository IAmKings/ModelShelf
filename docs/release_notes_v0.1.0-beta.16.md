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
| `modelshelf-core-0.1.0-beta.16.jar` | 213,207 |
| `modelshelf-manager-0.1.0-beta.16.apk` | 2,027,491 |
| `modelshelf-sdk-0.1.0-beta.16.aar` | 189,838 |

发布资产哈希（`dist/` 已按 Release 同步）：

```
bf8ecdb560f219f73b361c796924bf8770d68cf50ad0e49e530cba34241dd134  core
fe896865edba74a56736ab7a1064f3873ac397e424fc6d155aa5450c97364624  manager
eb3342840db357caea172e438626724147b9b90018b740355e7182cad15319a9  sdk
```

## 升级须知

## 从 `beta.13` 及更早版本迁移（必读）

只有装过 **`v0.1.0-beta.13` 或更早** 的才会遇到。原因：那一批 CI 发布每次都用一次性签名，
与本版的项目签名不同，Android 会拒绝覆盖安装。

```bash
# 1) 卸载旧包（会清掉管理 App 自己的设置，不影响共享目录里的模型）
adb uninstall com.modelshelf.manager
# 2) 安装本页附件
adb install modelshelf-manager-0.1.0-beta.16.apk
```

3. 打开 App，重新点「选择共享目录」授权一次。**模型实体还在原目录，不会重新下载**；
   主题、库根记录、服务端地址与自动更新偏好需要重设。

`v0.1.0-beta.14` / `v0.1.0-beta.15` 的用户可以直接覆盖安装，无此限制；`beta.14` 起所有版本
共用同一把项目签名钥匙，后续版本可一直覆盖升级。


- `beta.13` 及更早的 manager 用的是旧签名，必须先 `adb uninstall com.modelshelf.manager` 再装本版；
  `beta.14` 起已使用项目专用签名，可直接覆盖安装。
- 更新检查走 `api.github.com`，中国大陆网络可能超时；下载会按上面的镜像列表回退。

## 验证

- `./gradlew check` 通过；公开 API 与基线（1554 行）完全一致。
- A40 真机通过（详见 `docs/acceptance/evidence/A40/`）；A02/A22/A35 在 beta.15 上已回归通过，
  本版只改更新依赖与验收脚本，SDK 行为无变化。
