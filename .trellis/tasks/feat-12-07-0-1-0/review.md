# 审查：0.1.0 正式版

## 范围

`main` 到 `129fbbc`（含 `d57d466` 审计修复与后续回归脚本修复）。审查期不改版本号之外的产品行为。

## 结论

可以发。阻断项 0 个；记录项 5 个，均已在 `docs/audit_v0.1.0.md` 写明取舍。

## 逐项

| 维度 | 结论 | 证据 |
| --- | --- | --- |
| 构建 | 绿 | `clean check` 262 tasks；`:core:jar`/`:sdk:assembleRelease` 成功 |
| 单测 | 108/108 | `:core:test`，0 失败 |
| 契约 | 冻结 | `docs/api/public_api.txt` 1700 行；`verify_public_api.py` 与发布 AAR 一致 |
| 消费方 | 可编译 | `check_consumer.sh 0.1.0` → APK 1,675,021 字节；CI `consumer` job 绿 |
| 安全隐私 | 无阻断 | 无硬编码密钥；日志不含 URI/路径；明文仅夹具与回环；`Handle.close()` 幂等 |
| 错误处理 | 已修一处 | AUD-01 `verify()` 对损坏清单改报 `IO_ERROR`；其余 4 项接受并记录 |
| 并发资源 | 接受 | `ensure` 内 `Thread.sleep` 在 `Dispatchers.IO` 上，写入契约（AUD-02） |
| 文档 | 齐 | `audit_v0.1.0.md`、`release_checklist_v0.1.0.md`、`CHANGELOG.md`、`release_notes_v0.1.0.md` |
| 发布 | 可复现 | `package_release.sh v0.1.0` → `versionCode=1002`、签名 `cd1485c5…` |

## 本轮修掉的真缺陷（不止样式）

1. `TransferEngine` 对「比清单更长的暂存」直接判源失败；被杀进程的晚到写入会让另一个 App 的续传永久失败。改为丢弃重下（最多 2 次），A08 恢复。
2. `verify()` 把「清单存在但读不出」报成 `MODEL_MISSING`，会引导用户重新下载本可修复的包。改为 `IO_ERROR`。
3. 回归脚本用行号当「新日志」标记，`logcat -t 3000` 滚动后必然错位；改为毫秒时间戳。
4. 身份冲突用例把新 id 记进 App 偏好却没清，污染后续所有 `open`；`_restore_library_id` 现在一并清偏好。
5. 低版本覆盖安装用了卸载重装，丢掉 SAF 授权；改 `install -r -d` 保留授权。

## 有意不做

- 升级 targetSdk 35 → 37（AUD-03，0.2 再动）。
- 把 `Thread.sleep` 换成 `delay`（AUD-02，需要协程作用域，风险大于收益）。
- `:design` 的公开 API 基线（不进 AAR、不对外）。
