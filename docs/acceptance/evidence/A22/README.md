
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
