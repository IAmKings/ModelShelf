# PRD 完成情况（对照 v1.0，截至 v0.1.0-beta.3）

对照文档：`docs/Android_Shared_Model_Library_PRD_v1.0.md`。
一句话结论：**P0 的 SDK 与中心 App 主体已交付、A01–A20 全部有真机证据（另补 A22 同进程双句柄、A23 暂停与续传）；P0 的「真实业务 App 接入」与 P1 未开始。**
下列「部分完成」都写了具体缺口，不把「没做」算成「做了」。

## 一、按 PRD 章节

| PRD 条款 | 状态 | 事实 / 缺口 |
| --- | --- | --- |
| §2.1 默认目录 `Documents/ModelLibrary`、`EXTRA_INITIAL_URI`、每 App 独立持久授权 | 完成 | 两个不同签名 App 各自 `persisted=1 r=true w=true`，force-stop 后仍在（T1 探针） |
| §2.1 权限与能力校验、空目录初始化 | 完成 | `probe()` 建 `locks/packages/staging` 并试锁，失败映射 `UNSUPPORTED`；空目录写 `sdk-library.json` |
| §2.1 「含无关文件且无格式标记」时引导用户另建目录 | **未做** | 现在会直接在所选目录初始化；A18 证明无关文件不被破坏，但缺少「引导换目录」这一步 |
| §2.1 云盘/虚拟文档作为单文件导入源 | **未做** | 导入只接受 SAF tree 源，未按提供方能力分级 |
| §2.1 私有模式与共享模式分离 | 完成 | `StorageSelection.AppPrivate`；A01 私有 + 飞行模式可读 |
| §2.2 `SharedTree`/`AppPrivate`/`Auto` 优先级 | 完成 | A04：显式 URI 优先且不影响已保存的 X |
| §2.2 切换目录时旧任务留在旧目录 | 完成 | A05：下载中切到 `ModelLibraryAlt`，产物仍落旧根，新根 `packages/` 为空 |
| §2.2 重新授权同名路径时校验 `libraryId`，防止对错误目录续传/删除 | **部分** | 库文件里有 `libraryId`，但重新授权只校验「能读到合法库」，未比对旧句柄的 `libraryId` |
| §2.3 五个可用状态 | 完成（`UNAVAILABLE` 未实测） | A15 `AUTH_REQUIRED`、A20 `UNSUPPORTED`、A01 私有 `AVAILABLE`；拔卡导致的 `UNAVAILABLE` 无真机证据 |
| §3.1 业务 App 的下载前网络字节确认、仅 Wi-Fi 策略、排队/暂停/校验 UI | **部分** | SDK 有 `TransferPolicy(allowMeteredNetwork/requireChargingOnly)` 与 `NETWORK_DISALLOWED`；夹具只有按钮，没有确认页与排队态 UI |
| §3.1 「复用已有私有模型」迁移流程（复制→校验→加载成功→删旧副本） | **部分** | 有 `LegacySource` 目录导入与三态结果（A17）；没有「迁移后删旧副本」的策略实现 |
| §3.2 中心 App 六页（首页/详情/下载清理/诊断/报告） | **部分** | 已交付：存储位置、模型列表、传输、导入、诊断、关于；缺独立「模型详情页」（文件清单/摘要缩写/删除影响说明合并进了列表行）、缺「跨 App 可见进度」（只轮询本 App 发起的任务）、缺「残留项一键清理」 |
| §3.2 诊断含 FD 可寻址性、单 App 与跨 App 探针、同一探针 ID 双 App 复测 | **部分** | 报告有 SDK 版本、库格式、状态、匿名库标识、占用、发现项；缺 FD 寻址探针与探针 ID 复测机制 |
| §3.2 报告脱敏 | 完成 | A19：报告不含 `content://` 与 `/storage/` 原文 |
| §4.1 `ModelRef` 与 `packageDigest`（RFC 8785 + SHA-256） | 完成 | `PackageContentId` 与 `scripts/gen_models.py` 双向一致；单测覆盖键序/转义/路径校验 |
| §4.1 可信清单、离线可验证 | 完成 | 清单随包发布，`ensure/import/verify` 均按清单校验 |
| §4.2 目录布局（含 `delete.pending`、双槽检查点） | 完成 | 与 PRD 图一致；检查点 `download.json` + `.bak` 交替 |
| §4.3 十一个状态（`QUEUED`/`DOWNLOADING`/`PAUSED`/`VERIFYING`/`INCOMPATIBLE`/`ACCESS_LOST` …） | **部分** | 对外只有 `Ready/Partial/Missing/Deleting/Broken` 五态；`ACCESS_LOST` 由 `StorageStatus` 表达；无 `QUEUED/PAUSED/VERIFYING/INCOMPATIBLE` 的显式区分 |
| §5.1 锁键 `libraryId + packageDigest`、库锁→包锁顺序 | 完成（等价实现） | 每个库根是独立目录，`locks/<digest>.lock` 天然按库隔离；结构操作先库锁 |
| §5.1 共享读锁需 `FileLock.isShared()`、进程死亡释放、跨签名双 App 验证 | 完成 | T1 探针 + A12/A14；`force-stop` 后 3.5 s 内被内核释放 |
| §5.1 应用内统一引用计数与同进程重入 | 完成 | `SharedLockRegistry` 让同一进程的共享读锁复用一把底层 `FileLock` 并引用计数，最后一个句柄关闭才释放；排他锁仍单持有者（`delete` 继续返回 `Busy`）。证据：`A22`（同进程双句柄）+ `A12`/`A14` 回归 |
| §5.2 流式下载、强 ETag、双槽检查点、Range/If-Range、206 校验、416 处理 | 完成 | A08 `resumedFrom=9437184`；A09 坏 206 → `TRANSFER_FAILED`；416 → 归零重下 |
| §5.2 故障重试退避、暂停保留可验证内容 | 完成 | `RetryPolicy` 指数退避（1s→30s 封顶，最多 5 次）+ `TransferControl` 暂停；A23：暂停 4 秒零请求、`resumedFrom=18874368` 续传 |
| §5.2 后台传输机制（user-initiated data transfer） | **未做** | 传输运行在前台协程；App 被杀即停（A10/A08 证明进程死亡可续传，但没有后台保活） |
| §5.2 低峰值提交、峰值空间估算 | **部分** | 提交用「复制到 packages 再发布」，需要峰值空间；下载前只查剩余空间是否够包体，未按峰值估算 |
| §5.2 旧版本不原地覆盖、新旧可并存 | 完成 | A11：两个 digest 目录各有 `ready.json`，列表 3 项 |
| §6.1 FD 直读、多文件按清单打开 | 完成 | A16：`readBytes=1048576`、`fdSeekable=try`、私有目录 0 KiB |
| §6.1 只接受路径的引擎 → 内容寻址兼容缓存 | **未做** | 没有兼容缓存实现，也没有「额外占用提示」；A16 的「模拟只能用路径的引擎」这一半未做 |
| §6.2 契约命名 | 已实现，签名与草案有差异 | 草案 `ModelLibrarySdk` 接口 → 实际 `object ModelLibrarySdk`；`ensure(ref, source, policy)` 显式传清单地址；`openModel(ref)` 无 `mode`；`open` 需要 `Context`。语义一致，签名不同，接入方按实际签名写 |
| §6.2 15 个稳定错误码 | 完成 | `ErrorCode` 与 `SdkContract.errorCodes` 单测逐项对齐；全部失败路径收敛到码，不抛裸异常 |
| §7.1 删除屏障、`BUSY`、`CLEANUP_PENDING` 幂等重试、只删 SDK 命名空间 | 完成（A13 分支未实测） | A12 先 `Busy` 后删；A18 只删目标包、`user-data/notes.txt` 仍 `keep-me`；删除期 I/O 错误本机无法注入 |
| §7.2 首次加载前校验、外部改写重新校验 | 完成 | A18：`verify … Invalid code=HASH_MISMATCH` → 修复后自愈 |
| §7.2 已核验缓存需匹配目录/文件标识与变更信息 | **部分** | 无缓存层；每次 `verify()` 全量重算，`ensure()` 对已 Ready 的包不做整包重哈希（A02 零成本复用的代价） |
| §7.2 匿名遥测（任务 ID、传输字节、耗时、失败阶段） | **部分** | 只有 logcat 与诊断报告，无遥测上报管道 |
| §8 A01–A20 | 20/20 有真机证据 | 见 `docs/acceptance/README.md`；其中若干项按 §10 的替代口径执行（见下）。另补 `A22`（同进程双句柄）覆盖 §5.1.3 |
| §9 阶段 0 真机探针 | 完成 | `docs/acceptance/evidence/T1/`：持久授权、四种锁语义、进程死亡释放 |
| §9 阶段 1 SDK | 完成 | AAR 113 KB，A01–A04、A06–A11、A14–A18 有留档 |
| §9 阶段 2 中心 App | 完成 | A05、A12、A13、A19 通过（A13 带限制） |
| §9 阶段 3 接入与试点 | **未开始** | 需 §9.1 输入；真实模型上的 A02/A06/A07/A16/A17 未跑 |
| §9 阶段 4 推广 | **未开始** | 需 A20 在 4 个业务签名上回归 |
| §9.1 五项待定输入 | **0/5 齐备** | 包名与最低版本、真实模型清单与 SHA-256、HTTPS 端点、品牌名、缓存限额与性能预算 |

## 二、A01–A20 里的替代口径（必须知道）

验收全部通过，但以下几条用的是**等效替代**，不是 PRD 字面要求：

1. **真实推理**（A01/A02/A06/A11）：没有真实引擎与真实模型，替代为「FD 直读 1 MiB + 与清单摘要比对」。它证明了「无整包复制、内容正确」，但没证明「引擎能吃这个 FD」。
2. **真实模型体积**：用按体积合成的 440 MB / 150 MB 包，验证了传输、并发、续传、校验，但没有真实模型的张量布局与加载行为。
3. **A16 的兼容路径那一半**：只做了 FD 直读，没做「只能用路径的引擎」与兼容缓存占用报告。
4. **A17 的导入源**：用共享目录模拟「已有私有模型」，不是真正的 App 私有目录。
5. **A20 的签名数量**：3 个（管理 App + 两个夹具），PRD 要求 4 个业务签名。
6. **A10 低磁盘、A13 删除期 I/O、A15 拔卡/不支持提供方**：本机无法构造，已按 m00818 的授权降级并在证据里标注。

## 三、要补齐才能叫「PRD 完成」

按依赖顺序：

1. **§9.1 四项输入**（业务方给）：包名与最低版本、真实模型清单与 SHA-256、HTTPS 端点、品牌目录名。
2. **真实 App 接入 + 真实模型重跑 A02/A06/A07/A16/A17**（阶段 3 的入场条件）。
3. **兼容缓存**（§6.1 路径引擎）+ 额外占用提示，补齐 A16 另一半。
4. ~~SDK 内锁引用计数与同进程重入~~（已完成，见 A22）。
5. **后台传输**（§5.2）——退避与暂停已完成，后台保活仍缺。
6. **状态模型补齐**（§4.3 的 `QUEUED/PAUSED/VERIFYING/INCOMPATIBLE`）与**中心 App 详情页/跨 App 进度/残留清理**（§3.2）。
7. **诊断探针**（§3.2 的 FD 寻址与探针 ID 双 App 复测）。
8. 第 4 个业务签名上的 A20 回归（阶段 4 入场条件）。

## 四、结论

- 作为**内测版本**（SDK + 中心 App + 夹具），PRD 的 P0 主体与 §8 验收矩阵全部落地，可交付试用。
- 作为**PRD 全量完成**，还差阶段 3/4、兼容缓存、后台传输、状态细化、诊断探针，以及 §9.1 的四项外部输入（锁重入已于 2026-11-26 补齐）。
- 不存在「已完成但无证据」的条目：每条标注完成的都有对应 `docs/acceptance/evidence/` 下的记录。
