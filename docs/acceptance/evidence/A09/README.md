
## A09 服务端故障处理 · 未通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-26 01:52:35.520  8652 11310 I FIXTURE : 夹具 A 01:52:35 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1669
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-26 01:52:42.252 10308 11487 I FIXTURE : 夹具 A 01:52:42 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1477
- ✅ 产物完整
- ❌ 206 的起点与请求不符 → Failed — 11-26 01:52:48.846 10611 11672 I FIXTURE : 夹具 A 01:52:48 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1581
- ❌ 没有留下 READY
- ✅ 暂存区已清理 — staging/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c: ''
- ✅ 内容与清单不符 → Failed — 11-26 01:53:10.774 11379 11866 I FIXTURE : 夹具 A 01:53:10 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ❌ 没有留下 READY
- ✅ 暂存区已清理 — staging/98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 未通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-26 01:53:57.343 11548 12224 I FIXTURE : 夹具 A 01:53:57 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1599
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-26 01:54:03.963 11753 12405 I FIXTURE : 夹具 A 01:54:03 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1544
- ✅ 产物完整
- ❌ 206 起点不符 → Failed — 11-26 01:54:44.775 12286 12900 I FIXTURE : 夹具 A 01:54:44 ensure key=smoke-tiny result=Ready bytes=66048 network=65536 resumedFrom=0 elapsedMs=1062
- ❌ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-26 01:55:07.513 12459 13078 I FIXTURE : 夹具 A 01:55:07 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 未通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-26 01:55:41.535 12963 13677 I FIXTURE : 夹具 A 01:55:41 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1478
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-26 01:55:47.853 13130 13857 I FIXTURE : 夹具 A 01:55:47 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1581
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ❌ 206 起点不符 → Failed — 11-26 01:57:29.178 13729 14432 I FIXTURE : 夹具 A 01:57:29 ensure key=asr-streaming result=Ready bytes=157290496 network=157290496 resumedFrom=19922944 elapsedMs=55036
- ❌ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-26 01:57:50.483 13912 14933 I FIXTURE : 夹具 A 01:57:50 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-26 01:59:09.235 14488 15664 I FIXTURE : 夹具 A 01:59:09 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1691
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-26 01:59:16.138 14995 15839 I FIXTURE : 夹具 A 01:59:16 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1689
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-26 02:00:02.571 15715 16463 I FIXTURE : 夹具 A 02:00:02 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-26 02:00:23.571 15903 16648 I FIXTURE : 夹具 A 02:00:23 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 未通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-26 14:27:50.698 19025 20921 I FIXTURE : 夹具 A 14:27:50 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1700
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-26 14:27:57.799 20043 21107 I FIXTURE : 夹具 A 14:27:57 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1561
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ❌ 206 起点不符 → Failed — 11-26 14:29:42.773 20984 21715 I FIXTURE : 夹具 A 14:29:42 ensure key=asr-streaming result=Ready bytes=157290496 network=157290496 resumedFrom=19922944 elapsedMs=58131
- ❌ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-26 14:30:04.498 21160 22339 I FIXTURE : 夹具 A 14:30:04 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-26 14:33:43.404 22687 24116 I FIXTURE : 夹具 A 14:33:43 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1639
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-26 14:33:50.231 22852 24311 I FIXTURE : 夹具 A 14:33:50 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1679
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-26 14:34:36.164 24176 24890 I FIXTURE : 夹具 A 14:34:36 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-26 14:34:57.478 24387 25058 I FIXTURE : 夹具 A 14:34:57 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-27 00:39:34.328 12090 14118 I FIXTURE : 夹具 A 00:39:34 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1562
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-27 00:39:40.697 13176 14340 I FIXTURE : 夹具 A 00:39:40 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1652
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-27 00:40:27.405 14217 14908 I FIXTURE : 夹具 A 00:40:27 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-27 00:40:47.350 14397 15064 I FIXTURE : 夹具 A 00:40:47 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-27 01:19:12.043 10175 12137 I FIXTURE : 夹具 A 01:19:12 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1758
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-27 01:19:18.749 11265 12327 I FIXTURE : 夹具 A 01:19:18 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1522
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-27 01:20:04.830 12194 12856 I FIXTURE : 夹具 A 01:20:04 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-27 01:20:26.219 12380 13020 I FIXTURE : 夹具 A 01:20:26 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-27 15:16:45.901 24399 26277 I FIXTURE : 夹具 A 15:16:45 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1930
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-27 15:16:52.875 25427 26449 I FIXTURE : 夹具 A 15:16:52 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1764
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-27 15:17:40.075 26332 26967 I FIXTURE : 夹具 A 15:17:40 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-27 15:18:02.114 26502 27129 I FIXTURE : 夹具 A 15:18:02 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-27 15:41:48.175 10545 12376 I FIXTURE : 夹具 A 15:41:48 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1714
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-27 15:41:56.398 11545 12565 I FIXTURE : 夹具 A 15:41:56 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1703
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-27 15:42:43.850 12450 13107 I FIXTURE : 夹具 A 15:42:43 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-27 15:43:05.134 12623 13268 I FIXTURE : 夹具 A 15:43:05 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-28 16:46:24.670 17671 19688 I FIXTURE : 夹具 A 16:46:24 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2076
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-28 16:46:31.491 18826 19858 I FIXTURE : 夹具 A 16:46:31 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1907
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-28 16:47:17.879 19741 20447 I FIXTURE : 夹具 A 16:47:17 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-28 16:47:40.533 19911 20602 I FIXTURE : 夹具 A 16:47:40 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-28 17:29:10.424 15379 17422 I FIXTURE : 夹具 A 17:29:10 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1834
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-28 17:29:18.464 16453 17600 I FIXTURE : 夹具 A 17:29:18 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1793
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-28 17:30:05.930 17478 18140 I FIXTURE : 夹具 A 17:30:05 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19931083，实际 bytes 19926987-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-28 17:30:27.283 17655 18303 I FIXTURE : 夹具 A 17:30:27 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-28 18:09:14.266 12272 14491 I FIXTURE : 夹具 A 18:09:14 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1696
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-28 18:09:21.816 13455 14679 I FIXTURE : 夹具 A 18:09:21 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1690
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-28 18:10:09.208 14557 15245 I FIXTURE : 夹具 A 18:10:09 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-28 18:10:29.954 14733 15409 I FIXTURE : 夹具 A 18:10:29 ensure key=asr-streaming result=Failed code=HASH_MISMATCH message=文件 decoder.onnx 摘要不符：期望 eabf698bc1bd17c210595f1bbfee5f2874b30d0b71d74f0a285853285a5e38c8 实际 8acbbd23c65690a89c5fe79471a1142bbcc4ed28ec4e2ec42171fad308b0e28f
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 11-30 11:39:56.110 17872 18440 I FIXTURE : 夹具 A 11:39:56 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1510
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 11-30 11:40:03.041 18058 18619 I FIXTURE : 夹具 A 11:40:03 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2030
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 11-30 11:40:50.334 18500 19182 I FIXTURE : 夹具 A 11:40:50 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=文件 decoder.onnx 的所有源都失败：
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 11-30 11:41:11.756 18677 19343 I FIXTURE : 夹具 A 11:41:11 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=文件 decoder.onnx 的所有源都失败：
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 12-07 14:21:32.956 20416 23315 I FIXTURE : 夹具 A 14:21:32 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2031
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 12-07 14:21:41.256 21441 23522 I FIXTURE : 夹具 A 14:21:41 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1928
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 12-07 14:22:30.812 23368 24127 I FIXTURE : 夹具 A 14:22:30 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=文件 decoder.onnx 的所有源都失败：｜  - 源 1/1 http://127.0.0.1:8080/models/asr-streaming/1/decoder.onnx：Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 12-07 14:22:53.737 23582 24298 I FIXTURE : 夹具 A 14:22:53 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=文件 decoder.onnx 的所有源都失败：｜  - 源 1/1 http://127.0.0.1:8080/models/asr-streaming/1/decoder.onnx：摘要不符
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。

## A09 服务端故障处理 · 通过

- ✅ 服务器忽略 Range 回 200 → Ready — 12-07 16:44:52.747 24373 26561 I FIXTURE : 夹具 A 16:44:52 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1631
- ✅ 产物完整
- ✅ 服务器回 416 → Ready — 12-07 16:45:01.569 25618 26748 I FIXTURE : 夹具 A 16:45:01 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1888
- ✅ 产物完整
- ✅ 断点数据已落盘 — 暂存 20025344 字节
- ✅ 206 起点不符 → Failed — 12-07 16:45:51.585 26624 27311 I FIXTURE : 夹具 A 16:45:51 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=文件 decoder.onnx 的所有源都失败：｜  - 源 1/1 http://127.0.0.1:8080/models/asr-streaming/1/decoder.onnx：Content-Range 起点不符：期望 19922944，实际 bytes 19918848-52428799/52428800
- ✅ 没有留下 READY
- ✅ 内容与清单不符 → Failed — 12-07 16:46:13.775 26807 27479 I FIXTURE : 夹具 A 16:46:13 ensure key=asr-streaming result=Failed code=TRANSFER_FAILED message=文件 decoder.onnx 的所有源都失败：｜  - 源 1/1 http://127.0.0.1:8080/models/asr-streaming/1/decoder.onnx：摘要不符
- ✅ 没有留下 READY
- ✅ 暂存区已清理 — staging: ''

把「服务端坏了」与「模型坏了」都收敛到稳定错误码，且失败不留可见产物。
