# 设计

- `ManagerUi`：Beta 行 `trailing = if (state.channel == BETA) "开" else "关"`，
  `onClick` 取反调用 `manager.setChannel(...)` 并 `controller.log("预发布通道 target=…")`；
  行本身外包 `if (state.betaChannelEnabled)`。
- `ModelShelfApp.onCreate()` 末尾调用 `defaultAutoCheckOff()`：
  prefs `modelshelf-update`，键 `auto-check-defaulted`；未写过则
  `ReleaseKite.manager.setAutoCheckEnabled(false)`，成功才置标记。
- 不伪造配置开关：ReleaseKite 0.2.0 没有 config 级 autoCheck 默认值，只能首启写一次 store。
