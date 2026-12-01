# Feature Code Review

status: missing   # missing | passed | blocking

## Diff 范围
-

## 发现
| 级别 | 问题 | 文件 | 建议 |
|------|------|------|------|
| | | | |

## 验证证据
- `trellis-check`：
- 项目质量门（编译/测试/运行验证，按项目配置的规范文件（`.trellis/doc.json` 的 files；无配置时使用 root 默认目录））：

## 结论
- [ ] 通过（含 `trellis-check` 与任务要求的验证）
- [ ] 需修复后重审

## W2 评审（beta.4）

- 契约只增不改：`cleanup()`、`probes()`、`details()`、`progresses()`、`cache()`、`telemetry()/configureTelemetry()/clearTelemetry()`、`openModel(ref, requirements)`、`LegacySource`（改 sealed，登记为 beta.4 的契约变化）、`DiagnosticReport.taskStates/probe`。`verify_public_api.py` 基线从 94 行涨到 140 行，全部为新增或显式登记的变更。
- 刻意不做：SDK 内起 WorkManager（后台交给宿主 App 的前台服务）；兼容缓存默认开启（等真实模型测量）；遥测上传器（只留本地缓冲）。
- 已知取舍：`LegacySource` 从 data class 变 sealed interface 是源码级破坏变更；因尚未发布到外部，按 beta 内变更处理，已写入 `docs/api_contract_v0.1.0.md`。
