# 检查：MIUI 说明与 beta.15

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | 绿 |
| `verify_public_api.py` | 与基线完全一致（1554 行） |
| `aapt2 dump badging` | `versionCode=100 versionName=0.1.0-beta.15` |
| `dist/v0.1.0-beta.15` | 三件 + SUMS，`shasum -c` 三条 OK |
| Release 工作流 | success；资产 core 213,208 / manager 2,027,491 / sdk 189,840 / SUMS 302，无夹具 |
| 文档 | `docs/all_files_permission.md` 含命令、读回值、手动步骤、覆盖表 |
