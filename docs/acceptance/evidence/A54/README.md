
## A54 镜像偏好与失败回落 · 未通过

- ✅ 夹具 A 绑定共享目录 — 12-03 17:52:24.690 13674 20740 I FIXTURE : 夹具 A 17:52:24 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 镜像优先下载成功 — 12-03 17:52:30.678 13674 20740 I FIXTURE : 夹具 A 17:52:30 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2267
- ✅ 请求确实落在 /mirror 前缀 — [{"kind": "file", "path": "/models/smoke-tiny/1/config.json", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 512, "mirror": true, "ts": "2026-12-03T17:52:29"}, {"kind": "file", "path": "/models/smoke-tiny/1/weights.bin", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 65536, "mirror": true, "ts": "2026-12-03T17:52:29"}]
- ✅ 镜像 404 时回落原址成功 — 12-03 17:52:30.678 13674 20740 I FIXTURE : 夹具 A 17:52:30 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2267
- ❌ 先撞了镜像 404 — []

## A54 镜像偏好与失败回落 · 未通过

- ✅ 夹具 A 绑定共享目录 — 12-03 17:56:01.641 20873 23625 I FIXTURE : 夹具 A 17:56:01 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 镜像优先下载成功 — 12-03 17:56:07.039 20873 23625 I FIXTURE : 夹具 A 17:56:07 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1631
- ✅ 请求确实落在 /mirror 前缀 — [{"kind": "file", "path": "/models/smoke-tiny/1/config.json", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 512, "mirror": true, "ts": "2026-12-03T17:56:06"}, {"kind": "file", "path": "/models/smoke-tiny/1/weights.bin", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 65536, "mirror": true, "ts": "2026-12-03T17:56:06"}]
- ❌ 镜像 404 时回落原址成功
- ❌ 先撞了镜像 404 — []

## A54 镜像偏好与失败回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-03 18:02:40.229 21369 27238 I FIXTURE : 夹具 A 18:02:40 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 镜像优先下载成功 — 12-03 18:02:46.056 21369 27238 I FIXTURE : 夹具 A 18:02:46 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2129
- ✅ 请求确实落在 /mirror 前缀 — [{"kind": "file", "path": "/models/smoke-tiny/1/config.json", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 512, "mirror": true, "ts": "2026-12-03T18:02:44"}, {"kind": "file", "path": "/models/smoke-tiny/1/weights.bin", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 65536, "mirror": true, "ts": "2026-12-03T18:02:44"}]
- ✅ 第一次下载的包已删除 — 12-03 18:02:49.644 21369 27238 I FIXTURE : 夹具 A 18:02:49 delete key=smoke-tiny result=Deleted
- ✅ 镜像 404 时回落原址成功 — 12-03 18:02:55.870 21369 27238 I FIXTURE : 夹具 A 18:02:55 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2800
- ✅ 先撞了镜像 404 — [{"kind": "404", "path": "/missing/models/smoke-tiny/1/config.json", "ts": "2026-12-03T18:02:53"}, {"kind": "404", "path": "/missing/models/smoke-tiny/1/weights.bin", "ts": "2026-12-03T18:02:54"}]

## A54 镜像偏好与失败回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-03 18:06:31.822 27365 30329 I FIXTURE : 夹具 A 18:06:31 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 镜像优先下载成功 — 12-03 18:06:38.050 27365 30329 I FIXTURE : 夹具 A 18:06:38 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2103
- ✅ 请求确实落在 /mirror 前缀 — [{"kind": "file", "path": "/models/smoke-tiny/1/config.json", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 512, "mirror": true, "ts": "2026-12-03T18:06:36"}, {"kind": "file", "path": "/models/smoke-tiny/1/weights.bin", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 65536, "mirror": true, "ts": "2026-12-03T18:06:36"}]
- ✅ 第一次下载的包已删除 — 12-03 18:06:41.605 27365 30329 I FIXTURE : 夹具 A 18:06:41 delete key=smoke-tiny result=Deleted
- ✅ 镜像 404 时回落原址成功 — 12-03 18:06:47.915 27365 30329 I FIXTURE : 夹具 A 18:06:47 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2780
- ✅ 先撞了镜像 404 — [{"kind": "404", "path": "/missing/models/smoke-tiny/1/config.json", "ts": "2026-12-03T18:06:45"}, {"kind": "404", "path": "/missing/models/smoke-tiny/1/weights.bin", "ts": "2026-12-03T18:06:46"}]

## A54 镜像偏好与失败回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-07 15:01:16.605 25085 26345 I FIXTURE : 夹具 A 15:01:16 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 镜像优先下载成功 — 12-07 15:01:23.851 25085 26345 I FIXTURE : 夹具 A 15:01:23 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2060
- ✅ 请求确实落在 /mirror 前缀 — [{"kind": "file", "path": "/models/smoke-tiny/1/config.json", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 512, "mirror": true, "ts": "2026-12-07T15:01:22"}, {"kind": "file", "path": "/models/smoke-tiny/1/weights.bin", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 65536, "mirror": true, "ts": "2026-12-07T15:01:22"}]
- ✅ 第一次下载的包已删除 — 12-07 15:01:29.731 25085 26345 I FIXTURE : 夹具 A 15:01:29 delete key=smoke-tiny result=Deleted
- ✅ 镜像 404 时回落原址成功 — 12-07 15:01:36.985 25085 26345 I FIXTURE : 夹具 A 15:01:36 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2595
- ✅ 先撞了镜像 404 — [{"kind": "404", "path": "/missing/models/smoke-tiny/1/config.json", "ts": "2026-12-07T15:01:34"}, {"kind": "404", "path": "/missing/models/smoke-tiny/1/weights.bin", "ts": "2026-12-07T15:01:35"}]

## A54 镜像偏好与失败回落 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-07 17:18:58.093 25961 27109 I FIXTURE : 夹具 A 17:18:58 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 镜像优先下载成功 — 12-07 17:19:05.037 25961 27109 I FIXTURE : 夹具 A 17:19:05 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1801
- ✅ 请求确实落在 /mirror 前缀 — [{"kind": "file", "path": "/models/smoke-tiny/1/config.json", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 512, "mirror": true, "ts": "2026-12-07T17:19:03"}, {"kind": "file", "path": "/models/smoke-tiny/1/weights.bin", "status": 200, "range": null, "if_range": null, "start": 0, "bytes": 65536, "mirror": true, "ts": "2026-12-07T17:19:04"}]
- ✅ 第一次下载的包已删除 — 12-07 17:19:11.379 25961 27109 I FIXTURE : 夹具 A 17:19:11 delete key=smoke-tiny result=Deleted
- ✅ 镜像 404 时回落原址成功 — 12-07 17:19:18.948 25961 27109 I FIXTURE : 夹具 A 17:19:18 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2843
- ✅ 先撞了镜像 404 — [{"kind": "404", "path": "/missing/models/smoke-tiny/1/config.json", "ts": "2026-12-07T17:19:16"}, {"kind": "404", "path": "/missing/models/smoke-tiny/1/weights.bin", "ts": "2026-12-07T17:19:17"}]
