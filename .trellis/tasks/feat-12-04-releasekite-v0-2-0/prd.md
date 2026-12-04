# PRD：升级 ReleaseKite 到 v0.2.0 并显式配置镜像

## 背景

ReleaseKite 0.2.0（2026-12-03）把 `downloadMirrors` 默认值从空列表改成三个大陆公共代理，
直连失败两次后按序回退，6 小时冷却；版本检查仍直连 `api.github.com`，完整性仍由
SHA-256 + 包名/versionCode/签名校验。API 无变化，只改默认值。

## 目标

1. `releaseKite` 升到 `v0.2.0`。
2. 在 `ModelShelfApp` 显式写 `downloadMirrors = UpdateDefaults.DEFAULT_DOWNLOAD_MIRRORS`——
   用代理是明确决定，不是继承默认值带来的隐式行为；将来 ReleaseKite 再改默认值不会悄悄改变我们。
3. 真机重跑 A40（发现新版本、下载、校验、到安装器），确认升级未破坏更新链路。
4. 发布 `v0.1.0-beta.16`，让用户拿到带 0.2.0 的包。

## 非目标

- 不改 `metadataAssetSuffix`（仍不启用灰度/`-update.json`）。
- 不改版本检查策略、不引入 token。
- 不调整代理名单（先跟随库的实测清单，后续按可用性单独评估）。

## 验收

| 项 | 判据 |
| --- | --- |
| 编译 | `:app-manager:assembleDebug/Release` 通过，`ReleaseKiteConfig` 校验不报错 |
| A40 | 同版本「已是最新」；低版本冷启动「发现新版本 0.1.0-beta.15」；下载到安装器（签名不一致属预期） |
| 门禁 | `./gradlew check` 绿；公开 API 1554 行不变（SDK 未动） |
| 发布 | `dist/v0.1.0-beta.16` 三件 + SUMS；tag 触发 Release 成功 |

## 风险

- 公共代理可用性波动：只作失败回退，直连优先；校验链不依赖代理。
- 代理可能改变下载字节：SHA-256 校验会拦截，失败切下一线路。
- 若公司网络策略禁止第三方代理，可一行改回 `emptyList()`；本任务写明该开关位置。
