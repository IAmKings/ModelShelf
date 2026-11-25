
## A10 杀进程不留半成品 · 通过

- ✅ 没有 READY
- ✅ 暂存区有断点数据 — 9449472 字节
- ✅ 重启后从断点补齐 — 11-26 02:02:34.417 16699 17455 I FIXTURE : 夹具 B 02:02:34 ensure key=asr-streaming result=Ready bytes=157290496 network=147853312 resumedFrom=9437184 elapsedMs=50222
- ✅ 补齐后 READY 可见

提交顺序固定为 manifest → ready：任何时候被杀，都不会出现「可见但内容不全」的包。
