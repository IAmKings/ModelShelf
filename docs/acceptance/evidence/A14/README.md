
## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动
- ✅ 跨进程删除被 BUSY 拒绝 — 11-26 00:43:51.121 25690 27140 I FIXTURE : 夹具 B 00:43:51 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-26 00:43:54.951 25690 27140 I FIXTURE : 夹具 B 00:43:54 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.5s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动
- ✅ 跨进程删除被 BUSY 拒绝 — 11-26 02:29:37.051  2418  5688 I FIXTURE : 夹具 B 02:29:37 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-26 02:29:41.263  2418  5688 I FIXTURE : 夹具 B 02:29:41 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.8s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动
- ✅ 跨进程删除被 BUSY 拒绝 — 11-26 12:10:54.027 22661 23363 I FIXTURE : 夹具 B 12:10:54 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-26 12:10:58.068 22661 23363 I FIXTURE : 夹具 B 12:10:58 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.5s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 未通过

- ✅ A 已持锁
- ❌ B 已启动
- ❌ 跨进程删除被 BUSY 拒绝 — 超时
- ✅ A 被杀后 B 立刻拿到锁 — 11-26 14:31:28.040 18878 20298 I FIXTURE : 夹具 B 14:31:28 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 2.6s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 未通过

- ✅ A 已持锁
- ❌ B 已启动 — 前台=mCurrentFocus=Window{b5e816e u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-26 14:35:15.329 25108 25643 I FIXTURE : 夹具 B 14:35:15 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-26 14:35:19.355 25108 25643 I FIXTURE : 夹具 B 14:35:19 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.5s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{3ebb33a u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-26 14:35:46.033 25544 26080 I FIXTURE : 夹具 B 14:35:46 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-26 14:35:50.430 25544 26080 I FIXTURE : 夹具 B 14:35:50 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 4.7s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{5c6ee13 u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-27 00:46:47.948 18392 18846 I FIXTURE : 夹具 B 00:46:47 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-27 00:46:51.931 18392 18846 I FIXTURE : 夹具 B 00:46:51 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.5s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{54bfa86 u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-27 01:26:28.028 16227 16761 I FIXTURE : 夹具 B 01:26:28 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-27 01:26:32.048 16227 16761 I FIXTURE : 夹具 B 01:26:32 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.6s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{a55a61a u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-27 15:49:06.517 16262 16702 I FIXTURE : 夹具 B 15:49:06 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-27 15:49:10.814 16262 16702 I FIXTURE : 夹具 B 15:49:10 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.8s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{51a2e7c u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-28 16:53:51.989 25659 26376 I FIXTURE : 夹具 B 16:53:51 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-28 16:53:56.178 25659 26376 I FIXTURE : 夹具 B 16:53:56 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.8s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{6d289ae u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-28 17:36:06.306 21150 21568 I FIXTURE : 夹具 B 17:36:06 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-28 17:36:10.718 21150 21568 I FIXTURE : 夹具 B 17:36:10 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 4.0s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{f732658 u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 11-28 18:16:11.185 18778 19204 I FIXTURE : 夹具 B 18:16:11 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 11-28 18:16:15.358 18778 19204 I FIXTURE : 夹具 B 18:16:15 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 3.7s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 未通过

- ❌ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{809e048 u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ❌ 跨进程删除被 BUSY 拒绝 — 超时
- ✅ A 被杀后 B 立刻拿到锁 — 12-07 14:28:46.616 26769 27882 I FIXTURE : 夹具 B 14:28:46 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 4.3s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{21c2144 u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 12-07 15:33:12.908 11459 11824 I FIXTURE : 夹具 B 15:33:12 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 12-07 15:33:18.405 11459 11824 I FIXTURE : 夹具 B 15:33:18 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 5.1s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 未通过

- ❌ A 已持锁
- ✅ B 已启动 — 前台=mCurrentFocus=Window{bc7d6c2 u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ❌ 跨进程删除被 BUSY 拒绝 — 超时
- ✅ A 被杀后 B 立刻拿到锁 — 12-07 16:49:36.213 28697 29924 I FIXTURE : 夹具 B 16:49:36 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 5.3s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。

## A14 进程死亡后锁被内核释放 · 通过

- ✅ A 已持锁 — 12-07 17:28:17.187 31060 31198 I FIXTURE : 夹具 A 17:28:17 hold entry=weights.bin sizeBytes=65536 state=held
- ✅ B 已启动 — 前台=mCurrentFocus=Window{2114d82 u0 com.modelshelf.fixture.beta/com.modelshelf.fixture.beta.MainActivity}
- ✅ 跨进程删除被 BUSY 拒绝 — 12-07 17:28:24.951 31166 31391 I FIXTURE : 夹具 B 17:28:24 delete key=smoke-tiny result=Busy message=包仍被读取中，已阻止删除
- ✅ A 被杀后 B 立刻拿到锁 — 12-07 17:28:30.397 31166 31391 I FIXTURE : 夹具 B 17:28:30 delete key=smoke-tiny result=Deleted
- ✅ 等待时间远小于自然释放（20s） — 5.0s
- ✅ 随后可重新下载

进程死亡即释放 FileLock；BUSY 判定在跨进程下同样成立。
