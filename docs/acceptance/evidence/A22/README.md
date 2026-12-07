
## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-26 12:10:03.003 19957 22599 I FIXTURE : 夹具 A 12:10:03 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-26 12:10:03.004 19957 22599 I FIXTURE : 夹具 A 12:10:03 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-26 12:10:03.303 19957 22599 I FIXTURE : 夹具 A 12:10:03 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-26 12:32:28.272 23415 26671 I FIXTURE : 夹具 A 12:32:28 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-26 12:32:28.273 23415 26671 I FIXTURE : 夹具 A 12:32:28 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-26 12:32:28.542 23415 26671 I FIXTURE : 夹具 A 12:32:28 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-26 15:31:32.660 27694 10046 I FIXTURE : 夹具 A 15:31:32 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-26 15:31:32.661 27694 10046 I FIXTURE : 夹具 A 15:31:32 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-26 15:31:32.928 27694 10046 I FIXTURE : 夹具 A 15:31:32 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 未通过

- ❌ 第二个句柄打开成功 — 超时
- ❌ 关闭第一个后第二个仍可用 — 超时
- ❌ 全部关闭后可以重新打开 — 超时

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 未通过

- ❌ 第二个句柄打开成功 — 超时
- ❌ 关闭第一个后第二个仍可用 — 超时
- ❌ 全部关闭后可以重新打开 — 超时

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 未通过

- ❌ 第二个句柄打开成功 — 超时
- ❌ 关闭第一个后第二个仍可用 — 超时
- ❌ 全部关闭后可以重新打开 — 超时

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-27 01:07:53.119 29545  2017 I FIXTURE : 夹具 A 01:07:53 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-27 01:07:53.120 29545  2017 I FIXTURE : 夹具 A 01:07:53 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-27 01:07:53.419 29545  2017 I FIXTURE : 夹具 A 01:07:53 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-27 01:28:58.738 18652 19548 I FIXTURE : 夹具 A 01:28:58 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-27 01:28:58.738 18652 19548 I FIXTURE : 夹具 A 01:28:58 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-27 01:28:59.016 18652 19548 I FIXTURE : 夹具 A 01:28:59 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-27 01:40:04.960 27019 27648 I FIXTURE : 夹具 A 01:40:04 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-27 01:40:04.961 27019 27648 I FIXTURE : 夹具 A 01:40:04 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-27 01:40:05.162 27019 27648 I FIXTURE : 夹具 A 01:40:05 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-27 01:44:44.159 30895 31538 I FIXTURE : 夹具 A 01:44:44 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-27 01:44:44.160 30895 31538 I FIXTURE : 夹具 A 01:44:44 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-27 01:44:44.382 30895 31538 I FIXTURE : 夹具 A 01:44:44 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-27 15:51:45.240 18541 19303 I FIXTURE : 夹具 A 15:51:45 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-27 15:51:45.244 18541 19303 I FIXTURE : 夹具 A 15:51:45 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-27 15:51:45.566 18541 19303 I FIXTURE : 夹具 A 15:51:45 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-27 16:03:06.473 26136 26684 I FIXTURE : 夹具 A 16:03:06 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-27 16:03:06.473 26136 26684 I FIXTURE : 夹具 A 16:03:06 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-27 16:03:06.716 26136 26684 I FIXTURE : 夹具 A 16:03:06 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-28 16:56:33.531 29770 31192 I FIXTURE : 夹具 A 16:56:33 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-28 16:56:33.532 29770 31192 I FIXTURE : 夹具 A 16:56:33 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-28 16:56:33.818 29770 31192 I FIXTURE : 夹具 A 16:56:33 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-28 17:38:48.349 24942 26366 I FIXTURE : 夹具 A 17:38:48 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-28 17:38:48.349 24942 26366 I FIXTURE : 夹具 A 17:38:48 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-28 17:38:48.650 24942 26366 I FIXTURE : 夹具 A 17:38:48 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-28 18:18:45.490 21039 21785 I FIXTURE : 夹具 A 18:18:45 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-28 18:18:45.490 21039 21785 I FIXTURE : 夹具 A 18:18:45 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-28 18:18:45.788 21039 21785 I FIXTURE : 夹具 A 18:18:45 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 11-29 02:09:44.509  9219 10060 I FIXTURE : 夹具 A 02:09:44 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 11-29 02:09:44.509  9219 10060 I FIXTURE : 夹具 A 02:09:44 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 11-29 02:09:44.830  9219 10060 I FIXTURE : 夹具 A 02:09:44 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 12-07 14:34:00.627 30678 31559 I FIXTURE : 夹具 A 14:34:00 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 12-07 14:34:00.630 30678 31559 I FIXTURE : 夹具 A 14:34:00 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 12-07 14:34:00.917 30678 31559 I FIXTURE : 夹具 A 14:34:00 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。

## A22 同进程双句柄按引用计数共享 · 通过

- ✅ 第二个句柄打开成功 — 12-07 16:54:13.423 32732  2578 I FIXTURE : 夹具 A 16:54:13 handles step=open_second result=OK entry=weights.bin sizeBytes=65536
- ✅ 关闭第一个后第二个仍可用 — 12-07 16:54:13.424 32732  2578 I FIXTURE : 夹具 A 16:54:13 handles step=close_first result=OK
- ✅ 全部关闭后可以重新打开 — 12-07 16:54:13.732 32732  2578 I FIXTURE : 夹具 A 16:54:13 handles result=PASS

共享读锁在进程内按引用计数复用，最后一个句柄关闭才真正释放。
