# 评审

- 仅动 `:app-manager` 的 `ManagerUi.kt`/`ModelShelfApp.kt` 与文档；SDK 契约不变。
- `DOWNLOAD_MIRRORS` 提取为常量，配置与界面同源，避免「界面写的和实际用的不一致」。
- 线路行只读 `routeHealth`，不写状态、不触发网络；重置是唯一动作且仅在有必要时出现。
- 未引入新依赖；未改 `ReleaseKiteConfig` 的语义。
