# 检查：管理 App 的 pathFor 进度

| 项 | 结果 |
| --- | --- |
| A60 | 通过：首次 `Copied reused=false bytes=157290496`，二次 `reused=true`（150MB 包，838ms / 135ms） |
| `./gradlew check` | BUILD SUCCESSFUL |
| 公开 API 基线 | 与基线完全一致（1648 行） |

## 证据

`docs/acceptance/evidence/A60/`。

## 环境备注

- 管理 App 重装会丢持久授权，A60 先尝试 `grant_shared_to_manager`。
- mock 服务端未启动时 `取模型 index 失败`，属于环境问题，不是产品缺陷。
