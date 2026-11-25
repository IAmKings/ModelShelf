
## A13 删除失败可重试 · 通过

- ✅ 删除仍给出确定结果 — 11-26 02:15:52.263 21268 23875 I FIXTURE : 夹具 A 02:15:52 delete key=smoke-tiny result=Deleted
- ✅ 之后可重新下载 — 11-26 02:15:58.949 22152 24035 I FIXTURE : 夹具 A 02:15:58 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1759

删除失败不吞错：要么留下死包等待清理，要么明确失败，绝不假装删干净。
