# PRD：用故障注入补齐 A10/A13/A59 真机证据

## 背景

验收索引里长期有三条「代码路径存在、真机没证据」：低磁盘 `INSUFFICIENT_SPACE`（A10）、
删除期 I/O 失败 `CLEANUP_PENDING`（A13）、`pathFor` 的 `NeedsSpace`（A59）。它们都依赖
「设备恰好没空间」或「删除恰好失败」，靠人工制造不稳定。

## 目标

加一个**只在测试夹具里可用**的故障注入点，让三类故障可重复触发，并在真机上跑出证据。

## 约束

- 注入点不得进入公开 API 基线，也不得让业务 App 触达；放在 `com.modelshelf.sdk.internal`
  包内的 `Faults` 对象，`:testing` 直接调用。
- 不为测试改动业务分支：注入只影响「可用空间的计算」与「删除收尾的第一步」。
- 验收脚本对「注入」本身也要断言（`faults spaceShortfall=` / `faults deletionFailure=true`），
  避免像之前那样点了没生效却误判为产品行为。

## 验收

| 编号 | 判据 |
| --- | --- |
| A10 | 注入空间不足 → `ensure` 返回 `Failed code=INSUFFICIENT_SPACE` 且没有 `ready.json`；解除后同一命令完成 |
| A13 | 注入删除故障 → `Failed code=CLEANUP_PENDING` 且留下 `delete.pending`；`cleanup()` 一次完成删除，包目录消失 |
| A59 | 注入空间不足 → `pathFor` 返回 `NeedsSpace(required, available)`；解除后返回 `Copied` |

## 风险

`Faults` 是可变全局状态，必须在每个用例开始时清零；用例失败时要确保不会把「空间不足」带到下一个用例。
