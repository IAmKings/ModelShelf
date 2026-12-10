# 设计

- `StoragePage` 增 `onOpenModels`、`onShowSharing` 两个回调，由 `ManagerApp` 持有 `showSharing` 状态。
- `Panel` 增可选 `headerAction`（放在 `content` 之前，避免破坏既有 trailing lambda 调用），
  `InfoDot` 用 `well` 底 + `rimTop` 描边 + 琥珀 `!`。
- `SharingDialog` 用 `Dialog(onDismissRequest)` + `GlassPanel`，内容四段，关闭按钮复用 `PrimaryAction`。
- 不做教程引导、不写 prefs：说明是一次性阅读，关闭即结束。
