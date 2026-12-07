
## A18 外部改写被重校验发现且无关文件不受影响 · 未通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-26 01:08:02.527 11465 13843 I FIXTURE : 夹具 A 01:08:02 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 重新下载自愈 — 11-26 01:07:57.857 11465 13843 I FIXTURE : 夹具 A 01:07:57 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=81
- ❌ 修复后校验通过 — 超时
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈过程只服务小包 — 10437 字节

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 未通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-26 01:09:40.953 12791 14664 I FIXTURE : 夹具 A 01:09:40 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-26 01:09:45.235 12791 14664 I FIXTURE : 夹具 A 01:09:45 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-26 01:09:50.779 12791 14664 I FIXTURE : 夹具 A 01:09:50 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1895
- ✅ 修复后校验通过 — 11-26 01:09:54.007 12791 14664 I FIXTURE : 夹具 A 01:09:54 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ❌ 自愈过程只服务小包 — 80492 字节

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 未通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-26 01:10:18.195 12947 15076 I FIXTURE : 夹具 A 01:10:18 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-26 01:10:21.882 12947 15076 I FIXTURE : 夹具 A 01:10:21 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-26 01:10:26.519 12947 15076 I FIXTURE : 夹具 A 01:10:26 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1553
- ✅ 修复后校验通过 — 11-26 01:10:29.304 12947 15076 I FIXTURE : 夹具 A 01:10:29 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ❌ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-26 01:10:49.288 13916 15503 I FIXTURE : 夹具 A 01:10:49 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-26 01:10:53.472 13916 15503 I FIXTURE : 夹具 A 01:10:53 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-26 01:10:58.787 13916 15503 I FIXTURE : 夹具 A 01:10:58 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1751
- ✅ 修复后校验通过 — 11-26 01:11:02.509 13916 15503 I FIXTURE : 夹具 A 01:11:02 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-26 02:33:11.752  7403  9571 I FIXTURE : 夹具 A 02:33:11 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-26 02:33:15.407  7403  9571 I FIXTURE : 夹具 A 02:33:15 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-26 02:33:20.076  7403  9571 I FIXTURE : 夹具 A 02:33:20 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1465
- ✅ 修复后校验通过 — 11-26 02:33:23.048  7403  9571 I FIXTURE : 夹具 A 02:33:23 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-27 00:48:44.443 19560 20753 I FIXTURE : 夹具 A 00:48:44 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-27 00:48:48.279 19560 20753 I FIXTURE : 夹具 A 00:48:48 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-27 00:48:53.169 19560 20753 I FIXTURE : 夹具 A 00:48:53 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1645
- ✅ 修复后校验通过 — 11-27 00:48:57.021 19560 20753 I FIXTURE : 夹具 A 00:48:57 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-27 01:28:24.108 17427 18590 I FIXTURE : 夹具 A 01:28:24 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-27 01:28:27.828 17427 18590 I FIXTURE : 夹具 A 01:28:27 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-27 01:28:32.560 17427 18590 I FIXTURE : 夹具 A 01:28:32 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1600
- ✅ 修复后校验通过 — 11-27 01:28:36.413 17427 18590 I FIXTURE : 夹具 A 01:28:36 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-27 15:51:07.741 17361 18486 I FIXTURE : 夹具 A 15:51:07 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-27 15:51:11.635 17361 18486 I FIXTURE : 夹具 A 15:51:11 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-27 15:51:16.943 17361 18486 I FIXTURE : 夹具 A 15:51:16 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1915
- ✅ 修复后校验通过 — 11-27 15:51:21.140 17361 18486 I FIXTURE : 夹具 A 15:51:21 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-28 16:55:54.338 27469 29674 I FIXTURE : 夹具 A 16:55:54 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-28 16:55:58.634 27469 29674 I FIXTURE : 夹具 A 16:55:58 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-28 16:56:04.445 27469 29674 I FIXTURE : 夹具 A 16:56:04 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1753
- ✅ 修复后校验通过 — 11-28 16:56:08.391 27469 29674 I FIXTURE : 夹具 A 16:56:08 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-28 17:38:10.878 22713 24852 I FIXTURE : 夹具 A 17:38:10 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-28 17:38:15.119 22713 24852 I FIXTURE : 夹具 A 17:38:15 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-28 17:38:20.324 22713 24852 I FIXTURE : 夹具 A 17:38:20 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1525
- ✅ 修复后校验通过 — 11-28 17:38:23.621 22713 24852 I FIXTURE : 夹具 A 17:38:23 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 11-28 18:18:08.717 19840 20986 I FIXTURE : 夹具 A 18:18:08 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 11-28 18:18:12.635 19840 20986 I FIXTURE : 夹具 A 18:18:12 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 11-28 18:18:17.448 19840 20986 I FIXTURE : 夹具 A 18:18:17 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1534
- ✅ 修复后校验通过 — 11-28 18:18:20.899 19840 20986 I FIXTURE : 夹具 A 18:18:20 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 12-07 14:33:05.615 28794 30623 I FIXTURE : 夹具 A 14:33:05 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 12-07 14:33:12.028 28794 30623 I FIXTURE : 夹具 A 14:33:12 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 12-07 14:33:18.587 28794 30623 I FIXTURE : 夹具 A 14:33:18 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1689
- ✅ 修复后校验通过 — 12-07 14:33:23.922 28794 30623 I FIXTURE : 夹具 A 14:33:23 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。

## A18 外部改写被重校验发现且无关文件不受影响 · 通过

- ✅ 先把小包准备好
- ✅ 重校验发现篡改 — 12-07 16:53:18.966 30863 32680 I FIXTURE : 夹具 A 16:53:18 verify key=smoke-tiny result=Invalid code=HASH_MISMATCH message=摘要不符：weights.bin 期望 56aa34ac5be4062199e1baf2af43591f6d40212d7e9688548474346d90bcec34 实际 e24f33453c90a9af48f114889ca957166932a68de0f2f68d11f4818f785ac14e
- ✅ 可以删除被篡改的包 — 12-07 16:53:25.552 30863 32680 I FIXTURE : 夹具 A 16:53:25 delete key=smoke-tiny result=Deleted
- ✅ 重新下载修复 — 12-07 16:53:32.004 30863 32680 I FIXTURE : 夹具 A 16:53:32 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1767
- ✅ 修复后校验通过 — 12-07 16:53:37.312 30863 32680 I FIXTURE : 夹具 A 16:53:37 verify key=smoke-tiny result=Valid bytes=66048 files=2
- ✅ 无关文件内容未被改动 — keep-me
- ✅ 无关目录仍在
- ✅ 自愈只重新下载小包本体 — 65536 字节 / 1 个请求

SDK 只触碰自己的五个根条目；篡改由逐文件摘要发现，自愈只重下该包。
