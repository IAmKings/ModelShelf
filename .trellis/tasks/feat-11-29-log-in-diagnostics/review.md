# Review：运行日志只在诊断页显示

- 只动 `ManagerUi.kt` 一处：把 `LogPanel(controller)` 从 `ManagerApp` 的公共尾部移进 `DiagnosePage` 末尾，
  诊断页本身在 `NativeScreen` 的滚动容器里，日志过长仍可滚动查看。
- 诊断页语义上就是排障入口，日志与 findings、报告路径放在一起，符合「同一类信息同一处」。
- 没有删除 `LogPanel` 组件本身，也没有改 `ManagerController.logs` 的容量与 logcat 行为，
  因此验收脚本与既有证据不受影响。
