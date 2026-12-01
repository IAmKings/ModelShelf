# Release 签名与钥匙管理

## 结论

- 正式 Release 只用**一把**稳定钥匙：`scripts/keys/release.jks`（别名 `modelshelf`，
  证书 SHA-256 `CD:14:85:C5:…:1F:D4`）。
- 本地 `keystore.properties` 的 `manager.*` 指向它；CI 从 GitHub Secrets 注入同一把。
- 夹具（alpha/beta/gamma）继续用各自的测试钥匙，保证 A20「四个不同签名」仍可验。
- 私钥与口令**不入库**：`scripts/keys/`、`keystore.properties` 都在 `.gitignore`。

## 为什么不能再一次性签名

`gen_ci_keystore.sh` 每次运行都新生成钥匙，导致：

1. 本地安装包与 Release 资产签名不同 → 应用内更新报「签名不一致」；
2. 相邻两个 Release 之间也不同 → 覆盖安装失败，只能卸载重装。

## GitHub Secrets（release workflow 必需）

| Secret | 内容 |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | `base64 -i scripts/keys/release.jks \| tr -d '\n'` |
| `ANDROID_KEYSTORE_PASSWORD` | keystore 口令（`scripts/keys/release.env`） |
| `ANDROID_KEY_ALIAS` | `modelshelf` |
| `ANDROID_KEY_PASSWORD` | 通常与 keystore 口令相同 |

缺任意一个，release job 直接失败并给出这段提示，不再产出装不上的资产。

## 本地重建

```bash
source scripts/keys/release.env
./gradlew :app-manager:assembleRelease
~/Library/Android/sdk/build-tools/36.0.0/apksigner verify --print-certs \
  app-manager/build/outputs/apk/release/app-manager-release.apk | grep 'SHA-256'
```

应与上文的 `CD:14:85:C5:…` 一致；不一致说明用错了钥匙。

## 丢失与轮换

- 钥匙或口令丢失 = 老用户**无法覆盖升级**，只能卸载重装；`release.jks` 必须离线备份。
- 轮换同理：换钥匙后必须发一个「卸载重装」说明，或改 `applicationId` 另起新包。
- 不要为了让 CI 通过而临时换钥匙——签名一旦变更，更新链就断了。
