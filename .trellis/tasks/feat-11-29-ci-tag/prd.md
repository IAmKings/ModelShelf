# CI 与 tag 自动发布流水线

## 背景

仓库此前只有本地 `dist/` 打包脚本，发布靠人手执行；业务方要拿 SDK 必须先在本机构建。
需要「推 tag 即发布」，并让不拥有仓库账号的接入方也能直接下载 AAR 引用。

## 范围

- `.github/workflows/ci.yml`：push / PR 触发，跑 `./gradlew check`、公开 API 基线校验、debug APK 冒烟。
- `.github/workflows/release.yml`：`v*` tag 触发，生成一次性 CI 测试签名，打包 AAR / core jar /
  可选 demo APK，校验版本与签名后发布 GitHub Release，附 `SHA256SUMS`。
- `:core`/`:sdk` 增加 `maven-publish`，支持 `publishToMavenLocal`。
- `scripts/gen_ci_keystore.sh`、`scripts/package_release.sh` 把本地打包逻辑固化，CI 与本地共用。
- 文档：README 接入方式与 Kotlin 版本要求、`docs/ci_and_release.md`。

## 非目标

- 不发布夹具 APK（依赖 ONNX Runtime，约 127MB，且不属于接入面）。
- 不做 Maven Central / GitHub Packages 的正式坐标发布（业务方当前不需要仓库账号）。
- 不在 CI 跑真机 instrumented（GitHub 托管 runner 无设备）。

## 验收

- push 到 main 后 `ci` 工作流绿。
- 推 `v0.1.0-beta.7` 后 `release` 工作流绿，Release 页面有三件资产 + `SHA256SUMS`，逐条校验通过。
- 独立工程引用下载到的 AAR + core jar 后 `assembleDebug` 通过。
