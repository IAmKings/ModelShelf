# v0.1.0 发布检查清单

打 tag 前逐项确认；任一项未通过就不发。证据目录：`docs/acceptance/evidence/`、本文件末尾的「演练记录」。

## 1. 代码与门禁

- [x] `./gradlew clean check` 通过（262 tasks，108 单测 0 失败）
- [x] `./scripts/verify_public_api.py` 与 `docs/api/public_api.txt` 一致（1700 行）
- [x] `./scripts/check_consumer.sh <版本>` 通过（独立 Gradle 工程可编译）
- [x] 无 `TODO/FIXME`、无硬编码密钥、无日志泄露（见 `docs/audit_v0.1.0.md`）
- [x] lint 0 error

## 2. 验收证据

- [x] A01–A20、A22–A62 全部有 `result.json`；本轮审计不重复跑设备用例，引用 `v0.1.0-beta.20` 的证据
- [x] 已知限制已列在 `docs/acceptance/README.md`（29 条）
- [x] `docs/prd_completion_v0.1.0-beta.20.md` 口径与代码一致

## 3. 版本与签名

- [x] versionName = `0.1.0`，versionCode 规则：`base*10 + 通道位`（beta=0 / rc=1 / 正式=2），0.1.0 → **1002**
- [x] manager 签名 `cd1485c5af451ba4708b928e597fcb2640542f2cb8b115eabd66b53275fe1fd4`（与 beta.14+ 一致，可覆盖安装）
- [x] 三个夹具不随 Release 资产分发（`release.yml` 有守卫）

## 4. 文档

- [x] `CHANGELOG.md` 含 0.1.0 段
- [x] `docs/release_notes_v0.1.0.md`
- [x] README 的版本、下载、接入入口更新
- [x] `docs/integration_guide.md`、`docs/compat_matrix.md`、`docs/api_contract_v0.1.0.md` 与代码一致
- [x] `docs/ci_and_release.md` 写入新的 versionCode 规则

## 5. 发布动作

- [ ] `git tag -a v0.1.0` 并推送；确认 release 工作流成功
- [ ] 核对 Release 四条资产（core jar / sdk aar / manager apk / SHA256SUMS）无夹具
- [ ] `gh release download --clobber` 同步 `dist/v0.1.0/`，`shasum -a 256 -c` 通过
- [ ] 发布说明哈希改为 CI 值，回填 README / journal
- [ ] 通知内测接入方（`docs/invitation_v0.1.0.md`）

## 演练记录（2026-12-07）

```
$ ./scripts/package_release.sh v0.1.0-rc.3
== 打包 v0.1.0-rc.3（versionName=0.1.0-rc.3 versionCode=1001） ==
dist/v0.1.0-rc.3/
  modelshelf-core-0.1.0-rc.3.jar     218K
  modelshelf-manager-0.1.0-rc.3.apk  1.5M
  modelshelf-sdk-0.1.0-rc.3.aar      204K
  SHA256SUMS
aapt2: versionCode='1001' versionName='0.1.0-rc.3'
apksigner: SHA-256 digest cd1485c5af451ba4708b928e597fcb2640542f2cb8b115eabd66b53275fe1fd4
```

正式版把 rc 换成无后缀 tag 即可，versionCode 会自动变为 1002。
