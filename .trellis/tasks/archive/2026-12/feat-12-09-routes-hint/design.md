# 设计

- `ManagerUi.routeStatus(health)` 的 `null` 与兜底分支统一为「首次下载后显示」。
- 展开块首行插 `PanelNote("线路健康只在下载更新包时记录；版本检查始终直连 GitHub。")`。
- 文案与说明都写在 `:app-manager`，不涉及 ReleaseKite 与 SDK。
