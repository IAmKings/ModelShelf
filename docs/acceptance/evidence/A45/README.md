
## A45 多源：主源 404 → 备用源成功 · 未通过

- ❌ 切源后下载成功 — 超时
- ❌ networkBytes 大于 0
- ❌ 包已就绪

主源失败按顺序切到备用源，最终得到同一个 sha256。

## A45 多源：主源 404 → 备用源成功 · 通过

- ✅ 切源后下载成功 — 11-30 11:39:01.684 16334 17425 I FIXTURE : 夹具 A 11:39:01 multiSource result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=3319
- ✅ networkBytes 大于 0 — 11-30 11:39:01.684 16334 17425 I FIXTURE : 夹具 A 11:39:01 multiSource result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=3319
- ✅ 包已就绪

主源失败按顺序切到备用源，最终得到同一个 sha256。
