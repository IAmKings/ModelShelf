# PRD 剩余需求实施清单（基线 v0.1.0-beta.3）

对照文档：`docs/Android_Shared_Model_Library_PRD_v1.0.md`；完成度口径见 `docs/prd_completion_v0.1.0-beta.3.md`。
本文只回答一件事：**从 beta.3 走到「PRD 全量完成」，还剩哪些活、按什么顺序做、每项怎么证明做完了。**

## 0. 排序原则

1. **先把地基做对**：状态模型、兼容性校验、身份校验会决定后面 UI/队列/遥测的形状，先做。
2. **能独立证明的先做**：不依赖真实模型与业务方接入的项，全部排进 W1/W2。
3. **外部输入不阻塞开发**：需要业务方给的东西统一放 E 组；我们只做「接口契约 + 兼容层 + 审计材料」，等他们排期。
4. **不做静默降级**：任何一项要么有真机/单测证据，要么在证据里写明「已知限制」，不允许口头通过。

## 1. 口径与现状

| 类别 | 数量 | 说明 |
| --- | --- | --- |
| 已完成 | 24 | 2 条带「分支未实测」备注 |
| 部分完成 | 9 | 每条都有具体缺口，见下表 |
| 未做 | 4 | 无关文件引导、云盘导入源、后台传输、兼容缓存 |
| 未开始 | 2 | PRD §9 阶段 3 接入试点、阶段 4 推广 |
| 契约差异 | 1 | §6.2 命名/签名与草案不同，语义一致 |
| 外部输入 | 0/5 | §9.1 五项，全部在 E 组 |

## 2. W1：地基（无外部依赖，先做完这一批）

| ID | PRD | 现状 | 交付物 | 验收证据 |
| --- | --- | --- | --- | --- |
| W1-01 | §4.3 十一态 | 只对外五态 | `core/.../TaskState.kt`：`QUEUED/DOWNLOADING/PAUSED/VERIFYING/READY/INCOMPATIBLE/ACCESS_LOST/MISSING/DELETING/BROKEN/FAILED`；`PackageState` 到 `TaskState` 的映射；`toJson()` | 单测：11 个码唯一、映射全覆盖、JSON 稳定 |
| W1-02 | §4.1 引擎兼容 | `EngineInfo` 只解析不校验 | `openModel(ref, requirements)` 或 `compat(ref, engine)`：ABI 不在 `SUPPORTED_ABIS`、名称/版本不匹配 → `ENGINE_INCOMPATIBLE` | 单测 + 真机上「改清单 ABI 后加载被拒」 |
| W1-03 | §2.2 重新授权身份校验 | 只校验「是合法库」 | 库根记录 `lastLibraryId`；同一 tree URI 但 `libraryId` 变了 → 拒绝并要求用户确认（新状态 `DIRECTORY_IDENTITY_MISMATCH` 以 finding 表达） | 真机：替换 `sdk-library.json` 的 `libraryId` 后重开被拒；正常重开不受影响 |
| W1-04 | §2.1 无关文件引导 | 直接在所选目录初始化 | `LibraryOpen.RequiresConfirmation(location, foreignEntries)`；中心 App 展示「在该目录继续 / 另选目录」 | A18 扩展：目录含 `user-data/` 时先提示；选继续后文件不被破坏 |
| W1-05 | §7.2 已核验缓存元数据 | 每次 `verify` 全量重算 | `ready.json` 增 `verifiedAt` 与 `filesFingerprint`（大小+修改时间摘要）；`ensure` 命中元数据即复用，外部改写后失效 | A02 保持 `network=0`；A18 篡改后 `verify` 仍能发现 |
| W1-06 | §5.2 峰值空间估算 | 只查包体 | `SpacePlan`：`peakBytes = 已下载 + 包体 + 提交余量`；不足 → `INSUFFICIENT_SPACE`，诊断报告展示 `peakBytes` | 单测 + 真机把可用空间压到包体 1.1× 时给出正确错误 |
| W1-07 | §3.2 报告脱敏/审计 | 已有 | 与 W1-01 联动：诊断报告带 `taskStates` 与 `probeId` | A19 扩展 |
| W1-08 | §6.2 契约冻结 | 实现与草案有差异 | `docs/contract_freeze_v0_1.md` + `scripts/verify_public_api.py`（从 AAR 的 `classes.jar` 反查公开签名并比对清单） | CI 脚本本地跑通；差异逐条写明「有意为之」 |

## 3. W2：能力补齐（W1 完成后并行）

| ID | PRD | 缺口 | 交付物 | 验收证据 |
| --- | --- | --- | --- | --- |
| W2-01 | §5.2 后台传输 | 传输在前台协程 | `:sdk` 自带前台 `Service`（不引新依赖）+ 通知；`ensure` 可绑定 `TransferSession`，App 退到后台继续 | 真机：下载中按 Home / 锁屏，传输继续；杀进程后靠检查点续传（沿用 A08） |
| W2-02 | §3.1 下载前确认 / 仅 Wi-Fi / 队列 UI | 只有 SDK 策略位 | 中心 App 下载确认页（体积/网络/充电开关）+ 传输页排队列表 | 真机走查 + A05 回归 |
| W2-03 | §3.1 队列 | 无 QUEUED 态 | SDK 内 `DownloadQueue`（单进程串行、`queue.json` 持久化、重启恢复） | 单测 + 真机排队两个包 |
| W2-04 | §3.2 中心 App 详情页 | 列表行承载全部信息 | 详情页：文件清单、摘要、占用、删除影响、依赖它的 App 提示 | 走查截图 + A12 回归 |
| W2-05 | §3.2 跨 App 进度 | 只看本 App | 从 `staging/` + 锁状态推断「其他 App 正在下载」，列表与详情页展示 | 真机 A07 场景下管理 App 显示在途 |
| W2-06 | §3.2 残留一键清理 | 无入口 | `cleanup()`：清空超期 staging、半成品包、`delete.pending` 重试；中心 App 按钮 + 结果回显 | 真机：造残留后一键清空，`diagnose` 前后对比 |
| W2-07 | §3.2 诊断探针 | 缺 FD 寻址与探针 ID | `diagnose()` 写 `probes/<probeId>.json`（FD 可寻址性、ABI、SDK 版本）；任一 App 可读取并复测 | 夹具 A/B 各写一次，管理 App 读到两条 |
| W2-08 | §7.2 匿名遥测 | 只有 logcat | `telemetry.jsonl` 环形缓冲（任务 ID、字节、耗时、失败阶段），可插拔 exporter，默认不外发 | A19 报告含遥测摘要；默认零网络 |
| W2-09 | §3.1 私有模型迁移删旧 | 导入后不删旧 | `import(ref, source, deleteSourceAfterImport)`：校验通过且可加载后才删；失败不删 | A17 扩展：导入后源目录为空 |
| W2-10 | §2.1 云盘/虚拟提供方 | 未做 | `LegacySource` 支持 `content://` 单文件（zip/单模型文件）导入；提供方能力分级 | 真机用 `Download` 目录模拟；不支持时稳定报错 |
| W2-11 | §4.3 ACCESS_LOST | 只有初始检查 | 句柄/传输中检测读权限撤销 → `ACCESS_LOST`，不再重试 | 真机 A15 场景扩展到传输中撤权 |
| W2-12 | §6.1 兼容缓存骨架 | 未做 | `materialize(ref, budget)`：默认关闭，预算/保留时长可配；诊断分列 `sharedBytes/cacheBytes` | 单测 + 开关打开时真机走查（真实引擎测量后定默认值） |
| W2-13 | §8 A17 私有源 | 用共享目录模拟 | `LegacySource.AppPrivateDir`（本 App 私有路径导入） | 真机：把模型放 `filesDir/legacy` 后导入成功 |
| W2-14 | §8 A20 第 4 签名 | 只有 3 个 | 第 4 把测试钥匙 + `fixtures:gamma`（或等价）并重跑 A20 | 四份 APK 签名互不相同 |
| W2-15 | A16 另一半 | 只做 FD 直读 | 依赖 W2-12 验证「只能用路径」的引擎 | 兼容缓存路径的字节/耗时记录 |

## 4. W3：依赖真实模型（等 E 组，先做适配层）

| ID | PRD | 依赖 | 交付物 |
| --- | --- | --- | --- |
| W3-01 | §6.1 兼容缓存默认值与测量 | 真实模型 + M1/M2 测量表 | 按 `docs/inputs_request_v0.1.0.md` 的判定门槛定默认预算 |
| W3-02 | A02/A06/A07/A16/A17 真实模型重跑 | 真实模型清单与 HTTPS 端点 | 证据刷新 |
| W3-03 | 阶段 4 四业务签名 A20 | 业务方四个签名 | 回归记录 |

## 5. E：外部输入（等业务方，不阻塞 W1/W2）

| ID | 输入 | 用途 | 缺失时卡住 |
| --- | --- | --- | --- |
| E-01 | 四个业务 App 的 `applicationId` / `minSdk` / `targetSdk` / 签名 SHA-256 | 兼容矩阵、A20 四签名 | 阶段 3/4 |
| E-02 | 两个真实模型清单（路径/大小/SHA-256/entry/engine/ABI） | 真实下载与加载 | 阶段 3、兼容缓存测量 |
| E-03 | 生产 HTTPS 端点（Range/强 ETag/稳定 URL） | 真实传输 | 阶段 3 |
| E-04 | 默认目录品牌名、存储与撤销授权文案、网络默认策略 | 中心 App 文案与默认值 | 品牌化发布 |
| E-05 | 兼容缓存预算（限额/保留时长/加载性能预算） | 缓存默认值 | W3-01 |

业务方接入是**他们驱动的**：他们要审计代码、按自己的版本节奏接入。我方在这段时间只保证：
接口契约冻结（W1-08）、兼容矩阵、接入文档、示例夹具、审计材料，不追他们的排期。

## 6. 我方独立交付的「接入就绪包」（不依赖业务方）

| 产物 | 内容 | 谁用 |
| --- | --- | --- |
| `docs/contract_freeze_v0_1.md` | 公开 API、线程模型、生命周期、错误码、schema 兼容策略 | 业务方审计 |
| `scripts/verify_public_api.py` | 从 AAR 反查签名并比对冻结清单 | 我方 CI |
| `docs/integration_guide.md` | 5 分钟接入、权限、后台传输、常见错误处置 | 业务方开发 |
| `docs/audit_pack.md` | 权限清单、网络行为、存储边界、日志脱敏说明 | 业务方安全审计 |
| `docs/compat_matrix.md` | Android 版本 / ABI / 存储提供方 / 引擎组合 | 业务方选型 |
| `fixtures:alpha` `fixtures:beta` `fixtures:gamma` | 三种签名的最小接入示例 | 业务方参考 |

## 7. 里程碑

| 里程碑 | 内容 | 出口条件 |
| --- | --- | --- |
| M1 | W1 全部完成 | 单测绿 + 真机证据 + `check` 绿，出 `beta.4` |
| M2 | W2 全部完成 | 同上，出 `beta.5` |
| M3 | W3 可做部分完成 | 真实模型证据或明确「等输入」，出 `beta.6` |
| RC | E 组齐备后 | 真实接入 + 四签名回归，出 `v0.2.0-rc.1` |

## 8. 进度

| 日期 | 事项 | 状态 | 证据 |
| --- | --- | --- | --- |
| 2026-11-26 | W1-01 任务态十一态 | 完成 | `core/.../TaskState.kt` + `TaskStateTest`（6 例） |
| 2026-11-26 | W1-02 引擎兼容校验 | 完成 | `EngineCompatibility` + `openModel(ref, requirements)`，单测 7 例 |
| 2026-11-26 | W1-06 峰值空间估算 | 完成 | `SpacePlan` + `TransferEngine` 接入，单测 4 例 |
| 2026-11-26 | W1-03 重新授权比对 libraryId | 完成 | `LibraryOpener` 按 `opaqueRootId` 存基线，换身份报 `DIRECTORY_UNAVAILABLE`，`confirmIdentity` 可放行 |
| 2026-11-26 | W1-04 无关文件引导 | 完成 | `LibraryOpen.RequiresConfirmation` + `foreignEntries`；管理 App「在该目录继续」；未确认前不写任何库文件 |
| 2026-11-26 | W1-05 已核验缓存元数据 | 完成 | `FilesFingerprint` + `ready.json` 的 `verifiedAtMillis/filesFingerprint`；`query` 比对、`verify` 刷新 |
| 2026-11-26 | W1-07 诊断带任务态 | 完成 | `DiagnosticReport.taskStates`，管理 App 导出 JSON 含 `taskStates` |
| 2026-11-26 | W2-06 残留一键清理 | 完成 | `ModelLibrary.cleanup()` + 管理 App「清理残留」；A24（staging=2/deletions=1/skipped=0，无关文件不动） |
| 2026-11-26 | W2-07 诊断能力探针 | 完成 | `CapabilityProbe`（写/读/seek/lock + 稳定 probeId）+ 管理 App「读取各 App 探针」；A25/A26（ID 稳定、三写入者各一份） |
| 2026-11-26 | W2-04 模型详情页 | 完成 | `ModelLibrary.details()` → `PackageDetails`（清单、时间戳、指纹、暂存）；管理 App「查看详情」；A27（`state=READY entry=weights.bin files=2`） |
| 2026-11-26 | W2-05 跨 App 进度 | 完成 | `ModelLibrary.progresses()` 读 `staging/*/download.json`（检查点新增 `completedBytes`）；管理 App「跨 App 进度」；A27（`embedding-large@1 19922944/461373440 age=9s`） |
| 2026-11-26 | W2-08 匿名遥测 | 完成（默认关闭、本地缓冲） | `TelemetryPolicy`/`TelemetryEvent`；`TelemetryRecorder` JSONL 环形缓冲（按条数裁剪）；`ModelLibrary.telemetry/configureTelemetry/clearTelemetry`；ensure/import/delete 自动记录；A35 证明默认不落盘、字段干净、无 URI/包名 |
| 2026-11-26 | W2-01 后台传输 | 完成（前台服务边界） | `TransferService`（`dataSync` 前台服务 + 通知进度 + 暂停/取消动作），控制器只轮询服务终态并接续队列；A34 证明退后台仍持续下载；A28/A29 回归通过；SDK 接口未变 |
| 2026-11-26 | W2-12 兼容缓存骨架 | 完成（默认关闭，测量待真实模型） | `CachePolicy`（enabled/maxBytes/ttl）+ `CachePlan` 纯逻辑淘汰 + `ModelCache` 复制/命中/上限；`ModelLibrary.cache()` 默认 `Disabled`；单测 5 例；A33（默认不写、`reused=false→true`、87 KiB） |
| 2026-11-26 | W2-13 A17 私有源导入 | 完成 | `LegacySource` 改为 sealed：`SharedTree(treeUri)` / `AppPrivate(relativePath)`；A17（共享源）回归通过、A32（私有源）三步导入通过 |
| 2026-11-26 | W2-09 迁移后删旧副本 | 完成 | `import(..., deleteSourceAfterImport=true)` 在发布成功后删除 `filesDir` 下的私有旧目录（带 canonical 前缀校验）；A32 断言 `sourceDeleted=true` 且目录消失、共享库 READY |
| 2026-11-26 | W2-11 ACCESS_LOST 降级 | 完成 | `withIo` 捕获 `SecurityException` → `DIRECTORY_AUTH_REQUIRED`；`query/list/diagnose` 分别降级为 `Broken→AccessLost`、空列表、`AUTH_REQUIRED + ACCESS_LOST` 指引；A30（撤权后自检、进程不倒） |
| 2026-11-26 | W2-14 第四个签名夹具 | 完成 | 新增 `:fixtures:gamma`（`com.modelshelf.fixture.gamma`，独立 `fixtureGamma.jks`）；A31 证明四签名共存且零下载直读 |
| 2026-11-26 | W2-03 下载队列（App 内） | 完成（不跨 App） | `core/DownloadQueue` 纯逻辑（去重/上限/顺序）+ `sdk/QueueCodec` 持久化 + 管理 App 队列区；单测 5 例；A29（排队 3 秒 0 请求、`remaining=0` 自动开始、`network=66048`） |
| 2026-11-26 | W2-02 下载确认与仅 Wi-Fi（部分） | 完成（确认 + 策略，队列待做） | 管理 App 先出「确认下载」区（体积 + 网络策略），未确认零请求；`wifiOnly` 持久化并映射 `TransferPolicy(allowMeteredNetwork=false)`；A28（确认前 0 请求、取消 0 请求、确认后 `network=66048`） |
| 2026-11-26 | W2-07 诊断探针 | 完成 | `ProbeInfo` + `probes/<probeId>-<writerTag>.json` + `probes()`；A25（写入/寻址/锁、ID 稳定）、A26（两个夹具各写一份，管理 App 读到 3 份） |
| 2026-11-26 | W1-08 契约冻结 | 完成 | `docs/api_contract_v0.1.0.md` + `scripts/verify_public_api.py` + `docs/api/public_api.txt`（94 行） |

## W2 收尾（beta.4）

已完成 13/15：W2-01 后台传输（前台服务边界）、W2-02 确认/仅 Wi-Fi、W2-03 队列、W2-04 详情页、W2-05 跨 App 进度、W2-06 残留清理、W2-07 诊断探针、W2-08 遥测、W2-09 迁移删旧副本、W2-11 ACCESS_LOST、W2-12 兼容缓存骨架、W2-13 A17 私有源、W2-14 第 4 签名。

剩余 2 项都依赖外部或测量结果：
- **W2-10** 云盘/虚拟提供方单文件导入：**产品决定搁置**——属后期锦上添花，当前内测版本不实现（决策记录 m02956）。
- ~~**W2-15**~~ 已完成「只能用路径」的引擎通路：`cache()` 返回私有路径、TTL 与大小校验的命中逻辑、A36 合成模型证据（复制 332ms/150MB，复用 111ms，共享库零改动）。真实引擎的冷/热倍率仍按 §9.1 第五项测量后决定缓存默认值。

W3（真实模型接入）与阶段 3/4（业务 App 试点、推广）按 m01941 的边界等业务方输入。

> 2026-11-28：按 `docs/engine_measurement_v0.1.0.md` 的结论落地缓存默认策略（`CachePolicy.forModel`：>64 MiB 且空间够才开启，上限 `min(2×模型字节, 10% 可用)`、TTL 7 天），A38 已通过；显式 `cache(ref, policy)` 行为不变。
