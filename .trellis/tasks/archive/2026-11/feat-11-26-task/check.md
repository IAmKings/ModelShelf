# 检查：传输指数退避与暂停恢复

## 静态检查

- `./gradlew check` 通过（`:core` 单测 + 各模块 lint，无 `e:` 与 lint 错误）。
- 新增代码无新增依赖：退避是 `Thread.sleep` 分片轮询，暂停是 `AtomicBoolean`。
- 公开签名新增可选参数与 `EnsureResult.Paused` 子类型，旧调用方零改动。

## 单元测试

- `core/src/test/kotlin/com/modelshelf/core/RetryPolicyTest.kt`：9 个用例覆盖曲线、倍率 1、非正失败、
  次数上限、参数校验、`TransferPolicy` 默认值、`TransferProgress.fraction` 夹取。

## 真机验收（本机 Android 14 / arm64-v8a）

| 用例 | 结论 | 关键事实 |
| --- | --- | --- |
| A23 | 通过 | `Paused 18874368/461373440`；暂停 4 秒服务端 0 字节；`resumedFrom=18874368`，补送 442 MB |
| A07 | 通过 | 服务端共送出 157,291,226 字节（≈1×），单一 READY |
| A08 | 通过 | 跨进程 `resumedFrom=9437184` |
| A09 | 通过 | 坏 206 → `TRANSFER_FAILED`（不可重试）；哈希不符 → `HASH_MISMATCH` |
| A12 | 通过 | 持句柄先 `Busy`，释放后 `Deleted` |
| A14 | 通过 | force-stop 后 3.5–4.7 秒内另一进程拿到锁 |

## 已知限制

- 暂停状态只在进程内：进程被杀后不会自动续，重新 `ensure` 才从检查点继续（A08 覆盖）。
- 退避无抖动；多 App 同时重试靠「同包单锁」抑制，不额外加随机。
- 后台传输仍未实现，App 退到后台/被杀后传输停止。
