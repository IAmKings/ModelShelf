# PRD：接入方三个 issue（原生句柄 / 多文件与进度 / 权重外链）

## 来源

内测接入方在 GitHub 提了 #1–#3，均附本地复现与建议。用户要求验证：合理则采纳，不合理给出依据并自行处理。

## 范围

| Issue | 诉求 | 处理 |
| --- | --- | --- |
| #1 | 给原生引擎可直接加载的句柄，明确 fd 取值与偏移 | `nativeFd()` + `nativeStream()`；`nativePath()` 保留但不可重开时显式失败（实测 SAF/FUSE EACCES） |
| #2 | 缓存给到具体文件；按文件打开；下载进度 | `CacheResult.Ready.file()`、`ModelLibrary.openFile()`、`ensure(..., onProgress)` |
| #3 | 权重放外部 CDN，避免重复托管 | 新增 `files[].url`（不改 `path` 语义），仅 https/回环 http，URL 不进 `packageDigest` |

## 非目标

- 不改 `packageDigest` 输入（path+size+sha256），URL 变化不影响 `ModelRef`。
- 不引入 Flow 契约（进度用回调，Flow 由调用方包）。
- 不做「路径加载」的兼容兜底：SAF/FUSE 不可重开就明确失败。

## 验收

A41（fd 两次读 0 起点、path 不可重开显式失败）、A42（`openFile` 读到 `tokens.txt` 4096 字节）、
A43（绝对 URL 下载成功且无 404）、A44（公网 http 被拒为不可重试 `TRANSFER_FAILED`）；
`./gradlew check` 绿；公开 API 基线覆盖 `:core` + `:sdk`。
