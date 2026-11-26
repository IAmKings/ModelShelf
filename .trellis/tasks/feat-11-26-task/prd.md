# 传输指数退避与暂停恢复

## 背景

现有传输层只有「最多 3 次立即重试」和「取消即中断」，两个问题在真实网络下会被放大：

- 弱网抖动时立即重试会把同一份坏字节反复压给服务端，也把用户电量耗在等待上；
- 用户想暂时让出网络（开会、切到计费网络、临时腾空间）时没有暂停入口，只能取消，
  而取消后必须重新调用 `ensure` 才知道能不能续。

PRD §5.2 要求「失败退避」与「暂停后保留可验证内容」。本期只做这两件事，不扩大到后台传输。

## 范围

### In Scope

- `RetryPolicy`：指数退避曲线（1s→2s→4s→8s→16s→30s 封顶），可配初始延迟、倍率、上限、最大尝试次数；
  `TransferPolicy` 携带默认曲线，调用方可覆盖。
- `TransferControl`：进程内的暂停/恢复开关；暂停落在检查点边界（当前缓冲区写完），返回 `EnsureResult.Paused`，
  已写入字节保留在暂存区，下次 `ensure` 从检查点续传。
- `TransferEngine`：失败按 `RetryPolicy` 退避，退避期间可被暂停打断；416 仍归零重试；
  中途断流后若磁盘上已有超出检查点的字节，重写该文件而不是追加（避免拼出重复内容）。
- 夹具与管理 App 各加一组「暂停 / 继续」入口；继续的语义是**重新发起 `ensure`**，由检查点接管。
- 验收：新增 A23（暂停零请求、恢复续传）；A07/A08/A09/A12/A14 回归。

### Out of Scope

- 后台传输（`user-initiated data transfer`）与跨进程暂停状态持久化；
- 下载队列、网络类型确认页、仅 Wi-Fi 独立开关；
- 峰值空间预估与提交期空间优化；
- 服务端配合（分片、断点元数据）——本期完全复用现有 Range/ETag 协议。

## 验收标准

- [x] `:core` 单测覆盖退避曲线、边界参数、进度比例；
- [x] A23 通过：暂停时 `0 < written < total`、暂停 4 秒零请求、恢复 `resumedFrom > 0`、`ready.json` 出现、暂存清空；
- [x] A07/A08/A09/A12/A14 回归通过（并发单传输、跨进程续传、故障处理、删除互斥不受影响）；
- [x] `./gradlew check` 绿；
- [x] 文档更新：`docs/acceptance/README.md` 补 A23 与「暂停只活在进程内」限制。

## 约束与风险

- **不引新依赖**：退避用 `Thread.sleep` 的分片轮询实现，暂停打断粒度 100 ms。
- **不改变默认行为**：不传 `control` 的调用方看到的失败/成功语义与旧版一致，只是重试间隔变长、次数上限从 3 变 5。
- **退避会拉长故障用例耗时**：A09 的失败路径现在要等退避，验收脚本超时要相应放宽。
- **暂停不是取消**：暂停后锁会释放，别的 App 可以接管同一包；接管方按检查点继续，语义与 A08 一致。
- **风险**：若引擎在暂停期间已把整文件读完（大缓冲），`Paused` 可能来不及生效；本期以 128 KiB 缓冲区为边界，
  实测 A23 在 18 MB 处停住，满足判据。

## 相关代码/文档

- `sdk/src/main/kotlin/com/modelshelf/sdk/internal/TransferEngine.kt`
- `sdk/src/main/kotlin/com/modelshelf/sdk/TransferControl.kt`
- `core/src/main/kotlin/com/modelshelf/core/RetryPolicy.kt`
- `core/src/main/kotlin/com/modelshelf/core/States.kt`（`EnsureResult.Paused`）
- `docs/Android_Shared_Model_Library_PRD_v1.0.md` §5.2
