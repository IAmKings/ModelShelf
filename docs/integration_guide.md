# SDK 接入指南（一页版）

目标：业务 App 用最少的代码，把模型放到用户授权的共享目录，并稳定读出来。
完整契约见 `docs/api_contract_v0.1.0.md`；示例工程见 `samples/consumer/`。

## 1. 依赖

```kotlin
dependencies {
    implementation("com.modelshelf:modelshelf-sdk:<version>") // api 带入 modelshelf-core
}
```

`<version>` 取 Release 资产或 `mavenLocal()`。`minSdk 26`，Kotlin 2.4.21，compileSdk 37.1，JDK 21。

## 2. 权限

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

存储全走 SAF，**不要**申请 `READ/WRITE_EXTERNAL_STORAGE`。

## 3. 选目录并打开库

```kotlin
// 用户选过一次即可持久授权；之后用保存的 uri 直接打开。
val library: ModelLibrary = when (val result = ModelLibrarySdk.open(context, StorageSelection.Auto)) {
    is LibraryOpen.Ready -> result.library
    is LibraryOpen.Rejected -> error("打不开库：${result.status} ${result.error.code}")
    is LibraryOpen.RequiresConfirmation -> error("目录里有无关文件：${result.foreignEntries}")
}
```

- `Auto`：恢复本 App 已保存的**共享目录授权**；没有授权时返回 `DIRECTORY_AUTH_REQUIRED`，不会再静默落到私有目录。私有目录必须显式传 `StorageSelection.AppPrivate`。
- `StorageSelection.SharedTree(uri)`：显式要求共享目录；没授权会返回 `AUTH_REQUIRED`。
- 首次引导：`ACTION_OPEN_DOCUMENT_TREE` + `takePersistableUriPermission(READ|WRITE)`。

## 4. 确保模型就绪

```kotlin
val ref = ModelRef(modelId = "embedding-large", compatVersion = 1, packageDigest = "<sha256>")
when (val result = library.ensure(ref, ModelSource(manifestUrl, ref.packageDigest), TransferPolicy())) {
    is EnsureResult.Ready -> Log.i(TAG, "就绪 ${result.bytes} 字节，本次网络 ${result.networkBytes}")
    is EnsureResult.Paused -> Log.i(TAG, "已暂停 ${result.bytesWritten}/${result.totalBytes}")
    is EnsureResult.Failed -> Log.w(TAG, "失败 ${result.error.code}：${result.error.message}")
}
```

第二次调用同一版本返回 `networkBytes = 0`（别的 App 下过也一样）。

## 5. 读模型

```kotlin
library.openModel(ref).use { handle ->
    FileInputStream(handle.fileDescriptor).use { input ->
        // 直接读 FD：不复制整包，适合 mmap/引擎按路径或 FD 加载。
    }
    Log.i(TAG, "entry=${handle.entry} size=${handle.sizeBytes} sha256=${handle.sha256}")
}
```

引擎只吃路径时，用 `library.cache(ref)` 拿兼容缓存路径（默认对小模型关闭，见 `CachePolicy.forModel`）。

## 6. 错误处理

| 错误码 | 含义 | 建议 |
| --- | --- | --- |
| `DIRECTORY_AUTH_REQUIRED` | 共享目录授权丢失/被撤销 | 重新走选择器，模型无需重下 |
| `DIRECTORY_UNAVAILABLE` | 目录不可用或库身份变了 | 提示用户确认目录 |
| `UNSUPPORTED_STORAGE` | 提供方不支持文件锁/重命名 | 换目录 |
| `READ_ONLY_DIRECTORY` | 目录只读 | 换目录 |
| `SCHEMA_UNSUPPORTED` | 库格式比 SDK 新 | 升级 SDK |
| `INSUFFICIENT_SPACE` | 峰值空间不足 | 释放空间（按峰值估算，不是包体） |
| `NETWORK_DISALLOWED` | 策略不允许（如仅 Wi-Fi） | 换网络或改策略 |
| `TRANSFER_FAILED` | 网络/协议失败 | 可重试；已写字节保留 |
| `HASH_MISMATCH` | 校验不通过 | 删除后重下，别硬用 |
| `BUSY` | 别的 App/进程正在写 | 稍后重试或观察 `observe()` |
| `NON_SEEKABLE` | 该位置不支持随机写 | 换提供方/目录 |
| `CLEANUP_PENDING` | 删除未完成 | 再次 `delete()` 或 `cleanup()` |
| `IO_ERROR` | 其他 I/O | 记录并重试 |

所有错误都有稳定 `code`，不要按 `message` 分支。

## 7. 常见问题

- **第一次 `open` 就是 `UNAVAILABLE`？** 用户还没选目录。先引导选择，再 `SharedTree` 打开。
- **release 机型上热更新后读不到？** 撤销授权会触发 `ACCESS_LOST`，重新授权即可，数据还在。
- **R8**：SDK 自带 `consumer-rules.pro`；如自定义 keep，保留 `com.modelshelf.sdk.**` 与 `com.modelshelf.core.ModelRef` 的序列化字段。
- **多 App 会不会重复下？** 同一 `packageDigest` 在共享目录只有一份；第二个 App 的 `ensure` 返回 `networkBytes=0`。

## 8. 可运行示例

```bash
./gradlew :core:publishToMavenLocal :sdk:publishToMavenLocal
./gradlew -p samples/consumer :app:assembleDebug
```

示例只通过发布坐标构建，演示打开库、查状态、读 1 MiB 与可选下载。

## 原生引擎怎么接（issue #1/#2）

只接受 fd 的引擎用 `nativeFd()`；需要「每轮都从头读」时再调一次即可（每次返回偏移 0 的新描述符）：

```kotlin
library.openModel(ref).use { handle ->
    val fd = handle.nativeFd()
    nativeEngine.loadFromFd(fd)          // 句柄关闭前有效
}
```

兼容缓存里的文件同样不要再拼字符串：`CacheResult.Ready.file("model.int8.onnx")` 直接给出文件
（`path` 仍是包目录，保留给需要读 `state.json` 的场景）。

原生 loader 只接受路径时用 `nativePath()`。**SAF/FUSE 上该路径可能不可重开**（Android 会拒绝
`/proc/self/fd/<fd>`），此时 SDK 抛 `IO_ERROR` 并提示改用 `nativeFd()`，而不是把一个打不开的
路径交出去；这是实测过的平台限制，不是静默降级。

多文件包（`model.int8.onnx` + `tokens.txt`）用 `openFile`：

```kotlin
library.openFile(ref, "tokens.txt").use { tokens -> /* 读 FD 或流 */ }
```

下载进度不要再轮询 `progresses()`：

```kotlin
library.ensure(ref, source, TransferPolicy(), control = null) { progress ->
    onUi(progress.fraction)
}
```

## 权重放外部 CDN（issue #3）

清单里给文件加可选 `url`，`path` 保持相对路径不变：

```json
{ "files": [
  { "path": "model.int8.onnx", "size": 239233841, "sha256": "c71f0ce0…",
    "url": "https://huggingface.co/csukuangfj/…/model.int8.onnx" }
] }
```

约束：必须是绝对 `https`（本机 mock 可用 `http://127.0.0.1`/`localhost`），不允许带用户名密码或
fragment。`packageDigest` 不含 URL，因此换 CDN/多镜像不需要改 `ModelRef`；校验仍按清单里的
`sha256`。

## 权重放多个源（beta.11）

同一个 `sha256` 可以给多个地址，按顺序尝试，全失败才报错：

```json
{ "path": "model.int8.onnx", "size": 239233841, "sha256": "c71f0ce0…",
  "urls": ["https://github.com/…/model.int8.onnx", "https://hf-mirror.com/…/model.int8.onnx"] }
```

- 4xx 立即切下一个源；5xx/超时按退避重试后切源；
- 下载完整但摘要不符也会切源（镜像污染保护），切源从头下，不复用分片；
- `urls` 不改变 `packageDigest`，已装好的设备不会因为换镜像重下；
- 进度回调里 `sourceIndex/sourceCount` 可显示「正在尝试源 2/3」。

## 11. 磁盘与权限模型：共享解决「重复下载」，不解决「重复占用」

这是接入时最容易误解的一条，先看结论：

| 问题 | 答案 |
| --- | --- |
| 多个 App 能否共享同一份已发布模型 | ✅ 能，`packages/<digest>/` 只有一份 |
| 多 App 能否只占一份磁盘 | ❌ 不能。需要「文件路径」的引擎必须在自己的沙箱里复制一份 |
| 复制之后还要重新下载吗 | ❌ 不用，复制来源就是共享实体，`ensure` 命中 `network=0` |
| 能否给其它 App 一个公共文件路径 | ❌ 分区存储下没有这种路径；`MANAGE_EXTERNAL_STORAGE` 需商店特批，不建议 |

原因：`ACTION_OPEN_DOCUMENT_TREE` 给的是 `content://` 的**访问权**，不是文件系统路径权。
`content://` 不能传给 native 引擎当路径；`/sdcard/...` 对别的 App 的 native 代码不可写。
所以「下载 + 校验通过」与「引擎能加载」是两件事。

### 三种取数方式怎么选

| 引擎能力 | 用法 | 额外磁盘 |
| --- | --- | --- |
| 能吃 fd | `openModel(ref).use { it.nativeFd() }` | 0 |
| 能吃流 / 小模型 | `nativeStream()`，直接喂内存 | 0（模型小时可行；239MB 级别会 OOM） |
| 只吃路径 / 大模型 | `cache(ref)` 或 `nativeStream()` 复制到沙箱 | 每 App 一份模型体积 |

### 推荐的复制写法

```kotlin
// 让 SDK 管理目录、LRU、TTL、空间上限（推荐）
when (val cached = library.cache(ref)) {
    is CacheResult.Ready -> engine.load(cached.file("model.int8.onnx").absolutePath)
    is CacheResult.Disabled -> copyManually(ref)
    is CacheResult.Failed -> report(cached.error)
}

// 自己控制目录时：流式复制，边写边校验，最后写完成标记
val handle = library.openModel(ref)
val target = File(filesDir, "model/model.int8.onnx")
target.parentFile?.mkdirs()
val digest = MessageDigest.getInstance("SHA-256")
handle.nativeStream().use { input ->
    FileOutputStream(target).use { output ->
        val buffer = ByteArray(128 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            digest.update(buffer, 0, read)
            output.write(buffer, 0, read)
        }
    }
}
check(digest.digest().joinToString("") { "%02x".format(it) } == handle.sha256)
```

### 期望的磁盘模型

```
/sdcard/Documents/ModelLibrary/packages/<digest>/   共享实体，1 份（下载一次，多 App 复用）
/data/data/<appA>/files/model/…                      App A 为引擎复制，1 份
/data/data/<appB>/files/model-cache/<digest>/…        App B 用 cache()，1 份
```

卸载某个 App 只会删掉它自己那份；共享实体仍在，重装后重新复制即可，不需要重新下载。

### 权限模型

- 共享目录读取只需要**本 App 自己的** `takePersistableUriPermission`，不需要「所有文件访问」。
- 持久授权属于 App：卸载、清除数据、换签名重装都会丢；丢了以后 `Auto`/`SharedTree` 返回
  `AUTH_REQUIRED`（beta.12 起不再静默回落到私有目录）。
- 丢了授权不等于丢数据：重新选同一个目录即可，`ensure` 会 `network=0` 命中。

## 12. 排障：Manager 看不到共享目录里的模型？

按顺序查三件事，**与 `MANAGE_EXTERNAL_STORAGE` 无关**：

```bash
# 1) 这个 App 还有没有持久授权（空 = 没了，需要重新选目录）
adb shell dumpsys package com.modelshelf.manager | grep -A6 -i UriPermissions

# 2) Manager 当前绑的是哪个目录（opaqueRoot 84aa6d149c333945 = ModelsLibrary）
adb logcat -d -s MANAGER | grep "open status=" | tail -3

# 3) 共享目录里到底有没有包
adb shell ls /sdcard/Documents/ModelLibrary/packages/*/ready.json

# 4) 如果 Manager 绑到了别的目录（例如测试留下的 ModelLibraryAlt）
adb logcat -d -s MANAGER | grep "opaque=" | tail -3
```

常见原因：重装/清数据导致授权丢失；或者上次切过别的目录，prefs 里记的是旧目录，
`openSavedOrAuto()` 会优先用它。两种情况的修法都是「存储位置 → 选择共享目录 → 重新选一次
`Documents/ModelLibrary`」，数据不会重下。

## 13. 共享模型策略（`models.policy.json`）

中心 App 可把一个策略文件写到库根，所有接入方读同一份：

```kotlin
val policy = library.policy()          // 不存在或不可解析 → null
val rule = policy?.rule("sensevoice")  // ModelRule(enabled, defaultCompatVersion, mirrors)
```

- **SDK 不强制**：`enabled=false` 不会让 `ensure` 失败，是否使用由业务自己决定。
- 写入只应由中心 App（或明确的管理者）做；`updatedBy` 会记录包名，`updatedAtMillis` 后写覆盖。
- 结构：

```json
{"schemaVersion":1,"updatedAtMillis":0,"updatedBy":"com.modelshelf.manager",
 "models":{"sensevoice":{"enabled":false,"defaultCompatVersion":1,
                          "mirrors":["https://hf-mirror.com/…"]}}}
```

- 文件在库根、属于库的保留条目，不会被「无关文件」检查误报；删除后 `policy()` 返回 `null`。

## 14. 模型从 HuggingFace 来：生成清单

模型文件可以留在 HF（或 hf-mirror），只需要生成我们格式的 `manifest.json`，再由
`scripts/gen_hf_manifest.py` 写进 `models/index.json`：

```bash
python3 scripts/gen_hf_manifest.py \
  --repo sentence-transformers/all-MiniLM-L6-v2 --revision main \
  --model-id minilm-l6 --compat-version 1 \
  --include "onnx/*.onnx" \
  --engine-name onnxruntime --engine-version 1.29.0 --engine-abi arm64-v8a \
  --out models/minilm-l6/1
```

规则：

- **LFS 文件不下载**：tree API 的 `lfs.oid` 就是 SHA-256，直接写进 `sha256`；90MB 的档也只花一次列表请求。
- **非 LFS 小文件**（config/tokenizer）默认下载一次算 sha256；`--offline` 时直接失败，`--skip-non-lfs` 可跳过。
- 每个文件写 `url`（首选 HF）与 `urls`（HF + hf-mirror，失败回落）；`--no-mirror` 只写一条。
- `contentId` 与 Kotlin 的 `PackageContentId` 一致，跨语言对拍见 `core/.../HfManifestParityTest.kt`。
- gated/private 仓库：`export HF_TOKEN=...`，脚本只把它放进请求头，不写进清单。

生成后照常启动 mock/静态服务器托管 `models/`，`ensure` 会按清单里的 `urls` 逐源下载。

## 15. 镜像与鉴权头

- **镜像默认只作回落**：清单里 `urls` 的顺序就是尝试顺序；`ModelRule.mirrors` 默认追加在原址之后，
  `preferMirror=true` 才提前（`ModelRule.preferMirror`，中心 App 的「共享模型策略」里可写）。
- 镜像地址只换 host/前缀，路径与查询串沿用原地址；非法镜像不会拖垮原址，单独记一条 `Rejected`。
- 切源判定：连接/超时/5xx 退避后切；4xx（429 除外）立即切；长度或 `sha256` 不符丢弃该源、切下一个；
  全部失败给一条 `TRANSFER_FAILED`，message 里逐源列原因。
- **鉴权头**：`ModelSource(manifestUrl, expectedDigest, headers)`；`headers` 只用于 HTTP 请求，
  不进清单、不进日志、不写盘。适合 HF token、私有 CDN 的 Bearer。
- 进度回调的 `TransferProgress.sourceIndex/sourceCount` 可用于显示「源 2/3」。

## 16. 全盘权限零拷贝（可选）

`ModelLibrarySdk.open(..., allowAllFilesPath = true)` 且接入方已拿到 `MANAGE_EXTERNAL_STORAGE` 时：

- `nativePath()` 直接返回 `/storage/emulated/0/...` 的真实路径；`openModel/openFile` 的句柄优先用它。
- `cache(ref)` 不再复制：返回包目录本身（`file(rel)` 仍能拼出 `payload/…`）。
- 拿不到权限的排查与手动授权步骤见 [全盘权限说明](all_files_permission.md)。
- 没有权限时行为与以前完全一致（`nativePath()` 走 `IO_ERROR` 提示改用 `nativeFd()`，`cache()` 正常复制）。

约束：SDK 只探测、不申请权限；`primary:` 之外的卷（SD 卡/OTG）本期不映射；`Android/data` 下拒绝直读；
真实路径是否可用以 `canonical` 边界 + `canRead()` 实测为准。映射规则有 JVM 单测（`AllFilesPathTest`）。

## 17. 引擎只认绝对路径时：`pathFor`

有些推理引擎（ONNX Runtime 的 `createSession(path)`、TFLite 的 `Interpreter(File)`、jieba 词典等）
必须拿到文件系统路径，不接受 `FileDescriptor`。这时用：

```kotlin
// 只复制入口文件，避免为一个 440MB 包复制整包
val result = library.pathFor(ref, files = listOf(manifestEntry))
when (result) {
    is PathResult.Shared -> engine.load(result.path)                 // 有全盘权限，零拷贝
    is PathResult.Copied -> engine.load(result.path)                 // 已复制到 App 私有目录
    is PathResult.NeedsSpace -> showDialog(                           // 空间不够，直接问用户
        "加载模型还需要 ${result.requiredBytes / 1024 / 1024} MB，" +
            "当前可用 ${result.availableBytes / 1024 / 1024} MB")
    is PathResult.Unavailable -> showError(result.error)              // 模型缺失/未就绪
    is PathResult.Disabled -> showError("库未打开或已关闭")
}

// 更早给用户打预防针：不触发复制，只算账
val requirement = library.pathRequirement(ref, files = listOf(manifestEntry))
if (requirement?.wouldCopy == true) {
    // 可以在这里提示「首次加载会复制 X MB」，或引导用户去设置授予「所有文件访问」
}
```

行为约定：

| 条件 | 返回 | 是否复制 |
| --- | --- | --- |
| `allowAllFilesPath = true` 且已获 `MANAGE_EXTERNAL_STORAGE` | `Shared` | 否 |
| 无全盘权限、空间足够 | `Copied`（`reused` 表示命中既有副本） | 是，只复制 `files` 指定的文件 |
| 无全盘权限、可用空间 < 需要 + 8 MB | `NeedsSpace` | 否 |
| 包未就绪 / 清单里没有请求的文件 | `Unavailable` | 否 |

`files = null` 表示整包（多文件引擎常用）。`pathFor` 是阻塞调用，请放在 IO 线程；
`onProgress(已复制, 总字节)` 可用于驱动进度条。返回值里的路径只保证在**当前 App 内**可读，
不要把它写进日志或传给其它 App。

## 18. 打开库时要确认的两件事（推荐写法）

```kotlin
val opened = ModelLibrarySdk.openWithConfirmation(context, StorageSelection.Auto) { confirmation ->
    when (confirmation) {
        is LibraryConfirmation.ForeignEntries -> askUser("这个目录里已有别的文件：${confirmation.entries}")
        is LibraryConfirmation.IdentityChanged -> askUser("目录的库身份变了，继续吗？")
    }
}
when (opened) {
    is LibraryOpen.Ready -> use(opened.library)
    is LibraryOpen.RequiresConfirmation,
    is LibraryOpen.RequiresIdentityConfirmation -> showLater(opened)   // 用户拒绝：保留现场，稍后再问
    is LibraryOpen.Rejected -> showError(opened.error)
    else -> showError(...)   // sealed 类型新增分支时，else 能让你的 when 不被编译打断
}
```

`onConfirm` 可能在任意线程被调用；需要弹窗请自行 `withContext(Dispatchers.Main)`。
不要在持有库锁时调用；`BUSY` 语义不变。

## 19. 默认目录、首次授权与可见性

- **默认目录只是建议**：`Documents/ModelLibrary` 作为系统选择器的初始位置展示，Android 的 SAF 不允许应用预授权一个目录，首次必须由用户点一次「使用此文件夹」，之后持久有效。
- **管理 App 首屏**：未授权或落在私有目录时，第一块就是「推荐：共享目录 · Documents/ModelLibrary」与一键「使用推荐目录」；共享库已就绪时显示「已发布模型 N 个」。
- **私有目录（AppPrivate）的边界**：模型落在 `filesDir`，只有该 App 自己能读；中心 App 看不到，卸载会一起删除。共享目录才是「一份模型、多 App 复用」的形态，私有目录只作无法授权时的兜底。
- **接入方建议**：默认用 `StorageSelection.Auto` 并处理 `AUTH_REQUIRED`（引导用户授权），只有用户明确拒绝共享存储时才用 `AppPrivate`；已落私有库的数据可走 `import(LegacySource.AppPrivate)` 迁进共享库。

## 20. 从私有库迁移到共享库

早期版本把模型下到 App 私有目录时，用户删 App 就丢。现在有两种迁移方式：

1. **自动**：`ModelLibrarySdk.open(...)` 拿到 `SHARED_TREE` 库后，后台调用一次
   `migratePrivate(context)`；搬完删除私有源（`MigrationPolicy.deleteSourceAfterImport=true`）。
   失败只记 `MODELSDK` 日志，不影响「库可用」。
2. **显式**：`library.migratePrivate(context, policy, onProgress)`，返回值
   `MigrationSummary(imported, skipped, failed, bytes)`；`library.migrations()` 读记录。

记录写在共享库 `migrations/<包名>-<digest 前 8 位>.json`，字段含 `packageName/modelId/
compatVersion/digest/state/bytes/totalBytes/error/updatedAtMillis`。跨 App 只能由持有该私有库的
App 发起迁移——沙箱不允许别的 App 读你的 `filesDir`；中心 App 能看到的只是共享库里的记录。

```kotlin
val lib = (ModelLibrarySdk.open(ctx) as LibraryOpen.Ready).library
val summary = lib.migratePrivate(ctx)      // imported=1 skipped=0 failed=0 bytes=66048
lib.migrations().forEach { println("${it.packageName} ${it.modelId} ${it.state}") }
```

## 21. 私有库 + 已有共享授权时的升级提示

如果 App 旧版本一直用 `AppPrivate` 下载，但用户其实已经给过共享目录授权，可以这样提示一次：

```kotlin
val open = ModelLibrarySdk.open(ctx, StorageSelection.AppPrivate)
val lib = (open as? LibraryOpen.Ready)?.library ?: return
lib.pendingSharedUpgrade()?.let { target ->
    // target 只有 kind/displayName/opaqueRootId，没有 URI
    // 用户同意后，用自己持有的授权 URI 切换：
    val shared = ModelLibrarySdk.open(ctx, StorageSelection.SharedTree(uri)) as LibraryOpen.Ready
    shared.library.migratePrivate(ctx)
}
```

SDK **不会**自动切换；这个方法只告诉你「有可升级的位置」。授权 URI 必须由调用方从
`contentResolver.persistedUriPermissions` 取——SDK 不把 URI 存进返回对象，避免多一处隐式状态。

## 22. 默认共享位置与按路径打开

不让接入方自己拼路径：

```kotlin
DefaultLocation.RELATIVE_DIR              // "Documents/ModelLibrary"
DefaultLocation.treeUri()                 // content://.../tree/primary%3ADocuments%2FModelLibrary
DefaultLocation.filePath()                // /storage/emulated/0/Documents/ModelLibrary
DefaultLocation.treeUri("1A2B-3C4D")      // 其它卷必须显式传
```

- **有 SAF**：把 `treeUri()` 作为选择器的 `INITIAL_URI`，用户点一次「使用此文件夹」即可。
- **只有全盘权限**：`ModelLibrarySdk.openSharedAtDefaultPath(context)`；没有
  `MANAGE_EXTERNAL_STORAGE` 时返回 `Rejected(UNSUPPORTED, UNSUPPORTED_STORAGE)`，不会静默回落私有库。
  该库与 SAF 库布局一致，其它 App 仍可用 SAF 授权到同一目录读取；区别是没有系统授权记录，
  撤销全盘权限或卸载后失效。

`volume` 默认 `primary`；SD 卡、工作资料必须显式传。`Documents` 目录由系统创建，
用户改名/删除后按路径打开会返回 `DIRECTORY_UNAVAILABLE`，不会替你建影子目录。

## 21. 私有库何时该搬到共享目录

SDK 只报告，不弹窗、不迁移：

```kotlin
val offer = library.upgradeOffer()          // 私有库 + 有效写授权时非空
if (offer != null) {
    Log.i("App", offer.reason)              // 自带可读文案
    // 由你决定是否提示；要迁就：
    library.migrateToShared { progress ->   // MigrationRecord：modelId/bytes/totalBytes/fraction
        Log.i("App", "迁移 ${progress.modelId} ${progress.fraction}")
    }
}
```

- `upgradeOffer()` 是只读的；`benefitBytes = bytes - alreadySharedBytes`。
- `migrateToShared()` 在**私有会话**里即可调用，内部自己找最近一条写授权；成功后删私有副本。
- 不调用也没关系：首次 `open(AppPrivate)` 成功后 logcat 会打一条
  `MODELSDK upgrade offer models=… bytes=… benefit=…`，开发者看日志即可发现。
- SDK 不申请存储权限；权限仍由 App 自己通过选择器或全盘权限取得。
