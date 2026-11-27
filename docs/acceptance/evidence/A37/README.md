
## A37 真实引擎冷/热加载测量 · 通过

- ✅ 夹具 A 可用 — 11-28 01:06:37.660 10614 21403 I FIXTURE : 夹具 A 01:06:37 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小模型 FD 直读成功 — 11-28 01:06:41.946 10614 21403 I FIXTURE : 夹具 A 01:06:41 realEngine model=vad-silero mode=fd bytes=1807522 readMs=5 coldMs=36 hotMs=28 sessionColdMs=31 sessionH
- ✅ 小模型缓存路径成功 — 11-28 01:06:42.227 10614 21403 I FIXTURE : 夹具 A 01:06:42 realEngine model=vad-silero mode=cache bytes=1807522 reused=true coldMs=26 hotMs=21
- ✅ 239MB 内存直读触发 OOM（预期发现） — 11-28 01:06:45.948 10614 21403 I FIXTURE : 夹具 A 01:06:45 realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation with 24231032 free byte
- ✅ 239MB 流式落盘 + 建 session 成功 — 11-28 01:06:47.966 10614 21403 I FIXTURE : 夹具 A 01:06:47 realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=0 coldMs=1057 hotMs=961 sessionColdMs=1057 sessionHotMs=961
- ✅ 239MB 缓存复用建 session 成功 — 11-28 01:06:50.195 10614 21403 I FIXTURE : 夹具 A 01:06:50 realEngine model=sensevoice mode=cache bytes=239233841 reused=true coldMs=973 hotMs=955
