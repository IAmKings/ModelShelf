# Feature Design

status: approved   # 用户已在计划评审时批准分阶段方案
execution_lane: standard

## 目标与非目标

### 目标（Goals）
- 交付 `:sdk`（AAR）：在**用户授权的 SAF 共享目录**上实现模型包的
  查询 / 订阅 / 落盘 / 校验 / 加载 / 删除 / 诊断，并保证多 App、多进程、可中断、可恢复。
- 交付 `:app-manager`：中心管理 App，负责存储位置配置、模型清单、下载与校验、删除、诊断导出。
- 交付两个独立签名的夹具 App（`:fixtures:alpha` / `:fixtures:beta`），作为 A01–A20 的可执行证据载体。
- 产出 `dist/v0.1.0-beta.1/`（AAR + APK + SHA256SUMS）与 tag，并把 A01–A20 的证据索引留在仓库内。

### 非目标（Non-goals）
- 不接入真实业务 App（四个业务方接入留下一期，届时只换依赖坐标与模型清单）。
- 不实现模型推理引擎本身：夹具里的推理替换为「按文件头 + 哈希读一遍 payload」的等价校验，
  仅对 sensevoice 真实小模型做一次引擎外冒烟。
- 不做云端发布/审核后台、不做账号体系、不做跨设备同步。
- 不支持 SAF 之外的直连路径（`/sdcard/...` 直写、`MANAGE_EXTERNAL_STORAGE`）；这是契约外的降级路径，
  一旦探测到必须返回 `UNSUPPORTED_STORAGE` 而不是「先试试看」。

## 需求拆解与实现方案

### 涉及模块与边界

| 模块 | 类型 | 依赖 | 边界职责 |
| --- | --- | --- | --- |
| `:core` | Kotlin/JVM | 无 | 内容标识（排序 + RFC 8785 + SHA-256）、ModelRef、错误码、状态机、目录布局常量。纯函数，可在 JVM 穷举测试 |
| `:sdk` | Android Library | `:core` | 授权与探测、SAF 文档操作、锁、传输、提交、校验、加载句柄、兼容缓存、导入、诊断 |
| `:app-manager` | Android App | `:sdk` | 六页 UI + 前台下载服务 + 诊断导出 |
| `:fixtures:alpha` `.beta` | Android App | `:sdk` `:testing` | 验收场景驱动：下载/命中/离线加载/并发/故障注入 |
| `:testing` | Android Library | `:core` `:sdk` | 合成模型生成器、平台能力探针、验收辅助不放发布依赖图 |

模块间只通过 `:core` 的数据类型与 `ModelLibrary` 接口通信；`:sdk` 不反向依赖 App 层。

### 存储契约与目录布局

默认位置：`Documents/ModelLibrary`（`SdkContract.DEFAULT_BRAND_DIR`），用户可在管理 App 内更换（A05）。
`StorageSelection` 三态：`SharedTree(uri)` / `AppPrivate` / `Auto`；`Auto` 的规则是
「已有持久授权 → 用它；否则 AppPrivate」，并在 `diagnose()` 里如实报告实际落点，绝不假装共享。

库根布局（与 PRD §4.2 一致）：

```text
<root>/
  sdk-library.json          # 库身份与环境指纹：libraryId、schemaVersion、createdAt、品牌目录名
  sdk-library.lock          # 库级独占锁（元数据读写时持有）
  locks/<packageDigest>.lock# 包级锁：独占=写入/提交/删除，共享=读取加载
  packages/<packageDigest>/
    manifest.json           # 包清单：files[]（path/size/sha256）、entry、engine、compatVersion
    payload/                # 实体文件
    ready.json              # 最后写；存在即「已发布」
    delete.pending          # 删除进行中的标记
  staging/<packageDigest>/
    download.json           # 双槽检查点（slot A / slot B + generation）
    payload/                # 未完成的数据
```

可见性规则（A09/A10 的判据）：`ready.json` **最后写**且写完后 `fsync`；任何一步失败都不得产生
`ready.json`。读取方只认「`ready.json` 存在 + manifest 可解析 + 摘要匹配」，三者缺一即视为未就绪，
不允许「文件看起来够大就当成功」。

### 数据模型与内容标识

- `ModelRef(modelId, compatVersion, packageDigest)`；`packageDigest` 是包的**内容标识**，
  由 manifest 中所有文件的 `(path, size, sha256)` 按 `path` 升序排列后经 RFC 8785 规范化，
  再取 SHA-256。
- 同一个 `packageDigest` 只允许存在一份实体：并发写入由 `locks/<digest>.lock` 收敛（A07）。
- `compatVersion` 参与 `ModelRef` 但不参与目录名：两个 `compatVersion` 可能指向同一份字节，
  此时共用 `packages/<digest>`（A11 要求两版本并存可读）。
- 规范化实现放在 `:core`：受控数据形态（对象/字符串/整数/布尔/数组/null），
  按 RFC 8785 的键排序与转义规则手写输出，不引第三方序列化库；单测覆盖 Unicode 转义、
  负数、空对象/空数组、键排序稳定性。

### 锁协议

两把锁，粒度不同：

| 锁 | 文件 | 模式 | 保护对象 | 持有时间 |
| --- | --- | --- | --- | --- |
| 库锁 | `sdk-library.lock` | 独占 | `sdk-library.json` 的读改写、库级迁移、清理 | 毫秒级 |
| 包锁 | `locks/<digest>.lock` | 独占写 / 共享读 | staging→packages 的提交、删除、加载句柄 | 写=整个过程；读=打开句柄期间 |

获取顺序固定为「库锁 → 包锁」，禁止反向，避免死锁。包锁用 `tryLock` 而非阻塞 `lock()`：
拿不到就立刻返回 `BUSY`，由上层决定等待或让用户重试（A07/A12 要求可解释、不静默排队）。

T1 已实测（`docs/acceptance/evidence/T1/README.md`）：
- FUSE 上共享锁/独占锁语义完整，跨进程生效，持锁进程死亡由内核释放。
- 共享锁必须用**可读通道**包裹 PFD，独占锁用**可写通道**；同一进程内同时持有同一文件两种锁会抛
  `OverlappingFileLockException`，实现里按「先释放再取」处理。
- 锁文件本身通过 `DocumentsContract.createDocument` 创建，之后只用 PFD 打开，不重命名。

### 传输与续传

`ensure(modelRef, source, policy)` 的主流程：

1. 取包锁（独占）→ 若 `ready.json` 已存在且摘要匹配 → 直接返回 `Ready`（A02：0 字节网络）。
2. 读 `staging/<digest>/download.json`：双槽交替写入，每个槽带 `generation`、`bytesWritten`、
   `sha256Prefix`、`etag`、`lastModified`；启动时取 `generation` 较大且校验通过的一槽。
3. 用 `HttpURLConnection` 带 `Range: bytes=<offset>-` 与 `If-Range: <强 ETag>` 请求：
   - `206` 且 `Content-Range` 起点匹配 → 追加写；
   - `200` → 服务端不支持续传，**从 0 重写**并记录「服务端忽略 Range」；
   - `416` → 检查已完成长度，若等于总长则直接进入校验，否则丢弃检查点重来；
   - `Content-Range` 起点不匹配 → 丢弃检查点重来（A09 的坏 206）。
4. 每写入一个分块（默认 1 MiB）更新检查点（写另一槽，不覆盖当前有效槽）。
5. 全部写完 → 逐文件校验 SHA-256 → 写 `manifest.json` → `fsync` → 最后写 `ready.json`。
6. 失败路径保留检查点（`TRANSFER_FAILED`），下次同 `ModelRef` 的 `ensure` 自动续传（A08）。

`policy` 显式控制：`allowMeteredNetwork`、`requireCharging`、`maxBytes`（默认不限制）。
网络被策略禁止时返回 `NETWORK_DISALLOWED`，不发起请求（A16 要求网络 0 字节）。

### 删除与清理

- `delete(ref)`：取包锁独占 → 若已有加载句柄占用 → `BUSY`（A12）；否则写 `delete.pending`，
  删 `ready.json` → 删 payload → 删 manifest → 删 `delete.pending`。
- 删除过程中任何 I/O 错误 → 保留 `delete.pending`，返回 `CLEANUP_PENDING`；下次 `delete` 或
  `diagnose` 时重试清理（A13）。`delete.pending` 存在期间该包对读取方视为不存在。
- 孤儿 `staging/` 目录（无 `download.json` 或超过 7 天）在库锁内清理，不阻塞主流程。

### 加载与兼容缓存

- `openModel(ref)` 在**共享**包锁下打开 `payload/<entry>` 的 PFD，返回
  `ModelHandle(pfd, descriptor)`；句柄生命周期内保持共享锁，`close()` 释放（A12 的判据）。
- 全量完整性校验只在 `verify()` 或首次 `ensure` 后执行；`openModel` 做「大小 + 头部哈希采样」，
  避免每次加载都读 440MB（A16 的稳态带宽判据）。
- 兼容缓存（A16/A17）：当业务 App 需要「按路径访问」而 SAF 只提供 FD 时，在
  `AppPrivate/cache` 下链接或复制，并**显式标记为兼容路径**：`diagnose()` 报告新增字节数，
  不把它算作共享副本。

### 旧文件导入

`importLegacy(source)` 支持三态（A17）：
1. `AlreadyCurrent`：来源摘要与目标 `packageDigest` 相同 → 不写任何字节；
2. `Imported`：来源完整且校验通过 → 复制进 staging → 走与下载相同的提交序列；
3. `Rejected`：来源缺失/摘要不符/清单损坏 → `HASH_MISMATCH` 或 `MODEL_MISSING`，原始文件不动。

导入只读源目录，不在源目录里留任何标记文件（A18 的「无关文件不动」）。

### 错误模型与状态

单层密封错误类型 `LibraryError(code, message, retryable, cause)`，`code` 取自 15 个稳定码
（`SdkContract.errorCodes`）。UI 只依据 `code` 决定文案与可重试按钮，不解析 message。
存储状态 `StorageStatus` 由探测得出（`UNCONFIGURED` / `AUTH_REQUIRED` / `UNAVAILABLE` /
`UNSUPPORTED` / `AVAILABLE`），探测项包括：URI 可解析、权限可读、可创建/删除临时文件、
剩余空间可读（A15）。

### 中心 App 六页

1. 概览：当前存储位置、已就绪包数、占用空间、最近一次诊断结论；
2. 存储位置：`SharedTree` / `AppPrivate` / `Auto` 三选一 + 目录选择 + 切换确认（A05）；
3. 模型列表：按 `ModelRef` 聚合，展示 `READY / PARTIAL / MISSING / DELETING / ERROR`；
4. 包详情：manifest 摘要、文件清单、`verify()` 结果、删除按钮（含 `BUSY` 解释）；
5. 诊断：`diagnose()` 结构化结果 + 一键导出（脱敏，A19）；
6. 关于：SDK 版本、schemaVersion、错误码索引。

下载放在前台服务里，带进度通知；下拉通知可回到包详情（A05 的「旧任务只落旧目录」需要它）。

### 验收夹具

- alpha：首选下载者、可发飞行模式、可卸载；beta：后装者、命中已有包、离线冷启动；
- 两者都能：读 `LibraryOpenResult`、`ensure`、`openModel`、`verify`、导出诊断；
- 夹具 UI 只是按钮矩阵 + 结果文本，不做产品化设计——它的价值在于可被脚本和人工重复触发。

## 契约变更

新增公开面（`:sdk`）：

```kotlin
object ModelLibrarySdk {
    fun open(selection: StorageSelection): LibraryOpenResult
}
interface ModelLibrary {
    val location: StorageLocation
    suspend fun query(ref: ModelRef): PackageState
    fun observe(ref: ModelRef): Flow<PackageState>
    suspend fun ensure(ref: ModelRef, source: ModelSource, policy: TransferPolicy = TransferPolicy()): EnsureResult
    suspend fun import(ref: ModelRef, source: LegacySource): ImportResult
    fun openModel(ref: ModelRef): ModelHandle
    suspend fun list(): List<PackageState>
    suspend fun verify(ref: ModelRef): VerifyResult
    suspend fun delete(ref: ModelRef): DeleteResult
    suspend fun diagnose(): DiagnosticReport
}
```

`ModelHandle` 暴露 `entryName`、`descriptor`（大小/摘要/引擎元数据）、`fileDescriptor`、
`close()`。所有同步阻塞操作都在 `Dispatchers.IO` 内执行。

## 关键技术选型与取舍

- **SAF 树 + FUSE 上的 FileLock**（已由 T1 证实）：比自建「独占文档 + 心跳」简单且无陈旧锁问题，
  进程死亡由内核回收。代价：共享锁需可读通道，且某些第三方 DocumentsProvider 可能不支持锁——
  这类提供方在探测阶段就会被判为 `UNSUPPORTED_STORAGE`，而不是运行时随机失败。
- **`org.json` + 手写 RFC 8785**：需求只要规范化，不需要通用序列化框架；避免引入依赖，
  也让 `:core` 保持纯 JVM。代价：需自己保证转义与排序正确，用表驱动单测兜住。
- **`HttpURLConnection`**：原生支持 Range/If-Range/206，零依赖。代价：没有连接池与重试策略，
  自己实现两档超时与重试上限。
- **无 DI 框架**：模块数少，手写装配比引入 Hilt 更省，且不让 SDK 把 DI 依赖传染给使用方。
- **检查点双槽**：单槽在「写入检查点途中被杀」时会留下半个 JSON；双槽 + generation 让恢复时
  总能拿到上一个有效状态（A10 的进程杀）。
- **合成模型 + 真实小模型**：440MB/150MB 用确定性合成包验证搬运与恢复路径；
  真实 sensevoice 小模型验证「非合成数据的清单与哈希链路」，两者互补。

## 验证计划

1. `./gradlew check`：`:core` 单测（内容标识、状态机、错误映射）+ lint。
2. `./gradlew :sdk:connectedDebugAndroidTest`：真机 instrumented——目录布局、锁语义、
   续传恢复、提交原子性、删除与 `CLEANUP_PENDING`、导入三态。
3. `python3 scripts/mock_server.py --port 8080` + `adb reverse tcp:8080 tcp:8080`：
   故障模式覆盖 `ranged-200 | bad-206 | range-416 | hash-mismatch | slow | drop-after-bytes`。
4. `scripts/acceptance/run_case.py A0x`：逐条驱动夹具 + 采集 logcat/服务端日志/磁盘快照，
   结果写入 `docs/acceptance/evidence/A0x/`。
5. 发布前 `python3 scripts/verify_release_apk.py` 校验签名与版本号，`scripts/collect_dist.sh` 产出
   `dist/v0.1.0-beta.1/` 与 `SHA256SUMS`。

每条验收项的证据要求：执行命令、原始日志摘录、结论、已知限制。缺证据不得标记通过；
设备物理限制（仅一台 Android 14 设备）在证据里显式写成「未覆盖机型范围」。

## 风险与回滚

1. **第三方 DocumentsProvider 不支持锁或随机写**：探测阶段判 `UNSUPPORTED_STORAGE`，
   并在诊断报告里给出提供方包名；不做静默降级。
2. **低磁盘**：写入前查 `StatFs`，预留 manifest 与检查点空间；空间不足返回 `INSUFFICIENT_SPACE`
   且不留下可被误认为完整的包。
3. **进程在提交临界区被杀**：`ready.json` 最后写 + 双槽检查点保证「要么看不见，要么完整」。
4. **真实业务 App 的签名与目录授权差异**：一期已用两个不同签名的夹具覆盖；真实接入时复用同一套
   探测与指引，不改协议。
5. 回滚：`:sdk` 与 `:app-manager` 各自独立版本 tag；协议层加 `schemaVersion`，
   遇新格式旧 SDK 返回 `SCHEMA_UNSUPPORTED`（A20），不尝试猜测解析。

## 人审检查点
- [x] 需求拆解完整，实现方案清晰
- [x] 设计已获用户确认（计划评审通过，status=approved）
- [x] T1 平台能力结论已用真机证据支撑（`docs/acceptance/evidence/T1/`）
