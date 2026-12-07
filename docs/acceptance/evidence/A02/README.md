
## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-26 00:32:59.688 24391 22820 I FIXTURE : 夹具 B 00:32:59 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-26 00:33:02.967 24391 22820 I FIXTURE : 夹具 B 00:33:02 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=98
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=98
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-26 00:33:06.539 24391 22820 I FIXTURE : 夹具 B 00:33:06 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 未通过

- ✅ 夹具 B 可打开共享库 — 11-26 01:13:05.857 15129 16516 I FIXTURE : 夹具 B 01:13:05 open selection=Auto status=AVAILABLE kind=APP_PRIVATE opaqueRoot=7d162f534e686f5b display=AppPrivate
- ✅ ensure 直接返回 Ready — 11-26 01:13:25.962 15129 16516 I FIXTURE : 夹具 B 01:13:25 ensure key=embedding-large result=Ready bytes=461373440 network=461373440 resumedFrom=0 elapsedMs=16378
- ❌ network=0 — network=461373440
- ❌ 耗时 < 2000ms — elapsedMs=16378
- ❌ 服务端未收到任何模型字节 — 2 条模型请求 / 461373856 字节
- ✅ FD 直读 1MiB 成功 — 11-26 01:13:29.693 15129 16516 I FIXTURE : 夹具 B 01:13:29 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-26 01:16:41.185 18058 18558 I FIXTURE : 夹具 B 01:16:41 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-26 01:16:44.948 18058 18558 I FIXTURE : 夹具 B 01:16:44 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=86
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=86
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-26 01:16:48.521 18058 18558 I FIXTURE : 夹具 B 01:16:48 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-26 02:28:34.555  2418  5688 I FIXTURE : 夹具 B 02:28:34 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-26 02:28:38.376  2418  5688 I FIXTURE : 夹具 B 02:28:38 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=97
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=97
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-26 02:28:41.916  2418  5688 I FIXTURE : 夹具 B 02:28:41 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-26 15:31:19.321 26607  9843 I FIXTURE : 夹具 B 15:31:19 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-26 15:31:23.091 26607  9843 I FIXTURE : 夹具 B 15:31:23 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=95
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=95
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-26 15:31:27.126 26607  9843 I FIXTURE : 夹具 B 15:31:27 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 00:15:27.499 11903 24048 I FIXTURE : 夹具 B 00:15:27 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 00:15:31.444 11903 24048 I FIXTURE : 夹具 B 00:15:31 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=108
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=108
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 00:15:35.096 11903 24048 I FIXTURE : 夹具 B 00:15:35 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 00:29:26.687  6189  8119 I FIXTURE : 夹具 B 00:29:26 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 00:29:30.705  6189  8119 I FIXTURE : 夹具 B 00:29:30 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=107
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=107
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 00:29:34.279  6189  8119 I FIXTURE : 夹具 B 00:29:34 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 01:08:59.076 31343  4720 I FIXTURE : 夹具 B 01:08:59 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 01:09:02.971 31343  4720 I FIXTURE : 夹具 B 01:09:02 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=90
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=90
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 01:09:06.742 31343  4720 I FIXTURE : 夹具 B 01:09:06 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 01:39:51.183 26836 27391 I FIXTURE : 夹具 B 01:39:51 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 01:39:54.991 26836 27391 I FIXTURE : 夹具 B 01:39:54 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=67
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=67
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 01:39:58.435 26836 27391 I FIXTURE : 夹具 B 01:39:58 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 01:44:31.450 30705 31212 I FIXTURE : 夹具 B 01:44:31 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 01:44:35.126 30705 31212 I FIXTURE : 夹具 B 01:44:35 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=60
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=60
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 01:44:38.658 30705 31212 I FIXTURE : 夹具 B 01:44:38 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 02:09:09.656 10580 11317 I FIXTURE : 夹具 B 02:09:09 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 02:09:13.524 10580 11319 I FIXTURE : 夹具 B 02:09:13 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=69
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=69
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 02:09:17.086 10580 11319 I FIXTURE : 夹具 B 02:09:17 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 15:06:27.250 18375 20754 I FIXTURE : 夹具 B 15:06:27 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 15:06:31.199 18375 20754 I FIXTURE : 夹具 B 15:06:31 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=164
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=164
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 15:06:35.095 18375 20754 I FIXTURE : 夹具 B 15:06:35 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=3

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 15:31:32.763 31477  5081 I FIXTURE : 夹具 B 15:31:32 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 15:31:36.852 31477  5081 I FIXTURE : 夹具 B 15:31:36 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=119
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=119
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 15:31:40.645 31477  5081 I FIXTURE : 夹具 B 15:31:40 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=0

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-27 16:02:53.300 25963 26500 I FIXTURE : 夹具 B 16:02:53 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-27 16:02:57.209 25963 26500 I FIXTURE : 夹具 B 16:02:57 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=91
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=91
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-27 16:03:00.817 25963 26500 I FIXTURE : 夹具 B 16:03:00 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=2

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-28 16:36:04.873 12304 13756 I FIXTURE : 夹具 B 16:36:04 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-28 16:36:08.533 12304 13756 I FIXTURE : 夹具 B 16:36:08 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=122
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=122
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-28 16:36:12.416 12304 13756 I FIXTURE : 夹具 B 16:36:12 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=4

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 未通过

- ✅ 夹具 B 可打开共享库 — 11-28 17:16:18.705  9000 10591 I FIXTURE : 夹具 B 17:16:18 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ ensure 直接返回 Ready — 超时
- ❌ network=0 — network=?
- ❌ 耗时 < 2000ms — elapsedMs=?
- ❌ 服务端未收到任何模型字节 — 1 条模型请求 / 416 字节
- ❌ FD 直读 1MiB 成功 — 超时

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-28 17:58:50.563  7428  8725 I FIXTURE : 夹具 B 17:58:50 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-28 17:58:54.537  7428  8725 I FIXTURE : 夹具 B 17:58:54 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=90
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=90
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-28 17:58:58.336  7428  8725 I FIXTURE : 夹具 B 17:58:58 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=0

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 11-29 02:08:56.887  8044  9443 I FIXTURE : 夹具 B 02:08:56 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 11-29 02:09:00.897  8044  9443 I FIXTURE : 夹具 B 02:09:00 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=95
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=95
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 11-29 02:09:04.718  8044  9443 I FIXTURE : 夹具 B 02:09:04 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=0

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 未通过

- ✅ 夹具 B 可打开共享库 — 11-30 11:41:20.703 19236 19787 I FIXTURE : 夹具 B 11:41:20 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ ensure 直接返回 Ready — 超时
- ❌ network=0 — network=?
- ❌ 耗时 < 2000ms — elapsedMs=?
- ❌ 服务端未收到任何模型字节 — 1 条模型请求 / 416 字节
- ❌ FD 直读 1MiB 成功 — 超时

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 12-07 02:24:42.106 25139 27949 I FIXTURE : 夹具 B 02:24:42 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 12-07 02:24:48.707 25139 27949 I FIXTURE : 夹具 B 02:24:48 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=131
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=131
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 12-07 02:24:55.053 25139 27949 I FIXTURE : 夹具 B 02:24:55 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=4

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 未通过

- ❌ 夹具 B 可打开共享库 — 12-07 02:30:52.178 31063  2000 I FIXTURE : 夹具 B 02:30:52 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ❌ ensure 直接返回 Ready — 超时
- ❌ network=0 — network=?
- ❌ 耗时 < 2000ms — elapsedMs=?
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ❌ FD 直读 1MiB 成功 — 超时

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 未通过

- ❌ 夹具 B 可打开共享库 — 12-07 02:43:14.748  7299  8241 I FIXTURE : 夹具 B 02:43:14 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ❌ ensure 直接返回 Ready — 超时
- ❌ network=0 — network=?
- ❌ 耗时 < 2000ms — elapsedMs=?
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ❌ FD 直读 1MiB 成功 — 超时

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 12-07 02:51:13.639 14477 14763 I FIXTURE : 夹具 B 02:51:13 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 12-07 02:51:18.839 14477 14763 I FIXTURE : 夹具 B 02:51:18 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=106
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=106
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 12-07 02:51:23.809 14477 14763 I FIXTURE : 夹具 B 02:51:23 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 未通过

- ❌ 夹具 B 可打开共享库 — 12-07 03:02:06.681 22354 23270 I FIXTURE : 夹具 B 03:02:06 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ❌ ensure 直接返回 Ready — 超时
- ❌ network=0 — network=?
- ❌ 耗时 < 2000ms — elapsedMs=?
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ❌ FD 直读 1MiB 成功 — 超时

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 12-07 03:13:02.260 29002 29172 I FIXTURE : 夹具 B 03:13:02 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 12-07 03:13:07.398 29002 29172 I FIXTURE : 夹具 B 03:13:07 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=113
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=113
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 12-07 03:13:12.514 29002 29172 I FIXTURE : 夹具 B 03:13:12 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 12-07 03:57:46.697 27468 27642 I FIXTURE : 夹具 B 03:57:46 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 12-07 03:57:52.015 27468 27642 I FIXTURE : 夹具 B 03:57:52 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=123
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=123
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 12-07 03:57:57.970 27468 27642 I FIXTURE : 夹具 B 03:57:57 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 12-07 12:40:26.406 18908 19039 I FIXTURE : 夹具 B 12:40:26 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 12-07 12:40:31.731 18908 19039 I FIXTURE : 夹具 B 12:40:31 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=118
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=118
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 12-07 12:40:37.568 18908 19039 I FIXTURE : 夹具 B 12:40:37 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=6

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 12-07 14:07:29.907 14936 15218 I FIXTURE : 夹具 B 14:07:29 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 12-07 14:07:36.827 14936 15218 I FIXTURE : 夹具 B 14:07:36 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=117
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=117
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 12-07 14:07:42.020 14936 15218 I FIXTURE : 夹具 B 14:07:42 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1

第二个 App 复用同一实体：服务端零字节、无本地复制。

## A02 已就绪包被第二个 App 复用时零网络 · 通过

- ✅ 夹具 B 可打开共享库 — 12-07 16:33:40.846 20028 20235 I FIXTURE : 夹具 B 16:33:40 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ ensure 直接返回 Ready — 12-07 16:33:47.342 20028 20235 I FIXTURE : 夹具 B 16:33:47 ensure key=embedding-large result=Ready bytes=461373440 network=0 resumedFrom=0 elapsedMs=105
- ✅ network=0 — network=0
- ✅ 耗时 < 2000ms — elapsedMs=105
- ✅ 服务端未收到任何模型字节 — 0 条模型请求 / 0 字节
- ✅ FD 直读 1MiB 成功 — 12-07 16:33:52.520 20028 20235 I FIXTURE : 夹具 B 16:33:52 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1

第二个 App 复用同一实体：服务端零字节、无本地复制。
