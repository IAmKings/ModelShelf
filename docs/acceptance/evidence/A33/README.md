
## A33 兼容缓存骨架 · 未通过

- ✅ 夹具 A 可用 — 11-26 20:03:51.852  8475 11178 I FIXTURE : 夹具 A 20:03:51 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 默认不写缓存 — ls: files/model-cache: No such file or directory
- ✅ 首次写入缓存 — 11-26 20:03:56.201  8475 11178 I FIXTURE : 夹具 A 20:03:56 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c
- ❌ 再次命中复用 — 11-26 20:03:56.201  8475 11178 I FIXTURE : 夹具 A 20:03:56 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c
- ✅ 私有缓存目录有数据 — 87	files/model-cache

## A33 兼容缓存骨架 · 通过

- ✅ 夹具 A 可用 — 11-26 20:04:15.942  8948 11437 I FIXTURE : 夹具 A 20:04:15 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 默认不写缓存 — ls: files/model-cache: No such file or directory
- ✅ 首次写入缓存 — 11-26 20:04:20.375  8948 11437 I FIXTURE : 夹具 A 20:04:20 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c
- ✅ 再次命中复用 — 11-26 20:04:24.227  8948 11437 I FIXTURE : 夹具 A 20:04:24 cache enabled result=Ready bytes=66048 reused=true path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c
- ✅ 私有缓存目录有数据 — 87	files/model-cache
