# 设计

## 线路折叠

- `routesExpanded` 用 `rememberSaveable`，切页/重建保留。
- `preferredId`：`routes.firstOrNull { health[it]?.lastSuccessAt > 0 && !isCoolingDown }`，
  回落 `UpdateRouteSelector.DIRECT_ID`；摘要文案 `preferredLabel + " · " + routeStatus`。
- 展开态才渲染明细；重置按钮要求 `routesExpanded && health.isNotEmpty()`。

## 按钮

- `NativePanelButton(text, icon, …)`：`Row(spacedBy(7.dp))` + 17dp `Icon(tint = ink2)` + 文本。
- `ButtonGrid` 设 `padding(horizontal = panelPad, vertical = 6.dp)`；两列 `weight(1f)` 不变。
- 新增 `NativeIcons.Folder/Refresh/Lock/Undo`，1.5pt 描边、24×24、与现有图标同风格。

## 取舍

- 不做下拉选择线路（库无 setter）；折叠展开是只读诊断，与能力一致。
- 图标只加在首屏动作上，其余按钮保持纯文字，避免满屏图标噪音。
