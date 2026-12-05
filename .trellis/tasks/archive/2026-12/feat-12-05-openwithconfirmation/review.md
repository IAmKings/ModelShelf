# 评审：结构化身份确认

- 新增类型只含对外 ID（`take(8)` 打印），不暴露路径。
- `DIRECTORY_UNAVAILABLE` 语义收敛为「目录不可达」；管理 App 的 `hintFor` 文案无需再猜身份冲突。
- `openWithConfirmation` 最多两次重试，避免「忘了带标志 → 无限循环」。
- 旧 `open` 重载保留，纯新增。
- 测试：A61/A62；`check` 绿；基线 1700 行。
