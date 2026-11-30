# 评审：Auto 不静默降级

## 契约一致性

| 契约 | 结论 |
| --- | --- |
| PRD §2.2「Auto 恢复已保存授权；尚未选择时提示授权」 | 现在一致；此前实现静默回落私有目录，属偏差 |
| AGENTS「不做静默降级」 | 修复 |
| 错误码集合（15 个） | 未变，复用 `DIRECTORY_AUTH_REQUIRED` |
| 公开方法签名 / API 基线 | 未变，`verify_public_api.py` 一致 |
| `packageDigest` 算法 | 未触及 |

## 空指针与边界

- `persistedUriPermissions` 为空、只有读权限、只有别的 App 授权：都走 `AUTH_REQUIRED`，符合预期。
- `AppPrivate` 分支保持原样，是进入私有目录的唯一入口。

## 回归覆盖

A48 新增；A03/A04/A15 复跑通过（A04 首轮失败是 adb reverse 丢失导致 index 不可用，恢复后通过）。

## 有意不做

- 不提供 `openWithPicker(activity)`：把 ActivityResult 契约塞进 SDK 会把生命周期问题带进库。
- 不保留 `fellBackToPrivate` 标志：会继续允许「以为共享、其实私有」的运行。
