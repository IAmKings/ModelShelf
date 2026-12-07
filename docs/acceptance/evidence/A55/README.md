
## A55 全盘权限真实路径与回落 · 未通过

- ✅ 夹具 A 绑定共享目录 — 12-03 18:18:20.441 29941 32692 I FIXTURE : 夹具 A 18:18:20 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小包就绪 — 12-03 18:18:24.191 29941 32692 I FIXTURE : 夹具 A 18:18:24 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=117
- ❌ 有全盘权限时给出真实路径 — 12-03 18:18:29.029 30439   393 I FIXTURE : 夹具 A 18:18:29 allFiles path=unavailable read=65536/65536 size=65536
- ❌ 真实路径读满 1 MiB — 12-03 18:18:29.029 30439   393 I FIXTURE : 夹具 A 18:18:29 allFiles path=unavailable read=65536/65536 size=65536
- ❌ 撤销后回落为无路径
- ❌ 回落仍能读 1 MiB

## A55 全盘权限真实路径与回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-03 18:22:14.001 30827  3214 I FIXTURE : 夹具 A 18:22:14 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小包就绪 — 12-03 18:22:17.979 30827  3214 I FIXTURE : 夹具 A 18:22:17 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=103
- ✅ 未授权时不返回真实路径 — 12-03 18:22:22.175 30827  3214 I FIXTURE : 夹具 A 18:22:22 allFiles path=unavailable read=65536/65536 size=65536
- ✅ 未授权时仍能读 65536 字节 — 12-03 18:22:22.175 30827  3214 I FIXTURE : 夹具 A 18:22:22 allFiles path=unavailable read=65536/65536 size=65536

## A55 全盘权限真实路径与回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-03 18:25:49.079   495  4339 I FIXTURE : 夹具 A 18:25:49 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小包就绪 — 12-03 18:25:53.547   495  4339 I FIXTURE : 夹具 A 18:25:53 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=134
- ✅ 未授权时不返回真实路径 — 12-03 18:25:57.820   495  4339 I FIXTURE : 夹具 A 18:25:57 allFiles path=unavailable read=65536/65536 size=65536
- ✅ 未授权时仍能读 65536 字节 — 12-03 18:25:57.820   495  4339 I FIXTURE : 夹具 A 18:25:57 allFiles path=unavailable read=65536/65536 size=65536

## A55 全盘权限真实路径与回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-07 15:01:38.382 25305 26657 I FIXTURE : 夹具 A 15:01:38 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小包就绪 — 12-07 15:01:43.721 25305 26657 I FIXTURE : 夹具 A 15:01:43 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=98
- ✅ 未授权时不返回真实路径 — 12-07 15:01:49.524 25305 26657 I FIXTURE : 夹具 A 15:01:49 allFiles path=unavailable read=65536/65536 size=65536
- ✅ 未授权时仍能读 65536 字节 — 12-07 15:01:49.524 25305 26657 I FIXTURE : 夹具 A 15:01:49 allFiles path=unavailable read=65536/65536 size=65536

## A55 全盘权限真实路径与回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-07 17:19:20.029 26167 27438 I FIXTURE : 夹具 A 17:19:20 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 小包就绪 — 12-07 17:19:25.300 26167 27438 I FIXTURE : 夹具 A 17:19:25 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=102
- ✅ 未授权时不返回真实路径 — 12-07 17:19:31.148 26167 27438 I FIXTURE : 夹具 A 17:19:31 allFiles path=unavailable read=65536/65536 size=65536
- ✅ 未授权时仍能读 65536 字节 — 12-07 17:19:31.148 26167 27438 I FIXTURE : 夹具 A 17:19:31 allFiles path=unavailable read=65536/65536 size=65536
