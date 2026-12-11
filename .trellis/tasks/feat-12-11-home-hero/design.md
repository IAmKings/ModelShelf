# 设计

- `StoragePage` shared 分支：`Panel("共享模型库", 已就绪)` 内
  `NativeRow(displayName)` → `NativeDivider` → 数字块（`NativeFigure(size=56.dp)` + caption）→ `NativeDivider` → `NativeRow("查看模型列表", chevron)`。
- 数字块用 `Box(padding(horizontal = panelPad, vertical = 4.dp))`，不引入新组件。
- 删除 `Row { NativeStatTile(...) }` 整段与前置 `PanelGap()`。
