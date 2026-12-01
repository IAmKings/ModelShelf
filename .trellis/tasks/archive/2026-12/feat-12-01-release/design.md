# 设计：稳定 release 钥匙

## 钥匙

- `scripts/keys/release.jks`（gitignore），别名 `modelshelf`，RSA 2048 / 10000 天，
  `dname "CN=ModelShelf Release, OU=Android, O=IAmKings, C=CN"`。
- 口令随机生成，写入 `scripts/keys/release.env`（gitignore）与根 `keystore.properties`（gitignore）。
- 备份：`docs/release_signing.md` 只写「怎么取回/轮换」，不写口令；备份由持有者自行保管。

## 构建接线

- `keystore.properties` 里 `manager.storeFile=scripts/keys/release.jks`，其余三个夹具保持
  `fixtureAlpha/Beta/Gamma` 各自的测试钥匙（A20 仍要四个不同签名）。
- Gradle 侧已支持按前缀读，无需改 DSL。

## CI

- `.github/workflows/release.yml`：
  1. 若 `ANDROID_KEYSTORE_BASE64` 存在 → 解码到 `scripts/keys/release.jks`，按 secrets 写
     `keystore.properties` 的 manager 段（夹具段照旧用测试钥匙，但 release 资产不含夹具）。
  2. 否则 `::error::` 并失败，错误信息指向 `docs/release_signing.md`。
- `scripts/gen_ci_keystore.sh` 仅用于 PR/调试，不再被 release 引用；文件头注释改掉「每次重新生成」。

## 一次性迁移

- beta.14 起用稳定钥匙签名；当前装机（本地测试钥匙或 CI 一次性钥匙）无法覆盖，需一次性卸载重装。
- `docs/release_signing.md` 写清这一步，并在 Release 说明里提示。
