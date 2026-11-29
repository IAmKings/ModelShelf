# 设计：三个 issue 的契约形态

## #1 原生句柄

- `ModelHandle.nativeFd(): Int`：每次调用 `openFileDescriptor("r")` 新开并 `Os.lseek(fd, 0, SEEK_SET)`；PFD 记入句柄，`close()` 一并关闭。
- `nativeStream()`：走 `PathStore.openInput(path)`，天然从 0 开始。
- `nativePath()`：返回 `/proc/self/fd/<fd>` 前先 `Os.open(..., O_RDONLY)` 探测；失败抛 `IO_ERROR` 并给出替代方案。
- 理由：Android 14 真机上 SAF/FUSE 不允许应用重开自己的 `/proc/self/fd`（EACCES），交坏路径比报错更糟。

## #2 多文件与进度

- `openFile(ref, relativePath)`：`query` 必须 Ready、路径与清单精确匹配、拿共享锁、返回同一 `ModelHandle` 形态。
- `CacheResult.Ready.file(relativePath)`：`path` 保持目录，文件入口单独给，避免调用方猜 `payload/` 布局。
- `ensure(..., onProgress)`：5 参重载，4 参默认委托；回调在开始、每 1 MiB 检查点、暂停、Ready 时触发，异常吞噬并记日志，不影响下载。

## #3 外链权重

- `ModelFile` 增可选 `url`；`FileSources.resolve(manifestUrl, path, override)` 决定实际地址。
- 校验：绝对 http(s)；`http` 仅 `127.0.0.1`/`localhost`/`[::1]`；拒 userinfo、fragment、控制字符；不合法 → 不可重试 `TRANSFER_FAILED`。
- 摘要只取 `path/size/sha256`，URL 不参与。

## 取舍

- 不把 URL 塞进 `path`：`path` 参与内容标识与路径校验，混用会让同一包因镜像不同而摘要不同。
- 不提供「路径不可用就自动复制到私有目录」：那是调用方的性能取舍，SDK 不做隐式 590MB 拷贝。
