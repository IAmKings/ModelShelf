# 检查：故障注入

## 结果

| 项 | 结果 |
| --- | --- |
| A10 | 通过：`result=Failed code=INSUFFICIENT_SPACE`，`ready.json` 不存在；解除后 `network=66048` 完成 |
| A13 | 通过：`result=Failed code=CLEANUP_PENDING`，`delete.pending` 存在；`cleanup staging=1 deletions=1` 后包目录消失 |
| A59 | 通过：`pathFor result=NeedsSpace required=66048 available=0`；解除后 `Copied reused=false` |
| `./gradlew check` | BUILD SUCCESSFUL |
| 公开 API 基线 | 与基线完全一致（1648 行） |

## 附带修复

- `scripts/acceptance/ui.py`：长页面里原先只向下翻，位于上方的按钮（删包后再点下载）永远等不到；
  改为先回顶部、再单向向下扫。
- A13 断言原来找 `result=CLEANUP_PENDING`，实际夹具日志是 `result=Failed code=CLEANUP_PENDING`。

## 已知限制

- 注入点随 AAR 发布（但不属于公开 API），业务 App 无法引用 `internal` 包。
- `Faults` 是进程内全局状态，用例必须自行清零；本轮每个用例都在开头重新 start fixture。
