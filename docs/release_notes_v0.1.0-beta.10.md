# ModelShelf v0.1.0-beta.10

> 取代 beta.9。本版只动 SDK 契约与验收，不改管理 App 的信息架构。

## 这一版解决什么

内测接入方在仓库提了三个 issue（#1 原生句柄、#2 多文件与进度、#3 权重外链）。
本版按实测结论处理：两个全采纳，一个只采纳「能用」的那一半。

### 1. 原生引擎句柄（issue #1）

```kotlin
library.openModel(ref).use { handle ->
    val fd = handle.nativeFd()        // 每次新开、偏移归零，句柄关闭即失效
    engine.loadFromFd(fd)
    val stream = handle.nativeStream() // 需要独立从头读时用这个
}
```

**没有提供 `openNativePath()`**：真机（Android 14 / API 34）上 SAF/FUSE 拒绝应用重开自己的
`/proc/self/fd/<fd>`，报 `open failed: EACCES (Permission denied)`。因此 `nativePath()` 会先探测，
不可重开时抛 `IO_ERROR` 并提示改用 `nativeFd()`，不会把打不开的路径交给 loader。

### 2. 多文件包与下载进度（issue #2）

```kotlin
library.openFile(ref, "tokens.txt").use { tokens -> /* FD 直读 */ }
cacheResult.file("model.int8.onnx")     // 缓存里取具体文件；path 仍是包目录
library.ensure(ref, source, policy, control = null) { p -> ui(p.fraction) }
```

`ensure` 新增带 `onProgress` 的重载，按 1 MiB/切换文件节流回报，不需要再轮询 `progresses()`。

### 3. 权重放外部 CDN（issue #3）

```json
{ "path": "model.int8.onnx", "size": 239233841, "sha256": "c71f0ce0…",
  "url": "https://huggingface.co/…/model.int8.onnx" }
```

- 只接受绝对 `https`；`http` 仅回环主机（本机 mock/调试）；
- 拒绝 userinfo、fragment、控制字符；非法 URL 是不可重试的 `TRANSFER_FAILED`；
- `url` 不参与 `packageDigest`（仍是 path+size+sha256），换镜像不需要改 `ModelRef`；
- `path` 语义不变：相对路径 + 内容标识输入，不允许写 URL。

## 验收

| 用例 | 结果 |
| --- | --- |
| A41 原生句柄 | 通过：`fdRead1=65536 fdRead2=65536`，`nativePath()` 抛 `IO_ERROR`（EACCES） |
| A42 按文件打开 | 通过：`openFile(ref,"tokens.txt")` 读到 4096 字节 |
| A43 外链权重 | 通过：绝对 URL 下载 Ready，无 404 |
| A44 负向 URL | 通过：公网 `http` → `TRANSFER_FAILED` |
| 回归抽查 | A02（`network=0`）、A22（双句柄）、A25（探针）通过；`./gradlew check` 绿 |
| 公开 API 基线 | 1487 行（`:sdk` AAR + `:core` jar），与基线完全一致 |

## 产物与签名

`dist/v0.1.0-beta.10/` 已按 Release 资产同步（`gh release download --clobber`），`shasum -c` 三条 OK：

```
62ddba70e2de89bc443ce674f269d5f8f3159ce30b46674c35f2d23acc9fcb43  modelshelf-core-0.1.0-beta.10.jar
2eb8bb8401c04455446a51dfd9bc7f401bf4792c3ebf5bd9abe61ceee1e970eb  modelshelf-manager-0.1.0-beta.10.apk
cd12fd864b40a1fe9138c1b539e439a90e9cfd2b417c4431ae11572e3188fddf  modelshelf-sdk-0.1.0-beta.10.aar
```

core 与 sdk 与本地构建字节一致；manager APK 因 CI 重签时间戳不同（大小同为 2,011,107 字节），以 Release 资产为准。

`versionCode=100`、`versionName=0.1.0-beta.10`、`application-label='ModelShelf'`；
签名与 beta.9 相同：Manager `6d80e5e4…`、Alpha `0dcab51c…`、Beta `7c56155a…`、Gamma `4cd947a5…`（夹具不在发布资产内）。

## 接入方要做的

- 升级到 `com.modelshelf:modelshelf-sdk:0.1.0-beta.10` 与 `modelshelf-core:0.1.0-beta.10`；
- 把 `FileDescriptor.toString()` 那套换成 `nativeFd()`；原本用 `/proc/self/fd` 的地方改走 `nativeFd()` 或缓存文件；
- 清单生成侧如果要外链，加 `files[].url`，`path` 保持相对路径；
- 三个 issue 的回复里有逐条说明，仍有问题直接在同一 issue 追问或新开。

## 已知限制（沿用）

- 合成模型只用于验收，不能作为推理质量证据；真实引擎基准见 `docs/engine_measurement_v0.1.0.md`；
- A10/A13/A15 为降级口径，A20 用四个测试签名；
- release 包不可 `adb run-as`，涉及私有文件的断言以 debug 证据为准；
- `nativePath()` 在 SAF/FUSE 不可用（第 21 条限制）。
