
## A12 加载句柄阻止删除，关闭后可删除 · 未通过

- ✅ 句柄已持有 — 11-26 00:40:12.884 23113 25626 I FIXTURE : 夹具 A 00:40:12 hold entry=weights.bin sizeBytes=65536 state=held
- ❌ 删除被拒绝为 BUSY — 超时
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-26 00:40:32.892 23113 25626 I FIXTURE : 夹具 A 00:40:32 hold state=released
- ✅ 关闭后删除成功 — 11-26 00:40:50.306 23113 25626 I FIXTURE : 夹具 A 00:40:50 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-26 00:40:55.670 23113 25626 I FIXTURE : 夹具 A 00:40:55 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1708

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-26 00:43:03.833 24155 26526 I FIXTURE : 夹具 A 00:43:03 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-26 00:43:07.102 24155 26526 I FIXTURE : 夹具 A 00:43:07 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-26 00:43:23.845 24155 26526 I FIXTURE : 夹具 A 00:43:23 hold state=released
- ✅ 关闭后删除成功 — 11-26 00:43:27.294 24155 26526 I FIXTURE : 夹具 A 00:43:27 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-26 00:43:32.190 24155 26526 I FIXTURE : 夹具 A 00:43:32 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1823

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-26 02:28:58.739  4147  6592 I FIXTURE : 夹具 A 02:28:58 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-26 02:29:02.480  4147  6592 I FIXTURE : 夹具 A 02:29:02 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-26 02:29:18.748  4147  6592 I FIXTURE : 夹具 A 02:29:18 hold state=released
- ✅ 关闭后删除成功 — 11-26 02:29:22.214  4147  6592 I FIXTURE : 夹具 A 02:29:22 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-26 02:29:27.358  4147  6592 I FIXTURE : 夹具 A 02:29:27 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1987

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-26 12:10:15.176 20108 22814 I FIXTURE : 夹具 A 12:10:15 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-26 12:10:18.480 20108 22814 I FIXTURE : 夹具 A 12:10:18 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-26 12:10:35.185 20108 22814 I FIXTURE : 夹具 A 12:10:35 hold state=released
- ✅ 关闭后删除成功 — 11-26 12:10:39.027 20108 22814 I FIXTURE : 夹具 A 12:10:39 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-26 12:10:44.201 20108 22814 I FIXTURE : 夹具 A 12:10:44 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2023

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-26 12:32:33.350 23710 26845 I FIXTURE : 夹具 A 12:32:33 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-26 12:32:36.652 23710 26845 I FIXTURE : 夹具 A 12:32:36 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-26 12:32:53.356 23710 26845 I FIXTURE : 夹具 A 12:32:53 hold state=released
- ✅ 关闭后删除成功 — 11-26 12:32:56.879 23710 26845 I FIXTURE : 夹具 A 12:32:56 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-26 12:33:01.874 23710 26845 I FIXTURE : 夹具 A 12:33:01 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1938

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-26 14:30:16.904 21772 22798 I FIXTURE : 夹具 A 14:30:16 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-26 14:30:20.722 21772 22798 I FIXTURE : 夹具 A 14:30:20 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-26 14:30:36.910 21772 22798 I FIXTURE : 夹具 A 14:30:36 hold state=released
- ✅ 关闭后删除成功 — 11-26 14:30:41.226 21772 22798 I FIXTURE : 夹具 A 14:30:41 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-26 14:30:47.426 21772 22798 I FIXTURE : 夹具 A 14:30:47 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2232

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-27 00:45:56.156 15677 17913 I FIXTURE : 夹具 A 00:45:56 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-27 00:45:59.683 15677 17913 I FIXTURE : 夹具 A 00:45:59 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-27 00:46:16.161 15677 17913 I FIXTURE : 夹具 A 00:46:16 hold state=released
- ✅ 关闭后删除成功 — 11-27 00:46:20.004 15677 17913 I FIXTURE : 夹具 A 00:46:20 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-27 00:46:25.450 15677 17913 I FIXTURE : 夹具 A 00:46:25 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2186

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-27 01:25:33.696 13531 15762 I FIXTURE : 夹具 A 01:25:33 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-27 01:25:37.319 13531 15762 I FIXTURE : 夹具 A 01:25:37 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-27 01:25:53.702 13531 15762 I FIXTURE : 夹具 A 01:25:53 hold state=released
- ✅ 关闭后删除成功 — 11-27 01:25:57.986 13531 15762 I FIXTURE : 夹具 A 01:25:57 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-27 01:26:05.100 13531 15762 I FIXTURE : 夹具 A 01:26:05 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2206

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-27 15:48:14.304 13758 15791 I FIXTURE : 夹具 A 15:48:14 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-27 15:48:17.859 13758 15791 I FIXTURE : 夹具 A 15:48:17 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-27 15:48:34.309 13758 15791 I FIXTURE : 夹具 A 15:48:34 hold state=released
- ✅ 关闭后删除成功 — 11-27 15:48:37.807 13758 15791 I FIXTURE : 夹具 A 15:48:37 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-27 15:48:43.702 13758 15791 I FIXTURE : 夹具 A 15:48:43 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2349

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-28 16:52:59.930 21114 24688 I FIXTURE : 夹具 A 16:52:59 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-28 16:53:03.533 21114 24688 I FIXTURE : 夹具 A 16:53:03 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-28 16:53:19.940 21114 24688 I FIXTURE : 夹具 A 16:53:19 hold state=released
- ✅ 关闭后删除成功 — 11-28 16:53:23.456 21114 24688 I FIXTURE : 夹具 A 16:53:23 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-28 16:53:29.208 21114 24688 I FIXTURE : 夹具 A 16:53:29 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2391

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-28 17:35:12.383 18788 20689 I FIXTURE : 夹具 A 17:35:12 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-28 17:35:16.003 18788 20689 I FIXTURE : 夹具 A 17:35:16 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-28 17:35:32.388 18788 20689 I FIXTURE : 夹具 A 17:35:32 hold state=released
- ✅ 关闭后删除成功 — 11-28 17:35:36.514 18788 20689 I FIXTURE : 夹具 A 17:35:36 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-28 17:35:42.078 18788 20689 I FIXTURE : 夹具 A 17:35:42 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2049

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-28 18:15:20.275 15920 18279 I FIXTURE : 夹具 A 18:15:20 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-28 18:15:23.875 15920 18279 I FIXTURE : 夹具 A 18:15:23 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-28 18:15:40.284 15920 18279 I FIXTURE : 夹具 A 18:15:40 hold state=released
- ✅ 关闭后删除成功 — 11-28 18:15:43.608 15920 18279 I FIXTURE : 夹具 A 18:15:43 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-28 18:15:49.127 15920 18279 I FIXTURE : 夹具 A 18:15:49 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2182

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 11-29 02:09:10.063  8967  9644 I FIXTURE : 夹具 A 02:09:10 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 11-29 02:09:13.608  8967  9644 I FIXTURE : 夹具 A 02:09:13 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 11-29 02:09:30.073  8967  9644 I FIXTURE : 夹具 A 02:09:30 hold state=released
- ✅ 关闭后删除成功 — 11-29 02:09:33.948  8967  9644 I FIXTURE : 夹具 A 02:09:33 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 11-29 02:09:39.044  8967  9644 I FIXTURE : 夹具 A 02:09:39 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1842

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 12-07 14:27:00.546 24637 26710 I FIXTURE : 夹具 A 14:27:00 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 12-07 14:27:06.410 24637 26710 I FIXTURE : 夹具 A 14:27:06 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 12-07 14:27:20.553 24637 26710 I FIXTURE : 夹具 A 14:27:20 hold state=released
- ✅ 关闭后删除成功 — 12-07 14:27:25.431 24637 26710 I FIXTURE : 夹具 A 14:27:25 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 12-07 14:27:32.655 24637 26710 I FIXTURE : 夹具 A 14:27:32 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2478

共享包锁在句柄生命周期内有效；BUSY 不会动文件。

## A12 加载句柄阻止删除，关闭后可删除 · 通过

- ✅ 句柄已持有 — 12-07 16:47:15.877 27809 28626 I FIXTURE : 夹具 A 16:47:15 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ 删除被拒绝为 BUSY — 12-07 16:47:20.653 27809 28626 I FIXTURE : 夹具 A 16:47:20 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ BUSY 时包仍完整
- ✅ 句柄已关闭 — 12-07 16:47:35.880 27809 28626 I FIXTURE : 夹具 A 16:47:35 hold state=released
- ✅ 关闭后删除成功 — 12-07 16:47:40.975 27809 28626 I FIXTURE : 夹具 A 16:47:40 delete key=smoke-tiny result=Deleted
- ✅ 删除后可以重新下载 — 12-07 16:47:47.550 27809 28626 I FIXTURE : 夹具 A 16:47:47 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1867

共享包锁在句柄生命周期内有效；BUSY 不会动文件。
