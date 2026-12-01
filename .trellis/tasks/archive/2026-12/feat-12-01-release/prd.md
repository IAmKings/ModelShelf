# PRD：稳定 release 签名钥匙

## 问题

`scripts/gen_ci_keystore.sh` 每次 CI 运行都新生成一次性钥匙（`CN=ModelShelf CI Demo`），导致：

1. Release APK 与用户本地 release 构建签名不同（本地 `6D80…`，CI `c6fe…`），应用内更新必然报
   「安装包无效或签名不一致」；
2. 两个相邻 Release 之间签名也不同，CI→CI 覆盖安装同样失败；
3. 用户只能卸载重装，`ReleaseKite` 的更新链路形同虚设。

## 目标

- 项目使用**一把稳定的 release 钥匙**（manager 与后续发布 APK 共用），私钥只在本地与
  GitHub Secrets，不入库。
- 本地 release 构建与 CI Release 资产签名一致；版本之间可覆盖安装。
- 保留「测试夹具各自不同签名」的验收前提（A20 需要四个不同签名），夹具继续用测试钥匙。
- CI 在没有配置 Secrets 时明确失败或告警，不再静默用一次性钥匙产出「永远装不上」的资产。

## 验收

- 本地 `:app-manager:assembleRelease` 与 CI Release 资产 `apksigner verify --print-certs` 的
  `SHA-256 digest` 相同。
- `scripts/gen_ci_keystore.sh` 不再被 release workflow 默认调用；缺 Secrets 时 release job 失败并提示。
- 文档写明钥匙托管位置、丢失后果（老用户无法覆盖升级）、以及如何轮换（换包名或让用户重装）。
