# 检查：稳定 release 签名

## 证据

- 本地 `:app-manager:assembleRelease` → `apksigner verify --print-certs`：
  `Signer #1 SHA-256 digest: cd1485c5af451ba4708b928e597fcb2640542f2cb8b115eabd66b53275fe1fd4`
- GitHub Release `v0.1.0-beta.14` 资产 `modelshelf-manager-0.1.0-beta.14.apk` 下载后同命令：
  同一个 `cd1485c5…1fd4`，与本地一致。
- release run `14f61bc` success，资产 core 208,957 / manager 2,027,491 / sdk 185,731 / SUMS 302；
  `dist/v0.1.0-beta.14` 用 `shasum -c` 三条 OK。
- `./gradlew :app-manager:assembleRelease` 绿；公开 API 未变（本轮只改签名与 CI）。

## 配置

- `scripts/keys/release.jks`（gitignore）+ `scripts/keys/release.env`；GitHub Secrets
  `ANDROID_KEYSTORE_BASE64/PASSWORD`、`ANDROID_KEY_ALIAS/PASSWORD` 已设置。
- `release.yml` 缺 Secrets 时 `::error::` 失败；`gen_ci_keystore.sh` 仅本地/PR 用途。

## 已知限制

- beta.13 及更早的包无法覆盖安装，需要一次性卸载重装（已写入发布说明）。
- 钥匙丢失 = 老用户无法覆盖升级，必须离线备份。
