
## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-26 02:15:52.263 21268 23875 I FIXTURE : 夹具 A 02:15:52 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-26 02:15:58.949 22152 24035 I FIXTURE : 夹具 A 02:15:58 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1759

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-27 00:46:30.820 16002 18329 I FIXTURE : 夹具 A 00:46:30 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-27 00:46:37.459 16707 18522 I FIXTURE : 夹具 A 00:46:37 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1706

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-27 01:26:10.544 13837 16175 I FIXTURE : 夹具 A 01:26:10 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-27 01:26:17.299 14521 16411 I FIXTURE : 夹具 A 01:26:17 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1733

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-27 15:48:49.014 14060 16201 I FIXTURE : 夹具 A 15:48:49 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-27 15:48:55.844 14652 16390 I FIXTURE : 夹具 A 15:48:55 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1880

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-28 16:53:34.565 21502 25540 I FIXTURE : 夹具 A 16:53:34 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-28 16:53:41.223 22457 25855 I FIXTURE : 夹具 A 16:53:41 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1812

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-28 17:35:47.756 19079 21092 I FIXTURE : 夹具 A 17:35:47 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-28 17:35:54.429 19571 21247 I FIXTURE : 夹具 A 17:35:54 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1649

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-28 18:15:54.597 16246 18722 I FIXTURE : 夹具 A 18:15:54 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-28 18:16:01.079 17161 18883 I FIXTURE : 夹具 A 18:16:01 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1576

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 12-05 00:46:25.920 10662 20155 I FIXTURE : 夹具 A 00:46:25 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 12-05 00:46:32.661 19036 20326 I FIXTURE : 夹具 A 00:46:32 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1786

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。

## A13 删除失败可重试 · 未通过

- ❌ 删除失败进入 CLEANUP_PENDING
- ✅ 留下 delete.pending — pending=True
- ✅ cleanup 完成删除 — 12-05 00:54:55.181 20216 23132 I FIXTURE : 夹具 A 00:54:55 cleanup staging=1 deletions=1 freed=239049566 skipped=[]
- ✅ 包目录被删干净 — dir gone=True

## A13 删除失败可重试 · 未通过

- ❌ 删除失败进入 CLEANUP_PENDING
- ✅ 留下 delete.pending — pending=True
- ❌ cleanup 完成删除
- ❌ 包目录被删干净 — dir gone=False

## A13 删除失败可重试 · 通过

- ✅ 删除失败进入 CLEANUP_PENDING — 12-05 01:29:26.783  6652  8903 I FIXTURE : 夹具 A 01:29:26 delete key=smoke-tiny result=Failed code=CLEANUP_PENDING
- ✅ 留下 delete.pending — pending=True
- ✅ cleanup 完成删除 — 12-05 01:29:37.252  6652  8903 I FIXTURE : 夹具 A 01:29:37 cleanup staging=0 deletions=1 freed=66048 skipped=[]
- ✅ 包目录被删干净 — dir gone=True

## A13 删除失败可重试 · 通过

- ✅ 删除失败进入 CLEANUP_PENDING — 12-07 14:27:52.940 24810 27127 I FIXTURE : 夹具 A 14:27:52 delete key=smoke-tiny result=Failed code=CLEANUP_PENDING
- ✅ 留下 delete.pending — pending=True
- ✅ cleanup 完成删除 — 12-07 14:28:02.821 24810 27127 I FIXTURE : 夹具 A 14:28:02 cleanup staging=0 deletions=1 freed=66048 skipped=[]
- ✅ 包目录被删干净 — dir gone=True

## A13 删除失败可重试 · 通过

- ✅ 删除失败进入 CLEANUP_PENDING — 12-07 16:48:07.940 27970 29087 I FIXTURE : 夹具 A 16:48:07 delete key=smoke-tiny result=Failed code=CLEANUP_PENDING
- ✅ 留下 delete.pending — pending=True
- ✅ cleanup 完成删除 — 12-07 16:48:17.147 27970 29087 I FIXTURE : 夹具 A 16:48:17 cleanup staging=0 deletions=1 freed=66048 skipped=[]
- ✅ 包目录被删干净 — dir gone=True
