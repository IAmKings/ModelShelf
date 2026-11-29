# Check：运行日志只在诊断页显示

| 项 | 结果 |
| --- | --- |
| L1 存储页 | `uiautomator dump` 后 `运行日志` 出现次数 **0** |
| L2 诊断页 | 切到诊断页后出现次数 **1**（截图 `docs/design/shots/log-diagnose.png`，存储页 `log-storage.png`） |
| L3 门禁 | `./gradlew check` EXIT=0；logcat 仍输出 `theme mode=…`、`open rejected …` 等 MANAGER 行 |
