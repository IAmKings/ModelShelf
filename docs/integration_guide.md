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

- `Auto`：有持久授权用共享目录，否则落 App 私有目录（不会假装共享）。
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
