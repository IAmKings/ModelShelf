# 设计

## 数据与状态

- `ManagerController` 新增 `recommendDismissed`（prefs `modelshelf-manager/recommend-dismissed`，默认 false）与 `showRecommendation = grantCount == 0 && !recommendDismissed`。
- `revokeShare()` 现在同时重置 `grantCount = 0`、`locationKind = null`——此前只清库与状态，导致首屏仍按旧 kind 渲染。

## 组件

- `design/NativePanelButton(text, onClick, modifier, enabled)`：面板内按钮需要 well 底与细边，白色面板上的玻璃胶囊几乎不可见。
- `ManagerUi.ButtonGrid(items)`：两列、8dp 间距、末行单按钮用 Spacer 补齐。

## 取舍

- 推荐卡片保留（新用户需要指引），但可关闭；不自动弹窗、不重复打扰。
- 「已知库根」「模型包/存储位置」统计保留，不合并——前者是列表，后者是可点击入口。
