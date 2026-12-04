# ModelShelf v0.1.0-beta.17（内测）

发布日期：2026-12-05 · 上一版：`v0.1.0-beta.16`

## 这次只有一件事：给「只认绝对路径」的引擎开路

有些推理引擎不接受 `FileDescriptor`，必须拿到文件系统路径（ONNX Runtime 的
`createSession(path)`、TFLite 的 `Interpreter(File)`、词典类资源等）。此前这类引擎只能自己
从 `openModel()` 的流里抄一份，既不知道要多少空间，也不知道能不能复用。

beta.17 新增两个不阻塞旧代码的方法：

```kotlin
val requirement = library.pathRequirement(ref, files = listOf(entry))  // 只算账，不复制
val result = library.pathFor(ref, files = listOf(entry)) { copied, total ->
    // 复制进度，仅 Copied 分支会走
}
when (result) {
    is PathResult.Shared -> engine.load(result.path)        // 有全盘权限，零拷贝
    is PathResult.Copied -> engine.load(result.path)        // 复制到私有缓存，可复用
    is PathResult.NeedsSpace -> askUser(result.requiredBytes, result.availableBytes)
    is PathResult.Unavailable -> showError(result.error)
    is PathResult.Disabled -> showError("库未打开")
}
```

行为要点：

- 默认返回清单 **entry** 文件的路径，不是字典序第一个文件。
- `files = null` 复制整包；给列表就只复制列表里的文件，缓存命中判定同样按这个子集。
- 空间不足返回 `NeedsSpace(requiredBytes, availableBytes)`，由 App 决定怎么提示；SDK 预留 8 MB 余量。
- 有 `MANAGE_EXTERNAL_STORAGE` 且打开 `allowAllFilesPath` 时返回 `Shared`，不复制；否则副本落在
  `filesDir/model-cache/<digest>/`，按 `CachePolicy` 的 TTL / LRU 管理。

## 验收

| 编号 | 判据 | 证据 |
| --- | --- | --- |
| A57 | 无全盘权限时按子集复制：首次 `reused=false`、二次 `reused=true`，返回 entry 文件并读出内容 | `docs/acceptance/evidence/A57/` |
| A58 | 请求清单里不存在的文件 → `Unavailable(IO_ERROR)`，不产生半截副本 | `docs/acceptance/evidence/A58/` |

`./gradlew check` 绿；公开 API 基线 1638 行（只增不改）。

## 产物

| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `modelshelf-manager-0.1.0-beta.17.apk` | 1.9 MB | `76e6f1e1a38beffa…` |
| `modelshelf-sdk-0.1.0-beta.17.aar` | 191 KB | `746adc8c7cefcab1…` |
| `modelshelf-core-0.1.0-beta.17.jar` | 202 KB | `fbd88103cd6d7140…` |

`SHA256SUMS` 随附。夹具 APK 不随 Release 分发，需要时用 `./gradlew :fixtures:alpha:assembleDebug` 自建。

## 已知限制

- `NeedsSpace` 分支没有真机证据（需要一个刚刚好的空间缺口），只有代码路径与参数检查。
- `pathFor` 的副本是**当前 App 私有**的，跨 App 不共享；要跨 App 省空间仍走 SAF 共享实体或全盘权限。
- `pathFor` 会阻塞当前线程，请放在 IO 调度器上调用。

## 从更早版本升级

beta.13 及更早的安装包是 CI 一次性签名，无法覆盖安装：先 `adb uninstall com.modelshelf.manager`
再装本版；共享目录里的模型不会丢。beta.14 起已改为项目专用签名。
