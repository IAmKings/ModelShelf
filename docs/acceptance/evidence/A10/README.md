
## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9449472 字节
- ✅ 重启后从断点补齐 — 11-26 02:02:34.417 16699 17455 I FIXTURE : 夹具 B 02:02:34 ensure key=asr-streaming result=Ready bytes=157290496 network=147853312 resumedFrom=9437184 elapsedMs=50222
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9777152 字节
- ✅ 重启后从断点补齐 — 11-27 00:42:48.968 15480 15944 I FIXTURE : 夹具 B 00:42:48 ensure key=asr-streaming result=Ready bytes=157290496 network=200282112 resumedFrom=9437184 elapsedMs=74055
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9580544 字节
- ✅ 重启后从断点补齐 — 11-27 01:22:27.519 13073 13783 I FIXTURE : 夹具 B 01:22:27 ensure key=asr-streaming result=Ready bytes=157290496 network=200282112 resumedFrom=9437184 elapsedMs=73875
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9449472 字节
- ✅ 重启后从断点补齐 — 11-27 15:45:08.957 13326 14005 I FIXTURE : 夹具 B 15:45:08 ensure key=asr-streaming result=Ready bytes=157290496 network=201330688 resumedFrom=8388608 elapsedMs=73932
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9449472 字节
- ✅ 重启后从断点补齐 — 11-28 16:49:46.691 20656 21429 I FIXTURE : 夹具 B 16:49:46 ensure key=asr-streaming result=Ready bytes=157290496 network=201330688 resumedFrom=8388608 elapsedMs=78213
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9449472 字节
- ✅ 重启后从断点补齐 — 11-28 17:32:08.276 18359 19022 I FIXTURE : 夹具 B 17:32:08 ensure key=asr-streaming result=Ready bytes=157290496 network=147853312 resumedFrom=9437184 elapsedMs=52384
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9580544 字节
- ✅ 重启后从断点补齐 — 11-28 18:12:23.775 15478 16186 I FIXTURE : 夹具 B 18:12:23 ensure key=asr-streaming result=Ready bytes=157290496 network=200282112 resumedFrom=9437184 elapsedMs=68422
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9580544 字节
- ✅ 重启后从断点补齐 — 12-05 00:46:20.440 10041 19440 I FIXTURE : 夹具 B 00:46:20 ensure key=asr-streaming result=Ready bytes=157290496 network=200282112 resumedFrom=9437184 elapsedMs=77785
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。

## A10 空间不足时不产生 READY · 未通过

- ❌ 空间不足被识别
- ✅ 没有留下 READY 标记 — ready exists=False
- ❌ 故障消除后仍能完成

## A10 空间不足时不产生 READY · 未通过

- ❌ 空间不足被识别
- ✅ 没有留下 READY 标记 — ready exists=False
- ❌ 故障消除后仍能完成

## A10 空间不足时不产生 READY · 未通过

- ❌ 空间不足被识别
- ✅ 没有留下 READY 标记 — ready exists=False
- ❌ 故障消除后仍能完成

## A10 空间不足时不产生 READY · 未通过

- ❌ 空间不足被识别
- ❌ 没有留下 READY 标记 — ready exists=True
- ✅ 故障消除后仍能完成 — 12-05 01:15:20.665 24239 30806 I FIXTURE : 夹具 A 01:15:20 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=90

## A10 空间不足时不产生 READY · 通过

- ✅ 空间不足被识别 — 12-05 01:16:28.493 25599 32359 I FIXTURE : 夹具 A 01:16:28 ensure key=smoke-tiny result=Failed code=INSUFFICIENT_SPACE message=空间不足：峰值需要 131584 字节（含提交副本），可用 0 字节
- ✅ 没有留下 READY 标记 — ready exists=False
- ✅ 故障消除后仍能完成 — 12-05 01:16:44.118 25599 32359 I FIXTURE : 夹具 A 01:16:44 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2125

## A10 空间不足时不产生 READY · 通过

- ✅ 空间不足被识别 — 12-07 14:23:26.735 24175 24760 I FIXTURE : 夹具 A 14:23:26 ensure key=smoke-tiny result=Failed code=INSUFFICIENT_SPACE message=空间不足：峰值需要 131584 字节（含提交副本），可用 0 字节
- ✅ 没有留下 READY 标记 — ready exists=False
- ✅ 故障消除后仍能完成 — 12-07 14:23:42.112 24175 24760 I FIXTURE : 夹具 A 14:23:42 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2350

## A10 空间不足时不产生 READY · 通过

- ✅ 空间不足被识别 — 12-07 16:46:47.306 27359 27921 I FIXTURE : 夹具 A 16:46:47 ensure key=smoke-tiny result=Failed code=INSUFFICIENT_SPACE message=空间不足：峰值需要 131584 字节（含提交副本），可用 0 字节
- ✅ 没有留下 READY 标记 — ready exists=False
- ✅ 故障消除后仍能完成 — 12-07 16:47:02.217 27359 27921 I FIXTURE : 夹具 A 16:47:02 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1925
