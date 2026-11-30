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
