
## A29 下载队列 · 未通过

- ✅ 第一项开始 — 11-26 17:36:03.410 10228 12630 I MANAGER : 17:36:03 开始下载 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ← http://127.0.0.1:8080/models/asr-streaming/1/manifest.json
- ❌ 第二项进入队列 — 超时
- ✅ 排队期间不下载第二项 — 0 个请求
- ✅ 第一项完成 — 11-26 17:36:03.493 10228 12630 I MANAGER : 17:36:03 下载完成 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 bytes=157290496 network=0 resumedFrom=0
- ❌ 队列自动开始下一项 — 超时
- ❌ 第二项完成 — 11-26 17:36:11.415 10228 12632 I MANAGER : 17:36:11 下载完成 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c bytes=66048 network=0 resumedFrom=0

## A29 下载队列 · 通过

- ✅ 第一项开始 — 11-26 17:39:02.858 11433 13857 I MANAGER : 17:39:02 开始下载 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ← http://127.0.0.1:8080/models/asr-streaming/1/manifest.json
- ✅ 第二项进入队列 — 11-26 17:39:29.205 11433 13856 I MANAGER : 17:39:29 队列 加入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c position=1 bytes=66048
- ✅ 排队期间不下载第二项 — 0 个请求
- ✅ 第一项完成 — 11-26 17:39:52.642 11433 13857 I MANAGER : 17:39:52 下载完成 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 bytes=157290496 network=157290496 resumedFrom=0
- ✅ 队列自动开始下一项 — 11-26 17:39:52.648 11433 13857 I MANAGER : 17:39:52 队列 开始 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c remaining=0
- ✅ 第二项完成 — 11-26 17:39:54.230 11433 13855 I MANAGER : 17:39:54 下载完成 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c bytes=66048 network=66048 resumedFrom=0

## A29 下载队列 · 通过

- ✅ 第一项开始 — 11-26 20:26:53.821 13357 17156 I MANAGER : 20:26:53 开始下载 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ← http://127.0.0.1:8080/models/asr-streaming/1/manifest.json（前台服务）
- ✅ 第二项进入队列 — 11-26 20:27:20.311 13357 17350 I MANAGER : 20:27:20 队列 加入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c position=1 bytes=66048
- ✅ 排队期间不下载第二项 — 0 个请求
- ✅ 第一项完成 — 11-26 20:27:43.388 13357 17157 I MANAGER : 下载完成 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 bytes=157290496 network=157290496 resumedFrom=0
- ✅ 队列自动开始下一项 — 11-26 20:27:43.965 13357 17350 I MANAGER : 20:27:43 队列 开始 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c remaining=0
- ✅ 第二项完成 — 11-26 20:27:46.142 13357 17621 I MANAGER : 下载完成 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c bytes=66048 network=66048 resumedFrom=0
