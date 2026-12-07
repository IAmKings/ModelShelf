
## A57 路径型引擎：无全盘权限时按子集复制 · 未通过

- ✅ 需求预估不需要全盘权限 — 12-04 23:44:46.933  1487  3205 I FIXTURE : 夹具 A 23:44:46 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/config.json bytes=66048 reused=false fileBytes=512 readBytes=512 digest1M=6f02b51c045624d2
- ❌ 复制到私有路径并读出 1MiB — 12-04 23:44:46.933  1487  3205 I FIXTURE : 夹具 A 23:44:46 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/config.json bytes=66048 reused=false fileBytes=512 readBytes=512 digest1M=6f02b51c045624d2
- ✅ 首次复制命中 reused=false — 12-04 23:44:46.933  1487  3205 I FIXTURE : 夹具 A 23:44:46 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/config.json bytes=66048 reused=false fileBytes=512 readBytes=512 digest1M=6f02b51c045624d2
- ✅ 第二次命中 reused=true — 12-04 23:44:50.803  1487  3205 I FIXTURE : 夹具 A 23:44:50 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/config.json bytes=66048 reused=true fileBytes=512 readBytes=512 digest1M=6f02b51c045624d2
- ✅ 未知文件显式失败 — pathForBad

## A57 路径型引擎：无全盘权限时按子集复制 · 通过

- ✅ 需求预估不需要全盘权限 — 12-04 23:45:48.774  2262  4166 I FIXTURE : 夹具 A 23:45:48 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 复制到私有路径，返回 entry 文件 — 12-04 23:45:48.774  2262  4166 I FIXTURE : 夹具 A 23:45:48 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 能按路径读出内容 — 12-04 23:45:48.774  2262  4166 I FIXTURE : 夹具 A 23:45:48 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 首次复制命中 reused=false — 12-04 23:45:48.774  2262  4166 I FIXTURE : 夹具 A 23:45:48 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 第二次命中 reused=true — 12-04 23:45:53.090  2262  4166 I FIXTURE : 夹具 A 23:45:53 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=true fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 未知文件显式失败 — pathForBad

## A57 路径型引擎：无全盘权限时按子集复制 · 通过

- ✅ 需求预估不需要全盘权限 — 12-07 15:02:18.934 26708 27179 I FIXTURE : 夹具 A 15:02:18 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 复制到私有路径，返回 entry 文件 — 12-07 15:02:18.934 26708 27179 I FIXTURE : 夹具 A 15:02:18 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 能按路径读出内容 — 12-07 15:02:18.934 26708 27179 I FIXTURE : 夹具 A 15:02:18 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 首次复制命中 reused=false — 12-07 15:02:18.934 26708 27179 I FIXTURE : 夹具 A 15:02:18 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 第二次命中 reused=true — 12-07 15:02:27.859 26708 27179 I FIXTURE : 夹具 A 15:02:27 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=true fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 未知文件显式失败 — pathForBad

## A57 路径型引擎：无全盘权限时按子集复制 · 通过

- ✅ 需求预估不需要全盘权限 — 12-07 17:20:00.412 27482 27965 I FIXTURE : 夹具 A 17:20:00 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 复制到私有路径，返回 entry 文件 — 12-07 17:20:00.412 27482 27965 I FIXTURE : 夹具 A 17:20:00 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 能按路径读出内容 — 12-07 17:20:00.412 27482 27965 I FIXTURE : 夹具 A 17:20:00 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 首次复制命中 reused=false — 12-07 17:20:00.412 27482 27965 I FIXTURE : 夹具 A 17:20:00 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=false fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 第二次命中 reused=true — 12-07 17:20:09.411 27482 27965 I FIXTURE : 夹具 A 17:20:09 pathFor result=Copied path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/payload/weights.bin bytes=66048 reused=true fileBytes=65536 readBytes=65536 digest1M=56aa34ac5be40621
- ✅ 未知文件显式失败 — pathForBad
