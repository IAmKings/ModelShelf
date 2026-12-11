# 设计

- `NativeIcons` 增 `Check`（勾）、`Eye`（查看）、`Trash`（删除）三个自绘图标，风格与既有 1.5pt 圆头线一致。
- `ModelsPage` 顶部替换为 `ButtonGrid(listOf(...))`，`准备路径` 保留 `ActionRow`。
- 删除单选/详情仍走 `controller.selectedModel`，不改状态逻辑。
