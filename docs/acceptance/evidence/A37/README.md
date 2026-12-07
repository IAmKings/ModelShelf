
## A37 真实引擎冷/热加载测量 · 通过

- ✅ 夹具 A 可用 — 11-28 01:06:37.660 10614 21403 I FIXTURE : 夹具 A 01:06:37 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小模型 FD 直读成功 — 11-28 01:06:41.946 10614 21403 I FIXTURE : 夹具 A 01:06:41 realEngine model=vad-silero mode=fd bytes=1807522 readMs=5 coldMs=36 hotMs=28 sessionColdMs=31 sessionH
- ✅ 小模型缓存路径成功 — 11-28 01:06:42.227 10614 21403 I FIXTURE : 夹具 A 01:06:42 realEngine model=vad-silero mode=cache bytes=1807522 reused=true coldMs=26 hotMs=21
- ✅ 239MB 内存直读触发 OOM（预期发现） — 11-28 01:06:45.948 10614 21403 I FIXTURE : 夹具 A 01:06:45 realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation with 24231032 free byte
- ✅ 239MB 流式落盘 + 建 session 成功 — 11-28 01:06:47.966 10614 21403 I FIXTURE : 夹具 A 01:06:47 realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=0 coldMs=1057 hotMs=961 sessionColdMs=1057 sessionHotMs=961
- ✅ 239MB 缓存复用建 session 成功 — 11-28 01:06:50.195 10614 21403 I FIXTURE : 夹具 A 01:06:50 realEngine model=sensevoice mode=cache bytes=239233841 reused=true coldMs=973 hotMs=955

## A37 真实引擎冷/热加载测量 · 未通过

- ✅ 夹具 A 可用 — 11-28 17:48:32.027  5138  5818 I FIXTURE : 夹具 A 17:48:32 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小模型 FD 直读成功 — 11-28 17:48:37.061  5138  5818 I FIXTURE : 夹具 A 17:48:37 realEngine model=vad-silero mode=fd bytes=1807522 readMs=7 coldMs=42 hotMs=29 sessionColdMs=35 sessionH
- ✅ 小模型缓存路径成功 — 11-28 17:48:37.387  5138  5818 I FIXTURE : 夹具 A 17:48:37 realEngine model=vad-silero mode=cache bytes=1807522 reused=false coldMs=23 hotMs=21
- ✅ 239MB 内存直读触发 OOM（预期发现） — 11-28 17:48:41.538  5138  5818 I FIXTURE : 夹具 A 17:48:41 realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation with 24188584 free byte
- ✅ 239MB 流式落盘 + 建 session 成功 — 11-28 17:48:43.813  5138  5818 I FIXTURE : 夹具 A 17:48:43 realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=287 coldMs=1339 hotMs=1222 sessionColdMs=1052 sessionHotMs=935
- ❌ 239MB 缓存复用建 session 成功 — 11-28 17:48:46.259  5138  5818 I FIXTURE : 夹具 A 17:48:46 realEngine model=sensevoice mode=cache bytes=239233841 reused=false coldMs=1008 hotMs=968

## A37 真实引擎冷/热加载测量 · 通过

- ✅ 夹具 A 可用 — 11-28 17:58:00.898  5873  7691 I FIXTURE : 夹具 A 17:58:00 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小模型 FD 直读成功 — 11-28 17:58:05.075  5873  7691 I FIXTURE : 夹具 A 17:58:05 realEngine model=vad-silero mode=fd bytes=1807522 readMs=7 coldMs=42 hotMs=27 sessionColdMs=35 sessionH
- ✅ 小模型缓存路径成功 — 11-28 17:58:05.499  5873  7691 I FIXTURE : 夹具 A 17:58:05 realEngine model=vad-silero mode=cache bytes=1807522 reused=true coldMs=28 hotMs=21
- ✅ 239MB 内存直读触发 OOM（预期发现） — 11-28 17:58:09.072  5873  7691 I FIXTURE : 夹具 A 17:58:09 realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation with 24209288 free byte
- ✅ 239MB 流式落盘 + 建 session 成功 — 11-28 17:58:11.046  5873  7691 I FIXTURE : 夹具 A 17:58:11 realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=0 coldMs=1021 hotMs=952 sessionColdMs=1021 sessionHotMs=952
- ✅ 239MB 缓存复用建 session 成功 — 11-28 17:58:13.646  5873  7691 I FIXTURE : 夹具 A 17:58:13 realEngine model=sensevoice mode=cache bytes=239233841 reused=true coldMs=1018 hotMs=958

## A37 真实引擎冷/热加载测量 · 通过

- ✅ 夹具 A 可用 — 11-28 18:28:18.362 31114  1474 I FIXTURE : 夹具 A 18:28:18 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小模型 FD 直读成功 — 11-28 18:28:22.507 31114  1474 I FIXTURE : 夹具 A 18:28:22 realEngine model=vad-silero mode=fd bytes=1807522 readMs=7 coldMs=41 hotMs=31 sessionColdMs=34 sessionH
- ✅ 小模型缓存路径成功 — 11-28 18:28:22.940 31114  1474 I FIXTURE : 夹具 A 18:28:22 realEngine model=vad-silero mode=cache bytes=1807522 reused=true coldMs=27 hotMs=23
- ✅ 239MB 内存直读触发 OOM（预期发现） — 11-28 18:28:26.466 31114  1474 I FIXTURE : 夹具 A 18:28:26 realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation with 24207680 free byte
- ✅ 239MB 流式落盘 + 建 session 成功 — 11-28 18:28:28.782 31114  1474 I FIXTURE : 夹具 A 18:28:28 realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=312 coldMs=1367 hotMs=1260 sessionColdMs=1055 sessionHotMs=948
- ✅ 239MB 缓存复用建 session 成功 — 11-28 18:28:31.526 31114  1474 I FIXTURE : 夹具 A 18:28:31 realEngine model=sensevoice mode=cache bytes=239233841 reused=true coldMs=1078 hotMs=933

## A37 真实引擎冷/热加载测量 · 通过

- ✅ 夹具 A 可用 — 12-07 14:46:08.012  8420 11521 I FIXTURE : 夹具 A 14:46:08 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小模型 FD 直读成功 — 12-07 14:46:18.524  8420 11521 I FIXTURE : 夹具 A 14:46:18 realEngine model=vad-silero mode=fd bytes=1807522 readMs=11 coldMs=49 hotMs=31 sessionColdMs=38 session
- ✅ 小模型缓存路径成功 — 12-07 14:46:18.852  8420 11521 I FIXTURE : 夹具 A 14:46:18 realEngine model=vad-silero mode=cache bytes=1807522 reused=true coldMs=24 hotMs=23
- ✅ 239MB 内存直读触发 OOM（预期发现） — 12-07 14:46:27.680  8420 11521 I FIXTURE : 夹具 A 14:46:27 realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation with 23693512 free byte
- ✅ 239MB 流式落盘 + 建 session 成功 — 12-07 14:46:29.975  8420 11521 I FIXTURE : 夹具 A 14:46:29 realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=279 coldMs=1337 hotMs=1235 sessionColdMs=1058 sessionHotMs=956
- ✅ 239MB 缓存复用建 session 成功 — 12-07 14:46:32.640  8420 11521 I FIXTURE : 夹具 A 14:46:32 realEngine model=sensevoice mode=cache bytes=239233841 reused=true coldMs=959 hotMs=949

## A37 真实引擎冷/热加载测量 · 通过

- ✅ 夹具 A 可用 — 12-07 17:06:11.943 12805 16068 I FIXTURE : 夹具 A 17:06:11 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小模型 FD 直读成功 — 12-07 17:06:21.295 12805 16068 I FIXTURE : 夹具 A 17:06:21 realEngine model=vad-silero mode=fd bytes=1807522 readMs=4 coldMs=36 hotMs=25 sessionColdMs=32 sessionH
- ✅ 小模型缓存路径成功 — 12-07 17:06:21.739 12805 16068 I FIXTURE : 夹具 A 17:06:21 realEngine model=vad-silero mode=cache bytes=1807522 reused=true coldMs=28 hotMs=23
- ✅ 239MB 内存直读触发 OOM（预期发现） — 12-07 17:06:30.326 12805 16068 I FIXTURE : 夹具 A 17:06:30 realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation with 23692008 free byte
- ✅ 239MB 流式落盘 + 建 session 成功 — 12-07 17:06:33.173 12805 16068 I FIXTURE : 夹具 A 17:06:33 realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=482 coldMs=1897 hotMs=1431 sessionColdMs=1415 sessionHotMs=949
- ✅ 239MB 缓存复用建 session 成功 — 12-07 17:06:35.916 12805 16068 I FIXTURE : 夹具 A 17:06:35 realEngine model=sensevoice mode=cache bytes=239233841 reused=true coldMs=1072 hotMs=950
