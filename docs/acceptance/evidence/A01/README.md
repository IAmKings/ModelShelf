
## A01 私有库离线可用 · 未通过

- ✅ 夹具 A 已启动 — 11-26 01:19:46.059 18460 19909 I FIXTURE : 夹具 A 01:19:46 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 切到私有目录成功 — 11-26 01:19:50.325 18460 19909 I FIXTURE : 夹具 A 01:19:50 open selection=AppPrivate status=AVAILABLE kind=APP_PRIVATE opaqueRoot=ccdfd5b9cfea0d51 display=AppPrivate
- ✅ 私有库可下载 — 11-26 01:19:53.259 18460 19909 I FIXTURE : 夹具 A 01:19:53 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=169
- ✅ 飞行模式下 FD 直读成功 — 11-26 01:19:58.559 18460 19909 I FIXTURE : 夹具 A 01:19:58 read key=smoke-tiny result=OK entry=weights.bin sizeBytes=65536 readBytes=65536 digest1M=56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 fdSeekable=try
- ❌ 离线读取零网络
- ✅ 恢复后重新打开共享库

私有库路径不依赖共享目录；离线读取只碰本地文件。

## A01 私有库离线可用 · 通过

- ✅ 夹具 A 已启动 — 11-26 01:20:55.501 18620 20981 I FIXTURE : 夹具 A 01:20:55 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 切到私有目录成功 — 11-26 01:20:59.060 18620 20981 I FIXTURE : 夹具 A 01:20:59 open selection=AppPrivate status=AVAILABLE kind=APP_PRIVATE opaqueRoot=ccdfd5b9cfea0d51 display=AppPrivate
- ✅ 私有库可下载 — 11-26 01:21:02.537 18620 20981 I FIXTURE : 夹具 A 01:21:02 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=12
- ✅ 飞行模式下 FD 直读成功 — 11-26 01:21:07.325 18620 20981 I FIXTURE : 夹具 A 01:21:07 read key=smoke-tiny result=OK entry=weights.bin sizeBytes=65536 readBytes=65536 digest1M=56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 fdSeekable=try
- ✅ 离线读取零网络
- ✅ 恢复后重新打开共享库

私有库路径不依赖共享目录；离线读取只碰本地文件。
