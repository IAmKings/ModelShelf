# 设计

## 结构

`AboutPage`：品牌区 → `Panel(外观)` → `PanelGap()` → `UpdatePanel` → `PanelGap()` → `Panel(关于)`。
`UpdatePanel` 内部顺序：检查更新 / 自动检查 / 接收预发布 / 线路标题行 / N 条线路行 /（有记录时）重置。

## 数据

- `UpdateUiState.routeHealth: Map<String, RouteHealth>`（ReleaseKite 公共 API）。
- `RouteHealth.isCoolingDown / consecutiveFailures / lastLatencyMs / lastSuccessAt`。
- 线路顺序：`UpdateRouteSelector.DIRECT_ID` 在前，其余按 `ModelShelfApp.DOWNLOAD_MIRRORS` 顺序。
- 镜像标题只显示主机名（`https://ghfast.top/` → `镜像 · ghfast.top`），避免长 URL 撑破一行。

## 取舍

- 不做下拉：库没有 setter，假装可选只会误导；用「自动回退规则」副标题说明机制。
- 重置按需显示：无记录时重置无意义，隐藏比置灰更干净。
