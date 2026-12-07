
## A16 复用零网络、FD 直读、单份实体 · 未通过

- ✅ asr 下载完成 — 11-26 00:47:00.103 26585 27611 I FIXTURE : 夹具 A 00:47:00 ensure key=asr-streaming result=Ready bytes=157290496 network=157290496 resumedFrom=0 elapsedMs=54763
- ❌ 复用 network=0 — network=157290496
- ❌ 复用不产生模型请求
- ✅ FD 直读 1MiB — 11-26 00:47:06.493 26585 27611 I FIXTURE : 夹具 A 00:47:06 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 未通过

- ✅ asr 下载完成 — 11-26 00:47:37.610 27054 28831 I FIXTURE : 夹具 A 00:47:37 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=90
- ✅ 复用 network=0 — network=0
- ❌ 复用不产生模型请求
- ✅ FD 直读 1MiB — 11-26 00:47:44.765 27054 28831 I FIXTURE : 夹具 A 00:47:44 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-26 00:48:02.676 27186 29446 I FIXTURE : 夹具 A 00:48:02 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=114
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-26 00:48:09.662 27186 29446 I FIXTURE : 夹具 A 00:48:09 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-26 02:32:54.994  6703  9288 I FIXTURE : 夹具 A 02:32:54 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=96
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-26 02:33:02.573  6703  9288 I FIXTURE : 夹具 A 02:33:02 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-27 00:47:19.759 18750 19508 I FIXTURE : 夹具 A 00:47:19 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=90
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-27 00:47:27.063 18750 19508 I FIXTURE : 夹具 A 00:47:27 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-27 01:26:59.266 16666 17376 I FIXTURE : 夹具 A 01:26:59 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=106
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-27 01:27:06.575 16666 17376 I FIXTURE : 夹具 A 01:27:06 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-27 02:03:46.662  4370  7000 I FIXTURE : 夹具 A 02:03:46 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=108
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-27 02:03:54.589  4370  7000 I FIXTURE : 夹具 A 02:03:54 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-27 02:04:45.388  7154  8340 I FIXTURE : 夹具 A 02:04:45 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=79
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-27 02:04:52.802  7154  8340 I FIXTURE : 夹具 A 02:04:52 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-27 15:49:40.498 16603 17311 I FIXTURE : 夹具 A 15:49:40 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=110
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-27 15:49:48.632 16603 17311 I FIXTURE : 夹具 A 15:49:48 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ✅ 共享目录约等于两个实体之和 — shared=590.7 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 未通过

- ✅ asr 下载完成 — 11-28 16:54:25.839 26211 27386 I FIXTURE : 夹具 A 16:54:25 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=92
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-28 16:54:33.953 26211 27386 I FIXTURE : 夹具 A 16:54:33 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ❌ 共享目录约等于两个实体之和 — shared=820.9 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 未通过

- ✅ asr 下载完成 — 11-28 17:36:42.379 21465 22602 I FIXTURE : 夹具 A 17:36:42 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=122
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-28 17:36:50.691 21465 22602 I FIXTURE : 夹具 A 17:36:50 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ❌ 共享目录约等于两个实体之和 — shared=820.9 MiB / expected≈590.1 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-28 17:57:50.948  5630  7380 I FIXTURE : 夹具 A 17:57:50 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=103
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-28 17:57:59.163  5630  7380 I FIXTURE : 夹具 A 17:57:59 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ✅ 共享目录只有已发布的实体 — packages=820.8 MiB / 声明总和≈819.9 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 11-28 18:16:43.303 19107 19780 I FIXTURE : 夹具 A 18:16:43 ensure key=asr-streaming result=Ready bytes=157290496 network=0 resumedFrom=0 elapsedMs=117
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 11-28 18:16:50.843 19107 19780 I FIXTURE : 夹具 A 18:16:50 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ✅ 共享目录只有已发布的实体 — packages=820.8 MiB / 声明总和≈819.9 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 12-07 14:31:01.844 27587 28748 I FIXTURE : 夹具 A 14:31:01 ensure key=asr-streaming result=Ready bytes=157290496 network=157290496 resumedFrom=0 elapsedMs=58368
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 12-07 14:31:12.499 27587 28748 I FIXTURE : 夹具 A 14:31:12 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ✅ 共享目录只有已发布的实体 — packages=820.8 MiB / 声明总和≈819.9 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。

## A16 复用零网络、FD 直读、单份实体 · 通过

- ✅ asr 下载完成 — 12-07 16:51:13.356 29562 30809 I FIXTURE : 夹具 A 16:51:13 ensure key=asr-streaming result=Ready bytes=157290496 network=157290496 resumedFrom=0 elapsedMs=57057
- ✅ 复用 network=0 — network=0
- ✅ 复用不产生模型请求 — 0 条
- ✅ FD 直读 1MiB — 12-07 16:51:24.915 29562 30809 I FIXTURE : 夹具 A 16:51:24 read key=embedding-large result=OK entry=model.onnx sizeBytes=461373440 readBytes=1048576 digest1M=fd51c887691a050bfa4f10402e4373235a1c692d802a3114664b97942590719b fdSeekable=try readMs=1
- ✅ 共享目录只有已发布的实体 — packages=820.8 MiB / 声明总和≈819.9 MiB
- ✅ App 私有目录没有整包副本 — private=0 KiB

同一设备只保留一份实体；读取走 FD，不做整包复制。
