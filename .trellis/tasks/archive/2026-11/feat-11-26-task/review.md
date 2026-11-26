# 评审：传输指数退避与暂停恢复

## 契约一致性

| 契约 | 实现 | 结论 |
| --- | --- | --- |
| `TransferPolicy` 可配退避 | 新增 `retry: RetryPolicy`，默认曲线；老调用方无需改动 | ✅ |
| `ensure` 可暂停 | 新增可选参数 `control: TransferControl?`；传 null 行为不变 | ✅ |
| 暂停结果可判定 | `EnsureResult.Paused(ref, bytesWritten, totalBytes)` | ✅ |
| 暂停内容可验证 | 暂停时写检查点，`ready.json` 未出现，`staging/<digest>` 保留 | ✅ A23 |
| 失败退避 | 仅对 `retryable` 错误退避，`allowsAttempt` 控制上限 | ✅ |
| 数据正确性 | 文件级 SHA-256、内容标识、ready 最后写全未改动 | ✅ |

## 本次评审中修掉的缺陷

1. **坏 206 被退避重试掩盖**（`HttpSourceClient`）：`Content-Range 起点不符` 原先沿用 `TRANSFER_FAILED` 的默认可重试，
   重试时引擎又因「磁盘比检查点靠前」重置到 0，服务器随后回 200 全量，A09 由「必须失败」变成「悄悄成功」。
   改为显式 `retryable = false`，协议违规不再重试，检查点保留。
2. **夹具「继续」不重启传输**：`resume()` 只清控制位，已返回的 `ensure` 不会自己醒来；补充重新调用 `ensure`（A23 首轮即栽在此）。
3. **A14 假失败**：`launch()` 对已在后台的 App 只提任务到前台，不再打 `open` 日志；改 `start_fixture` 并断言包名包含在前台窗口里。
4. **A09 用例超时**：退避把失败路径拉长，逐步收紧到「只验证结论、不验证时长」，脚本超时放宽。

## 有意不做

- **抖动（jitter）**：单机验收要可复现曲线；同包单锁已抑制惊群。
- **暂停状态持久化**：暂停是当下意愿，不是库状态；进程死亡后靠检查点续传（A08 覆盖）。
- **后台传输**：`user-initiated data transfer` 需要另一套权限与生命周期，单独立项。

## 回归面

`A07`（并发单传输）、`A08`（跨进程续传）、`A09`（四种服务端故障）、`A12`（持句柄删除）、`A14`（进程死亡释放锁）、`A23`（暂停/续传）
全部通过；`./gradlew check` 绿。
