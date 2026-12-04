# PRD 完成情况（对照 v1.0，截至 v0.1.0-beta.16）

对照文档：`docs/Android_Shared_Model_Library_PRD_v1.0.md`。

一句话结论：**P0 主体（SDK、中心 App、验收证据、CI 与自动发布）已交付；A01–A20、A22–A56 共 55 个用例全部有真机证据。剩下的不是代码缺口，而是「需要业务方输入才能推进」的部分：§9.1 五项输入中 4 项未给（第五项已有本机基线）、§9 阶段 3/4、以及真实业务签名上的回归。**

下列「部分完成 / 未做」都写了具体缺口，不把「没做」算成「做了」。

## 一、按 PRD 章节

| PRD 条款 | 状态 | 事实 / 缺口 |
| --- | --- | --- |
| §2.1 默认目录 `Documents/ModelLibrary`、`EXTRA_INITIAL_URI`、每 App 独立持久授权 | 完成 | 两个不同签名 App 各自 `persisted=1 r=true w=true`，force-stop 后仍在（T1 探针） |
| §2.1 权限与能力校验、空目录初始化 | 完成 | `probe()` 建 `locks/packages/staging` 并试锁，失败映射 `UNSUPPORTED`；空目录写 `sdk-library.json` |
| §2.1 「含无关文件且无格式标记」时引导用户另建目录 | 完成 | `LibraryOpen.RequiresConfirmation(location, foreignEntries)`：确认前不写任何库文件；管理 App 存储页给「在该目录继续 / 换一个目录」 |
| §2.1 云盘/虚拟文档作为单文件导入源 | **未做（产品搁置）** | 导入只接受 SAF tree 源；按 m02956 决策，云盘/虚拟提供方单文件导入属后期功能，本期不实现 |
| §2.1 私有模式与共享模式分离 | 完成 | `StorageSelection.AppPrivate`；A01 私有 + 飞行模式可读 |
| §2.2 `SharedTree`/`AppPrivate`/`Auto` 优先级 | 完成 | A04：显式 URI 优先且不影响已保存的 X |
| §2.2 切换目录时旧任务留在旧目录 | 完成 | A05：下载中切到 `ModelLibraryAlt`，产物仍落旧根，新根 `packages/` 为空 |
| §2.2 重新授权同名路径时校验 `libraryId` | 完成 | 首次开库把 `libraryId` 按 `opaqueRootId` 记进 prefs，重新授权后比对；不一致默认 `DIRECTORY_UNAVAILABLE`，需显式 `confirmIdentity` |
| §2.3 五个可用状态 | 完成（`UNAVAILABLE` 未实测） | A15 `AUTH_REQUIRED`、A20 `UNSUPPORTED`、A01 私有 `AVAILABLE`；拔卡导致的 `UNAVAILABLE` 无真机证据 |
| §3.1 下载前网络字节确认、仅 Wi-Fi、排队/暂停/校验 UI | 完成（中心 App） | 确认区（确认前 0 请求，A28）、「仅 Wi-Fi 下载」开关、暂停/继续（A23）、队列自动接续（A29）、前台服务后台传输（A34） |
| §3.1 「复用已有私有模型」迁移流程 | 完成 | `LegacySource.AppPrivate(relativePath)` + 发布成功后按开关删旧副本（canonical 前缀校验）；A32 |
| §3.2 中心 App 六页 | 完成 | 存储位置、模型列表（含详情）、传输（确认/暂停/队列/后台服务）、导入、诊断（清理/探针/导出）、关于 |
| §3.2 诊断含 FD 可寻址性、单 App 与跨 App 探针、同一探针 ID 复测 | 完成 | `CapabilityProbe` 记录可写/可寻址/可加锁 + ABI/API 等级并落 `probes/`；A25 两次诊断 probeId 相同、A26 三个 App 各自写入 |
| §3.2 报告脱敏 | 完成 | A19：报告不含 `content://` 与 `/storage/` 原文 |
| §4.1 `ModelRef` 与 `packageDigest`（RFC 8785 + SHA-256） | 完成 | `PackageContentId` 与 `scripts/gen_models.py` 双向一致；单测覆盖键序/转义/路径校验 |
| §4.1 可信清单、离线可验证 | 完成 | 清单随包发布，`ensure/import/verify` 均按清单校验 |
| §4.2 目录布局（含 `delete.pending`、双槽检查点） | 完成 | 与 PRD 图一致；检查点 `download.json` + `.bak` 交替 |
| §4.3 十一个状态 | 完成 | `TaskState` 十一态 + `PackageState.toTaskState()`/`EnsureResult.toTaskState()`；诊断报告与导出 JSON 带任务态 |
| §5.1 锁键 `libraryId + packageDigest`、库锁→包锁顺序 | 完成（等价实现） | 每个库根是独立目录，`locks/<digest>.lock` 天然按库隔离；结构操作先库锁 |
| §5.1 共享读锁需 `FileLock.isShared()`、进程死亡释放、跨签名双 App 验证 | 完成 | T1 探针 + A12/A14；`force-stop` 后 3.5 s 内被内核释放 |
| §5.1 应用内统一引用计数与同进程重入 | 完成 | `SharedLockRegistry` 复用一把底层 `FileLock` 并引用计数，最后句柄关闭才释放；排他锁仍单持有者（A22） |
| §5.2 流式下载、强 ETag、双槽检查点、Range/If-Range、206 校验、416 | 完成 | A08 `resumedFrom=9437184`；A09 坏 206 → `TRANSFER_FAILED`；416 → 归零重下 |
| §5.2 故障重试退避、暂停保留可验证内容 | 完成 | `RetryPolicy`（1s→30s 封顶，最多 5 次）+ `TransferControl`；A23 暂停 4 秒零请求、`resumedFrom=18874368` |
| §5.2 后台传输机制 | 完成（前台服务边界） | 管理 App `TransferService`（dataSync + 通知 + 暂停/取消），A34 退后台继续至完成；无 WorkManager/开机恢复 |
| §5.2 低峰值提交、峰值空间估算 | 完成 | `SpacePlan` 按「已暂存 + 包体 + 最大单文件」判定，下载前报 `INSUFFICIENT_SPACE` |
| §5.2 旧版本不原地覆盖、新旧可并存 | 完成 | A11：两个 digest 目录各有 `ready.json`，列表 3 项 |
| §6.1 FD 直读、多文件按清单打开 | 完成 | A16：`readBytes=1048576`、私有目录 0 KiB |
| §6.1 只接受路径的引擎 → 内容寻址兼容缓存 | 完成（默认按体积开启） | `cache(ref)` 按 `CachePolicy.forModel` 自动决定：>64 MiB 且空间够才复制，上限 `min(2×模型字节, 10% 可用)`、TTL 7 天；A36 通路、A38 默认策略；真实引擎基线见 `docs/engine_measurement_v0.1.0.md`（A37） |
| §6.2 契约命名 | 已实现，签名与草案有差异 | 草案接口 → 实际 `object ModelLibrarySdk`；`ensure` 显式传清单地址；`openModel(ref)` 无 `mode`；`open` 需要 `Context`。语义一致，签名不同 |
| §6.2 15 个稳定错误码 | 完成 | `ErrorCode` 与 `SdkContract.errorCodes` 单测逐项对齐；失败路径收敛到码，不抛裸异常 |
| §7.1 删除屏障、`BUSY`、`CLEANUP_PENDING` 幂等重试、只删 SDK 命名空间 | 完成（A13 分支未实测） | A12 先 `Busy` 后删；A18 只删目标包；删除期 I/O 错误本机无法注入 |
| §7.2 首次加载前校验、外部改写重新校验 | 完成 | A18：`verify … Invalid code=HASH_MISMATCH` → 修复后自愈 |
| §7.2 已核验缓存需匹配目录/文件标识与变更信息 | 完成 | `ready.json` 带 `verifiedAtMillis` + `filesFingerprint`；`query` 比对，外部改动即 `Broken(HASH_MISMATCH)`；`verify` 成功后刷新 |
| §7.2 匿名遥测（任务 ID、字节、耗时、失败阶段） | **部分** | 本地 JSONL 缓冲（默认关闭、按条数裁剪、字段脱敏、A35），**没有上报端**；PRD 的服务端聚合不在本期范围 |
| §8 A01–A20 | 20/20 有真机证据 | 见 `docs/acceptance/README.md`；若干项按「替代口径」执行（见第二节） |
| §8 补充用例 | A22–A56 全部通过 | 锁重入(A22)、暂停续传(A23)、清理(A24)、探针(A25/A26)、详情与进度(A27)、确认(A28)、队列(A29)、ACCESS_LOST(A30)、第四签名(A31)、私有源导入(A32)、缓存通路与默认策略(A33/A36/A38)、真实引擎基线(A37)、主题与更新(A39/A40)、原生句柄与按文件打开(A41/A42)、外部 URL 与非法 URL(A43/A44)、多源切源(A45–A47)、`Auto` 语义(A48)、磁盘占用与撤权提示(A49/A50)、多库与策略(A51/A52)、HF 清单(A53)、镜像回落(A54)、全盘零拷贝(A55)、鉴权头(A56) |
| §9 阶段 0 真机探针 | 完成 | `docs/acceptance/evidence/T1/` |
| §9 阶段 1 SDK | 完成 | AAR 发布为 GitHub Release 资产，消费方独立工程实测可编译引用 |
| §9 阶段 2 中心 App | 完成 | 六页 + 后台服务；A05/A12/A19/A24–A26/A34 等 |
| §9 阶段 3 接入与试点 | **未开始** | 需 §9.1 输入；真实业务 App 接入与真实模型上的 A02/A06/A07/A16/A17 未跑 |
| §9 阶段 4 推广 | **未开始** | 需业务正式签名上的 A20 回归 |
| §9.1 五项待定输入 | **1/5 已给（缺口 4/5）** | 已给：第五项缓存预算的本机基线（`docs/engine_measurement_v0.1.0.md`，业务机型表待补）；缺：① 四个业务包名/最低版本/签名 ② 真实模型清单与 SHA-256 ③ 支持 Range/ETag 的 HTTPS 端点 ④ 默认目录品牌名与网络默认策略 |
| 界面边缘与品牌（PRD 未单列） | 完成 | 管理 App edge-to-edge + 品牌图标（beta.10） |
| 应用内更新与主题（PRD 未单列） | 完成 | 管理 App 接入 ReleaseKite 做版本更新；界面支持 Light/Dark/跟随系统（A39/A40） |
| 清单多源与切源（PRD 未单列，接入方 issue #4） | 完成 | `files[].urls` 有序多源，4xx/5xx/长度/摘要失败逐源切换，全失败聚合原因；contentId 不含 urls（A45–A47） |
| 工程化（PRD 未单列） | 完成 | `.github/workflows/ci.yml`（check + API 基线 + 消费方工程编译）与 `release.yml`（`v*` tag → Release 资产 + `SHA256SUMS`）；`v0.1.0-beta.7` 起每个 tag 自动发布，最新 `v0.1.0-beta.16` |
| HF 清单生成（接入方诉求） | 完成 | `scripts/gen_hf_manifest.py`：LFS 用 `lfs.oid` 作 SHA-256（不下载）、`urls` 带 HF + hf-mirror；`HfManifestParityTest` 与 Kotlin `contentId` 对拍（A53） |
| 镜像回落（接入方诉求） | 完成 | `models.policy.json` 的 `mirrors`/`preferMirror`；4xx 立即切、5xx 退避、长度/摘要不符丢弃该源，全失败聚合原因（A54） |
| 鉴权头（接入方诉求） | 完成 | `ModelSource(headers=…)` 支持 `Authorization: Bearer`，不写清单/日志（A56） |
| 全盘权限零拷贝（可选） | 完成（默认关闭） | `open(..., allowAllFilesPath=true)` + `MANAGE_EXTERNAL_STORAGE` 时 `nativePath()` 给真实路径、`cache()` 不复制；映射有 5 个 JVM 用例（A55 只覆盖回落，见限制 28） |
| 开源许可 | 完成 | MIT（GitHub 识别），`THIRD_PARTY_NOTICES.md` 列运行时与构建期依赖 |

## 二、替代口径（必须知道）

验收通过，但以下几条用的是**等效替代**，不是 PRD 字面要求：

1. **真实推理**（A01/A02/A06/A11）：没有接入业务引擎，替代为「FD 直读 1 MiB + 与清单摘要比对」；证明了不复制整包与内容正确，未证明引擎能吃这个 FD。
2. **真实模型体积**：用合成的 440 MB / 150 MB 包验证传输、并发、续传、校验；另用两个真实 ONNX 模型（silero-VAD 1.7 MB、sensevoice 239 MB）验证引擎加载路径（A37）。
3. **A16 的兼容路径那一半**：已补 `cache()` 通路与 A36/A38；真实引擎的冷/热倍率目前只有本机单机型数据。
4. **A17 的导入源**：共享目录 + `AppPrivate` 两条都测了（A17/A32），但私有源是夹具自己造的目录，不是真实业务 App 的历史文件。
5. **A20 的签名数量**：四个测试签名（管理 App + 三夹具，`6d80e5e4/0dcab51c/7c56155a/4cd947a5`），不是业务正式签名。
6. **A10 低磁盘、A13 删除期 I/O、A15 拔卡/不支持提供方**：本机无法构造，按 m00818 授权降级并在证据里标注。
7. **A54 的镜像**：用本机 mock 的 `/mirror` 前缀模拟镜像，不是真实 hf-mirror；真实 hf-mirror 目前对 HF 是 308 跳回上游，接进来也只证明「可配置」，不证明加速。
8. **A55 的全盘权限**：测试机 MIUI 丢弃 `appops set MANAGE_EXTERNAL_STORAGE allow`，只验了未授权回落；真实路径分支需按 `docs/all_files_permission.md` 手动授权后确认。

## 三、要补齐才能叫「PRD 完成」

按依赖顺序：

1. **§9.1 剩余四项输入**（业务方给）：包名与最低版本/签名、真实模型清单与 SHA-256、HTTPS 端点、品牌与网络策略。
2. **真实 App 接入 + 真实模型重跑 A02/A06/A07/A16/A17**（阶段 3 入场条件）。
3. **真实模型上的缓存预算表**（§9.1 第五项的业务机型部分）。
4. **业务正式签名上的 A20 回归**（阶段 4 入场条件）。
5. **遥测上报端**（§7.2 服务端聚合，PRD 未给协议，本期内置为本地缓冲）。
6. **云盘/虚拟提供方单文件导入**（§2.1，产品已决定搁置）。
7. **多 ROM 的全盘权限验证**（MIUI 之外至少再一台 AOSP/ColorOS），以及授权后零拷贝的真机证据。
8. **真实镜像加速的选型**（hf-mirror 当下不是缓存副本；要么自建对象存储，要么等镜像服务变化）。

## 四、结论

- 作为**内测版本**：P0 主体、§8 验收矩阵、CI 与自动发布都已落地，可以给业务方试用并进入接入试点。
- 作为**PRD 全量完成**：还差阶段 3/4、业务正式签名回归、遥测上报端，以及 §9.1 的 4 项外部输入；这些都不由我们单方面决定。
- 不存在「已完成但无证据」的条目：每条标注完成的都有 `docs/acceptance/evidence/` 下的记录。

## 五、增量（beta.7 → beta.15）

- **beta.7**：CI 与 tag 自动发布落地；消费方独立工程验证 AAR 可编译引用。
- **beta.8**：ReleaseKite 应用内更新 + 主题三态（A39/A40）；六页 Native 风格重构；品牌图标。
- **beta.9**：edge-to-edge 修状态栏、深色色带；仓库瘦身脚本（4.0 G → 32 M）。
- **beta.10**：原生句柄 `nativeFd/nativePath/nativeStream`、`openFile`、`ensure(onProgress)`、缓存按文件取；A41–A44。
- **beta.11**：`files[].urls` 有序多源切源（A45–A47）。
- **beta.12**：`Auto` 无持久授权时显式 `AUTH_REQUIRED`，不再静默落私有（A48）。
- **beta.13**：多库注册表 + `models.policy.json`（A49–A52）。
- **beta.14**：稳定发布签名（项目专用 release 钥匙 + CI Secrets），应用内更新从此可覆盖安装。
- **beta.15**：HF 清单生成器（A53）、镜像回落（A54）、鉴权头（A56）、全盘零拷贝（A55，默认关闭）。

## 六、编号说明：A21 跳号

验收编号从 A01 顺序排到 A20 之后，锁语义的补充用例直接用了 A22。**A21 从未定义过**，
既不是失败也不是待补；`docs/acceptance/evidence/` 里不存在 A21 目录，`run_case.py --list`
也不会列出它。保留空号而不是回填，是为了让历史证据与文档里的编号对得上——回填会让
A22 之后所有引用错位。
