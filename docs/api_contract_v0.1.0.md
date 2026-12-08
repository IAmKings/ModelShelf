# SDK 公开契约冻结（v0.1.0-beta 线）

面向接入方与审计：这份文档说明「哪些东西一旦发布就不能随便动」、「怎么自查」，
以及当前基线在哪。

## 1. 契约面

只有两个包算公开面，其余（`com.modelshelf.sdk.internal.*`、`store.*`）是实现细节：

| 类型 | 作用 |
| --- | --- |
| `ModelLibrarySdk` | 唯一入口：`version`、`open(context, selection, confirmForeign, confirmIdentity)` |
| `ModelLibrary` | 会话门面：`query/observe/ensure/import/openModel/list/verify/delete/diagnose/close` |
| `LibraryOpen` | 打开结果：`Ready` / `Rejected` / `RequiresConfirmation` |
| `LegacySource` | 旧目录导入来源 |
| `TransferControl` | 进程内暂停/继续开关 |

`com.modelshelf.core` 里的数据类型（`ModelRef`、`PackageState`、`EnsureResult`、`LibraryError`、
`ErrorCode`、`StorageSelection`、`StorageStatus`、`TransferPolicy`、`EngineInfo`、`TaskState`…）
出现在上述签名里，因此同样受冻结约束。

## 2. 冻结规则

1. **只增不改**：已有类型、方法、参数名、返回类型不得删除或改语义；新增方法必须有默认实现
   （Kotlin 接口默认方法），新增构造参数必须给默认值，新增枚举值只追加在末尾。
2. **错误码稳定**：`ErrorCode` 十五个值已冻结，顺序即文档顺序；新增错误码只能追加。
3. **JSON 前向兼容**：`sdk-library.json` / `manifest.json` / `ready.json` / `download.json`
   的 `schemaVersion` 语义是「不高于支持版本可读」；新增字段必须可缺省。
4. **破坏性变更**只有一种合法形式：主版本号 +1（`0.x` 阶段提前与接入方书面确认），
   并同步更新基线。
5. **内部实现不承诺**：`internal` 包、类名、文件布局细节不属于契约。

## 3. 自查方式

```bash
./gradlew :sdk:assembleRelease
python3 scripts/verify_public_api.py          # 与基线比对，少一行即失败
python3 scripts/verify_public_api.py --update # 有意新增后重新冻结，需要评审
```

脚本用 `javap -public` 直接读 AAR 里的字节码，避免源码扫描对默认参数、`internal`、
`@JvmOverloads` 的误判。基线在 `docs/api/public_api.txt`（当前 94 行）。

新增行会被打印但**不算失败**；删除或改签名会列出差异并返回非零，CI 里直接拦住。

## 4. 版本与兼容矩阵

| 版本 | 契约变化 | 兼容性 |
| --- | --- | --- |
| 0.1.0-beta.1 | 首版 | — |
| 0.1.0-beta.2 | 新增 `TransferControl`、`EnsureResult.Paused`、`ModelLibrary.ensure(control)` | 旧调用方省略参数即可，源码兼容 |
| 0.1.0-beta.3 | 无签名变化（行为：坏 206 不再重试） | 二进制兼容 |
| 0.1.0-beta.4（计划） | 新增 `LibraryOpen.RequiresConfirmation`、`open(confirmForeign, confirmIdentity)`、`openModel(ref, requirements)`、`DiagnosticReport.taskStates`、`query`/`verify` 的指纹字段 | 新参数均有默认值；`when` 穷举调用方需处理新分支（Kotlin 会编译报错，属预期的显式适配） |

## 5. 接入方需要做的事

- 处理 `LibraryOpen.RequiresConfirmation`：展示「目录里有无关内容，是否继续」，确认后
  用 `confirmForeign = true` 重开。
- 处理 `LibraryOpen.Rejected`：按 `error.code` 渲染指引，不要只弹「打开失败」。
- 升级 SDK 时跑一次接入方的编译与 `scripts/verify_public_api.py`。

## 变更登记

| 版本 | 变更 | 类型 |
| --- | --- | --- |
| 0.1.0-beta.4 | `LegacySource` 由 `data class(treeUri)` 改为 `sealed interface`（`SharedTree` / `AppPrivate`）；`import` 增加 `deleteSourceAfterImport` 默认参数 | Beta 内破坏性变更（预发布阶段允许，已在此登记） |

### beta.4 之后的增量（只增不改）

- `DiagnosticReport` 新增 `sharedBytes`（共享库已发布包总字节）与 `cacheBytes`（本 App 兼容缓存占用），默认值 0，旧调用方无需改动。
- `CachePolicy.isFresh(lastUsedAtMillis, nowMillis)`：TTL 判定成为公开纯函数；`ModelCache` 命中条件变为「contentId 一致 + 未过 TTL + 每个缓存文件大小与清单一致」，命中失败会重建而不是信任旧副本。
- 路径引擎通路：`ModelLibrary.cache(ref, CachePolicy(enabled = true, …))` 返回 `CacheResult.Ready(path, bytes, reused)`，`path` 指向私有 `model-cache/<digest>/payload/`，可直接交给只认文件路径的引擎；默认仍关闭。

### beta.5 之后的增量（只增不改）

- `ModelLibrary.cache(ref)` 新重载：按体积自动决定是否缓存。规则见 `CachePolicy.forModel(modelBytes, availableBytes)`：
  模型 > 64 MiB 且可用空间十分之一装得下一个模型时开启，上限 `min(2 × 模型字节, 可用空间 × 10%)`，TTL 7 天；
  否则返回 `CacheResult.Disabled`，一个字节都不写。原 `cache(ref, policy)` 行为不变，显式策略优先。
- 依据：`docs/engine_measurement_v0.1.0.md`（ONNX Runtime 1.29.0，silero-vad 1.8MB 与 sensevoice 239MB 的冷/热实测）。

## beta.10 增量（只增不改）

接入方 issue #1–#3 的落地，均为新增方法/可选字段，老调用方无需改动：

| API | 语义 |
| --- | --- |
| `ModelHandle.nativeFd(): Int` | 新开一个只读描述符并把偏移归零；生命周期跟句柄，`close()` 时一并关闭 |
| `ModelHandle.nativePath(): String` | `/proc/self/fd/<fd>`；**不可重开时抛 `IO_ERROR`**（SAF/FUSE 常见），提示改用 `nativeFd()` |
| `ModelHandle.nativeStream(): InputStream` | 从 0 开始的一份新流，由调用方关闭 |
| `ModelLibrary.openFile(ref, relativePath)` | 打开清单里任意已声明文件（多文件模型取 `tokens.txt` 等），路径必须精确匹配 |
| `ModelLibrary.ensure(ref, source, policy, control, onProgress)` | 新增 5 参重载；`onProgress` 在 IO 线程按 1 MiB/切换文件节流回报 |
| 清单 `files[].url` | 可选绝对地址；`path` 仍是相对路径与内容标识输入。仅 `https`，`http` 只允许回环主机；拒 userinfo/fragment |

`packageDigest` 的输入仍是 `path + size + sha256`，URL 不参与摘要，因此换 CDN 不需要重建引用。

## beta.11 增量（issue #4，多源）

| 类型 | 变更 | 兼容性 |
| --- | --- | --- |
| `ModelFile` | 新增 `urls: List<String> = emptyList()`（`url` 保留） | 只增；`contentId()` 不含地址 |
| `FileSources` | 新增 `candidates(...)`；`resolve(...)` 保留 | 只增 |
| `TransferProgress` | 新增 `sourceIndex`/`sourceCount`（默认 1/1） | 只增 |

> 说明：给 Kotlin data class 增参数会改变编译器生成的 `copy$default` 描述符，预编译的旧调用方
> 需要重新编译；源码级兼容（位置参数仍可用、命名参数不受影响）。0.x 阶段接受这一处基线更新，
> 1.0 之后同类改动必须走主版本 +1。

## beta.11 之后的行为变更（不涉及签名）

- `StorageSelection.Auto`：只恢复已持久化的共享目录授权；没有授权时 `ModelLibrarySdk.open` 返回
  `LibraryOpen.Rejected(status = AUTH_REQUIRED, error.code = DIRECTORY_AUTH_REQUIRED)`，
  message 明确提示「选择目录并 takePersistableUriPermission，或显式使用 AppPrivate」。
  此前 Auto 会静默回落到 `filesDir/ModelLibrary`，这是行为破坏（调用方若依赖回落需改成显式 `AppPrivate`）。
- 公开方法签名、错误码集合与 `packageDigest` 算法均未变化。

## 能力边界（beta.12 之后，属于契约的前提，不是可选项）

- **共享的是实体，不是进程地址空间**：`packages/<digest>/` 跨 App 共享一份；任何需要文件路径的
  引擎都要在自己的沙箱里物化一份，SDK 不承诺「多 App 只占一份磁盘」。
- `nativeFd()`/`nativeStream()` 提供的是 `content://` 之上的访问能力；`nativePath()` 只在存储
  提供方允许重开 `/proc/self/fd` 时可用，SAF/FUSE 上会显式抛 `IO_ERROR`（A41 证据）。
- 跨 App 的公共文件路径在分区存储下不存在；`MANAGE_EXTERNAL_STORAGE` 不在支持范围内。
- 持久授权归属调用方 App：丢失后 `Auto`/`SharedTree` 返回 `AUTH_REQUIRED`，数据仍在共享目录，
  重新授权即可零网络复用。SDK 无法替调用方代持授权。

## beta.13 增量：共享模型策略

- `ModelLibrary.policy(): ModelPolicy?`：读库根 `models.policy.json`；不存在/解析失败 → `null`；
  `schemaVersion` 高于支持值 → `SCHEMA_UNSUPPORTED`。
- `ModelLibrary.savePolicy(policy): Boolean`：库锁内原子写，实现填充 `updatedAtMillis`/`updatedBy`。
- `ModelPolicy(schemaVersion, updatedAtMillis, updatedBy, models)`、
  `ModelRule(enabled, defaultCompatVersion, mirrors)` 位于 `:core`。
- **不强制**：策略是事实，不是开关；`ensure`/`openModel` 不读取它做拒绝。

## beta.13 之后的增量：镜像与鉴权

- `ModelRule` 增 `preferMirror: Boolean = false`（默认镜像只作回落；`true` 则镜像优先）。
- `ModelSource` 增 `headers: Map<String, String> = emptyMap()`，仅用于 HTTP 请求，不落盘、不进日志。
- `FileSources.candidates(manifestUrl, path, urls, url, mirrors = emptyList(), preferMirror = false)`：
  镜像按 `host+前缀 + 原路径` 展开，非法项保留为 `Rejected`，重复地址去重。
- 行为：4xx（429 除外）不重试直接切源；长度/摘要不符丢弃该源；全失败聚合 `TRANSFER_FAILED`。
- `SafPathStore` 对「目录被外部删除」的查询异常（`IllegalArgumentException: Missing file for ...`）
  统一视为不存在，不再让会话崩掉（`A54` 踩到）。

## P4 增量：全盘权限零拷贝（默认关闭）

- `ModelLibrarySdk.open(context, selection, confirmForeign, confirmIdentity, allowAllFilesPath = false)`。
- `ModelHandle.nativePath()` 在 `allowAllFilesPath` 且系统已授权时返回真实绝对路径；否则仍可能抛
  `IO_ERROR`（提示改用 `nativeFd()`）。
- `ModelLibrary.cache()` 在真实路径可用时返回 `CacheResult.Ready(path = 包目录, reused = true)`，
  不再复制；`Ready.file(rel)` 语义不变（`path/payload/rel`）。
- `core.AllFilesPath`：`relativeRootOf(treeDocId)` 与 `resolve(relativeRoot, path, base)`，纯函数，
  拒绝越界与 `Android/data`。

## beta.16 之后的增量：路径访问

| 成员 | 说明 | 兼容性 |
| --- | --- | --- |
| `ModelLibrary.pathFor(ref, files, onProgress)` | 取可直接喂给路径型引擎的绝对路径；有全盘权限零拷贝，否则复制子集 | 新增默认方法，旧实现返回 `Disabled` |
| `ModelLibrary.pathRequirement(ref, files)` | 复制前的预估（字节数、是否需要复制、是否已有缓存） | 新增默认方法，返回 `null` |
| `PathResult`（`Shared`/`Copied`/`NeedsSpace`/`Unavailable`/`Disabled`） | 路径来源与失败原因；`NeedsSpace` 是数据不是异常 | 新增类型 |
| `PathRequirement(bytes, files, allFilesAvailable, cacheReady, wouldCopy)` | 供界面提前提示 | 新增类型 |

`pathFor` 复制的是 `:core` 缓存目录里的副本，不改变共享库实体，也不影响 `openModel`/`cache`
的既有语义。

## beta.20 增量（issue #5/#6）

| 变化 | 说明 |
| --- | --- |
| `LibraryOpen.RequiresIdentityConfirmation(location, storedLibraryId, currentLibraryId)` | 库身份变化不再混在 `Rejected(DIRECTORY_UNAVAILABLE)` 里；确认后带 `confirmIdentity = true` 重开 |
| `LibraryConfirmation.ForeignEntries / IdentityChanged` | 交给 `openWithConfirmation` 的确认描述，只含对外标识 |
| `ModelLibrarySdk.openWithConfirmation(context, selection, onConfirm)` | suspend；内部复用同一个 `selection` 重试，最多 2 次；拒绝时原样返回 `Requires*` |
| `ModelLibrary.open` 语义 | 不变；`DIRECTORY_UNAVAILABLE` 现在只表示目录不可达 |

兼容性：二进制兼容，`open(...)` 的四个重载都保留。**源码级注意**：`LibraryOpen` 是 sealed
interface，新增 `RequiresIdentityConfirmation` 后，调用方若对 `when` 做穷举且没有 `else`，
升级时会编译失败——补一个分支或 `else` 即可，这是 Kotlin sealed 类型的固有行为，不是运行期破坏。

## beta.20 之后的增量：私有库迁移

| 新增 | 形态 | 说明 |
| --- | --- | --- |
| `ModelLibrary.migratePrivate(context, policy, onProgress)` | 新增默认方法 | 返回值 `MigrationSummary`；默认返回空摘要（兼容第三方实现） |
| `ModelLibrary.migrations()` | 新增默认方法 | 返回值 `List<MigrationRecord>`；默认空列表 |
| `ModelLibrarySdk.open(...)` | **行为变化** | 打开共享库后会在后台自动尝试一次迁移；失败只记日志 |

`migrations/` 目录进入 `LibraryLayout.rootEntries`，因此根目录里它能和别的内容区分开。

## 0.1.1 之后的增量：可升级位置

| 新增 | 形态 | 说明 |
| --- | --- | --- |
| `ModelLibrary.pendingSharedUpgrade()` | 新增默认方法 | 私有库 + 有共享写授权时返回 `StorageLocation`，否则 `null`；不返回 URI |

## 0.1.1 之后的增量：默认位置

| 新增 | 形态 | 说明 |
| --- | --- | --- |
| `DefaultLocation`（core） | 新公开对象 | `BRAND_DIR`/`RELATIVE_DIR`/`treeUri(volume)`/`filePath(volume)`/`describe(volume)` |
| `ModelLibrarySdk.openSharedAtDefaultPath(context, volume, confirmForeign)` | 新重载 | 仅全盘权限可用；返回常规 `LibraryOpen` |

## 0.1.3 行为细化：Broken 的错误码

包目录存在但**清单缺失**或**发布标记缺失**时，`query` 返回 `Broken`，错误码为
`MODEL_MISSING`（此前统一是 `HASH_MISMATCH`），message 区分两种缺失：

- 「发布标记存在但清单缺失：目录可能被外部删除或篡改」
- 「清单存在但发布标记缺失：上次提交未完成」

两者都能被 `ensure` 重下修复；`HASH_MISMATCH` 仍用于「清单/发布标记的内容标识不符」。

## beta.13 之后的契约增量（迁移评估）

| 新增 | 说明 |
| --- | --- |
| `ModelLibrary.upgradeOffer(): UpgradeOffer?`（suspend） | 只读评估；私有库 + 有效写授权时非空，默认实现返回 `null` |
| `ModelLibrary.migrateToShared(policy, onProgress)`（suspend） | 私有会话内迁移；`onProgress` 复用 `MigrationRecord`，默认返回 `MigrationSummary.None` |
| `core.UpgradeOffer` | `location/models/bytes/alreadySharedBytes/reason` + 派生 `benefitBytes` |

两者都是**新增默认实现**，旧实现无需修改；`pendingSharedUpgrade()` 保留但不再推荐使用。
