
## A23 暂停零请求与检查点续传 · 未通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-26 14:02:05.090 23842 12886 I FIXTURE : 夹具 A 14:02:05 ensure key=embedding-large result=Paused bytes=16777216/461373440
- ✅ 已保留部分进度 — 16777216/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ❌ 恢复后下载完成 — 等不到 Ready
- ❌ 恢复走的是续传而不是重下 — resumedFrom=0
- ✅ 服务端总量没有被重复下载 — 服务端共送出 461373856 字节
- ❌ READY 可见 — ready.json 存在
- ❌ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 未通过

- ❌ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-26 14:13:39.490 26733 16118 I FIXTURE : 夹具 A 14:13:39 ensure key=embedding-large result=Paused bytes=15728640/461373440
- ✅ 已保留部分进度 — 15728640/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 恢复后下载完成 — 11-26 14:16:39.268 26733 16118 I FIXTURE : 夹具 A 14:16:39 ensure key=embedding-large result=Ready bytes=461373440 network=445644800 resumedFrom=15728640 elapsedMs=172525
- ✅ 恢复走的是续传而不是重下 — resumedFrom=15728640
- ❌ 暂停时设备上只有部分数据 — staging/payload -1 字节
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-26 14:17:19.929 26898 17482 I FIXTURE : 夹具 A 14:17:19 ensure key=embedding-large result=Paused bytes=18874368/461373440
- ✅ 已保留部分进度 — 18874368/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 18898944 字节
- ✅ 恢复后下载完成 — 11-26 14:20:11.867 26898 17482 I FIXTURE : 夹具 A 14:20:11 ensure key=embedding-large result=Ready bytes=461373440 network=442499072 resumedFrom=18874368 elapsedMs=164744
- ✅ 恢复走的是续传而不是重下 — resumedFrom=18874368
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-26 17:17:42.089 32744  4275 I FIXTURE : 夹具 A 17:17:42 ensure key=embedding-large result=Paused bytes=18407424/461373440
- ✅ 已保留部分进度 — 18407424/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 18432000 字节
- ✅ 恢复后下载完成 — 11-26 17:20:42.644 32744  4275 I FIXTURE : 夹具 A 17:20:42 ensure key=embedding-large result=Ready bytes=461373440 network=442966016 resumedFrom=18407424 elapsedMs=173232
- ✅ 恢复走的是续传而不是重下 — resumedFrom=18407424
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-27 00:51:33.877 21255 22561 I FIXTURE : 夹具 A 00:51:33 ensure key=embedding-large result=Paused bytes=16777216/461373440
- ✅ 已保留部分进度 — 16777216/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 16801792 字节
- ✅ 恢复后下载完成 — 11-27 00:54:24.020 21255 22561 I FIXTURE : 夹具 A 00:54:24 ensure key=embedding-large result=Ready bytes=461373440 network=444596224 resumedFrom=16777216 elapsedMs=162969
- ✅ 恢复走的是续传而不是重下 — resumedFrom=16777216
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-27 01:29:10.355 19131 19728 I FIXTURE : 夹具 A 01:29:10 ensure key=embedding-large result=Paused bytes=22027820/461373440
- ✅ 已保留部分进度 — 22027820/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 22056960 字节
- ✅ 恢复后下载完成 — 11-27 01:32:01.273 19131 19728 I FIXTURE : 夹具 A 01:32:01 ensure key=embedding-large result=Ready bytes=461373440 network=439345620 resumedFrom=22027820 elapsedMs=162980
- ✅ 恢复走的是续传而不是重下 — resumedFrom=22027820
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-27 15:51:56.958 18907 19502 I FIXTURE : 夹具 A 15:51:56 ensure key=embedding-large result=Paused bytes=19930888/461373440
- ✅ 已保留部分进度 — 19930888/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 19955712 字节
- ✅ 恢复后下载完成 — 11-27 15:54:47.433 18907 19502 I FIXTURE : 夹具 A 15:54:47 ensure key=embedding-large result=Ready bytes=461373440 network=441442552 resumedFrom=19930888 elapsedMs=162392
- ✅ 恢复走的是续传而不是重下 — resumedFrom=19930888
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 未通过

- ❌ 传输已经开始 — 首份检查点已落盘
- ❌ 暂停在缓冲区边界生效 — 等不到 Paused
- ❌ 已保留部分进度 — 0/0 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ❌ 暂停时设备上只有部分数据 — staging/payload -1 字节
- ❌ 恢复后下载完成 — 等不到 Ready
- ❌ 恢复走的是续传而不是重下 — resumedFrom=0
- ❌ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-28 17:39:09.491 25763 26697 I FIXTURE : 夹具 A 17:39:09 ensure key=embedding-large result=Paused bytes=17825792/461373440
- ✅ 已保留部分进度 — 17825792/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 17850368 字节
- ✅ 恢复后下载完成 — 11-28 17:42:05.545 25763 26697 I FIXTURE : 夹具 A 17:42:05 ensure key=embedding-large result=Ready bytes=461373440 network=443547648 resumedFrom=17825792 elapsedMs=168670
- ✅ 恢复走的是续传而不是重下 — resumedFrom=17825792
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 11-28 18:19:07.855 21410 22129 I FIXTURE : 夹具 A 18:19:07 ensure key=embedding-large result=Paused bytes=17825792/461373440
- ✅ 已保留部分进度 — 17825792/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 17850368 字节
- ✅ 恢复后下载完成 — 11-28 18:21:48.543 21410 22129 I FIXTURE : 夹具 A 18:21:48 ensure key=embedding-large result=Ready bytes=461373440 network=443547648 resumedFrom=17825792 elapsedMs=153197
- ✅ 恢复走的是续传而不是重下 — resumedFrom=17825792
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 12-07 14:34:23.945 31113 31774 I FIXTURE : 夹具 A 14:34:23 ensure key=embedding-large result=Paused bytes=48234496/461373440
- ✅ 已保留部分进度 — 48234496/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 48287744 字节
- ✅ 恢复后下载完成 — 12-07 14:37:26.043 31113 31774 I FIXTURE : 夹具 A 14:37:26 ensure key=embedding-large result=Ready bytes=461373440 network=413138944 resumedFrom=48234496 elapsedMs=169580
- ✅ 恢复走的是续传而不是重下 — resumedFrom=48234496
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。

## A23 暂停零请求与检查点续传 · 通过

- ✅ 传输已经开始 — 首份检查点已落盘
- ✅ 暂停在缓冲区边界生效 — 12-07 16:54:37.376  1638  3101 I FIXTURE : 夹具 A 16:54:37 ensure key=embedding-large result=Paused bytes=51380224/461373440
- ✅ 已保留部分进度 — 51380224/461373440 字节
- ✅ 暂停期间零网络 — 期间送出 0 字节 / 0 个请求
- ✅ 暂停时设备上只有部分数据 — staging/payload 51437568 字节
- ✅ 恢复后下载完成 — 12-07 16:57:31.530  1638  3101 I FIXTURE : 夹具 A 16:57:31 ensure key=embedding-large result=Ready bytes=461373440 network=409993216 resumedFrom=51380224 elapsedMs=161703
- ✅ 恢复走的是续传而不是重下 — resumedFrom=51380224
- ✅ READY 可见 — ready.json 存在
- ✅ 暂存已清理 — staging/payload 已删除

暂停只落在检查点边界：期间不再发请求，恢复从断点继续。
