# 代码评审（v0.1.0-beta.1）

评审对象：`5c4fd13..HEAD` 的全部实现（T2 核心契约、T3 存储/锁/传输、T4 删除与加载、T5 中心 App、T6 夹具与验收脚本）。
评审方式：逐模块对读 design.md 的契约条款 + 真机行为反证，不做「看代码觉得没问题」的结论。

## 一、契约一致性

| 契约 | 结论 | 证据 |
| --- | --- | --- |
| 可见性由 `ready.json` 最后写决定 | 一致 | `TransferEngine.commit()` 与 `LegacyImporter` 同序：payload → manifest → ready；A10 杀进程后无 READY |
| 内容标识 = 排序后 RFC 8785 规范化再 SHA-256 | 一致 | `PackageContentId` 与 `scripts/gen_models.py` 双向验证（A17 导入、A18 校验） |
| 库根是「打开时」参数 | 一致 | A05：切换目录后在途任务仍落旧根 |
| 读句柄持共享锁，写者持排他锁 | 一致 | A12 先 Busy 后可删；A07 并发只有一个传输 |
| 失败一律收敛为 15 个稳定错误码 | 一致 | `LibraryError`/`ErrorCode` 单测逐项对齐 `SdkContract.errorCodes` |
| 不得静默降级 | 一致（有真实修复） | A15：`Auto` 无授权时如实返回 `AUTH_REQUIRED`，而不是退回私有目录 |

## 二、评审中发现问题（均已修）

1. **`LockFile` 把「同进程重复加锁」抛成异常**，导致 `delete()` 的 `Busy` 分支不可达——契约要求「返回结果」而不是抛。
   改为返回 null，由调用方按语义收敛（A12 由红转绿）。
2. **`TransferEngine` 把任何 `LibraryException` 当 416 处理**，坏 206 被静默降级成整包重下，掩盖了服务端错误。
   改为只吞 `RANGE_UNSATISFIABLE`（A09 由「假通过」变成真实失败断言）。
3. **`LegacyImporter` 先判 `AlreadyCurrent` 再校验来源**，被篡改的来源会被判「已是最新」。校验整体前移。
4. **`SafPathStore.openOutput` 不会创建文件**，导致写任何新 JSON/复制任何文件都失败。按 java.io 语义「写即创建」补齐。
5. **调试包三个 App 共用 `CN=Android Debug` 证书**，让「多签名共存」的结论不成立。三个模块的 debug 也绑定各自钥匙。
6. **管理 App 两个选择器串台**：选中「导入来源」会连带把库根改绑到旧目录。改为显式区分意图 + 记住上次库根。
7. **六个页签横向滚动导致「诊断」「关于」不可见**（验收点 A19 的入口点不到）。改成两行三列。

## 三、可读性与结构

- `:core` 无 Android 依赖，`CanonicalJson` 是纯函数，可在 JVM 单测里穷举边界；`:sdk` 内部实现包全部 `internal`，对外只有 `ModelLibrarySdk`/`ModelLibrary` 两个面。
- 单文件职责过重的只有 `SafeModelLibrary.kt`（查询/校验/删除/诊断都在里面）。目前 700 行上下，仍在「读一遍能讲清」的范围；若要拆，按 `queryState`/`verify`/`delete` 三个动作拆，不动锁协议。**本期不改**，避免为结构而结构。
- `scripts/acceptance/run_case.py` 已到 1000 行，但每个用例是独立的函数、断言只读外部事实，属于「测试脚本可以长」的类型，不拆。

## 四、未处理（有意为之）

- `SafeModelLibrary` 的 `observe` 用 500 ms 轮询而非 `FileObserver`：SAF 上 `FileObserver` 对 `content://` 不可用，轮询是唯一可靠手段。文档已写明。
- 下载完成后的 `sha256` 全量复核只在 `verify()` 做，`ensure()` 对已 Ready 的包不做整包重哈希——这是 A02「零网络零 IO 复用」的代价，已写进 A18 的说明。
- `SdkContract.errorCodes` 目前是 `List<String>` 常量，与 `ErrorCode` 枚举靠单测绑定。不改成反射校验，避免为一致性引入运行时开销。

## 结论

契约无偏离；7 个真实缺陷已修并有真机证据；结构上无需返工。可以进入 check。
