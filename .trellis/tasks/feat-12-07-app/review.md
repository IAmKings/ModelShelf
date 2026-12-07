# 评审

- 只动 `ManagerController`（`locationKind`）与 `ManagerUi.StoragePage`，SDK/公开 API 未变，基线无需重冻。
- 文案区分「推荐共享目录」（产品主路径）与「私有目录」（兜底），不使用「默认目录」这种会让人以为无需授权的说法。
- A63 用真实撤销/选择器取消验证，不 mock。
