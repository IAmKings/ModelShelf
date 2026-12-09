# 检查

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | 绿 |
| 面板拆分 | 外观 / 更新 / 关于 三个独立面板（截图 `about-update.png`） |
| 线路列表 | 直连 + ghfast.top / gh-proxy.com / ghproxy.net 四行，显示「尚未使用」 |
| 重置按钮 | 无记录时不出现；代码路径仅在 `routeHealth` 非空时渲染 |
| 文档 | `docs/update_and_theme.md` 增「更新线路（0.1.4 起）」 |
| A40 回归 | 检查更新 phase 正常（手动触发 `UpToDate`） |
