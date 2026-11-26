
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
