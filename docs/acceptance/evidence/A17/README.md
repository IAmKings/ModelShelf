
## A17 旧目录导入三态 · 未通过

- ✅ 先清掉目标
- ❌ 旧目录已选为导入来源
- ❌ 首次导入成功（新增） — 超时
- ❌ 再次导入返回已最新 — 超时
- ❌ 内容不符时整包拒绝 — 超时
- ❌ 源目录没有被写入 — config.json,locks,manifest.json,packages,sdk-library.json,sdk-library.lock,staging,weights.bin
- ❌ 恢复来源后导入成功 — 超时
- ❌ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 未通过

- ✅ 先清掉目标
- ❌ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-26 00:56:47.372 32430  5443 I MANAGER : 00:56:47 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节
- ✅ 再次导入返回已最新 — 11-26 00:56:50.679 32430  5443 I MANAGER : 00:56:50 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ❌ 内容不符时整包拒绝 — 超时
- ❌ 源目录没有被写入 — config.json,locks,manifest.json,packages,sdk-library.json,sdk-library.lock,staging,weights.bin
- ❌ 恢复来源后导入成功 — 超时
- ❌ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 未通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-26 01:00:28.812  7502  9240 I MANAGER : 01:00:28 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节
- ✅ 再次导入返回已最新 — 11-26 01:00:32.218  7502  9238 I MANAGER : 01:00:32 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ❌ 内容不符时整包拒绝 — 超时
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ❌ 恢复来源后导入成功 — 超时
- ❌ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 未通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-26 01:04:33.140  9965 11412 I MANAGER : 01:04:33 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节
- ✅ 再次导入返回已最新 — 11-26 01:04:36.614  9965 11411 I MANAGER : 01:04:36 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ❌ 内容不符时整包拒绝 — 超时
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-26 01:05:44.078  9965 11411 I MANAGER : 01:05:44 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-26 01:07:30.554 11310 12899 I MANAGER : 01:07:30 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节
- ✅ 再次导入返回已最新 — 11-26 01:07:34.071 11310 12897 I MANAGER : 01:07:34 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-26 01:07:37.747 11310 12899 I MANAGER : 01:07:37 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-26 01:07:41.621 11310 12899 I MANAGER : 01:07:41 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-26 02:28:11.225   568  3969 I MANAGER : 02:28:11 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节
- ✅ 再次导入返回已最新 — 11-26 02:28:14.622   568  3969 I MANAGER : 02:28:14 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-26 02:28:18.408   568  3969 I MANAGER : 02:28:18 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-26 02:28:21.443   568  3969 I MANAGER : 02:28:21 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-26 19:53:03.687 21114  9068 I MANAGER : 19:53:03 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-26 19:53:07.069 21114  9069 I MANAGER : 19:53:07 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-26 19:53:10.918 21114  9068 I MANAGER : 19:53:10 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-26 19:53:14.761 21114  9068 I MANAGER : 19:53:14 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-27 00:48:24.050 19216 19952 I MANAGER : 00:48:24 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-27 00:48:27.135 19216 19923 I MANAGER : 00:48:27 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-27 00:48:30.892 19216 19952 I MANAGER : 00:48:30 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-27 00:48:34.754 19216 19952 I MANAGER : 00:48:34 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-27 01:28:03.541 17095 17820 I MANAGER : 01:28:03 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-27 01:28:06.940 17095 17796 I MANAGER : 01:28:06 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-27 01:28:10.575 17095 17796 I MANAGER : 01:28:10 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-27 01:28:14.544 17095 17796 I MANAGER : 01:28:14 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-27 15:50:46.660 17021 17702 I MANAGER : 15:50:46 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-27 15:50:49.975 17021 17702 I MANAGER : 15:50:49 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-27 15:50:53.949 17021 17731 I MANAGER : 15:50:53 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-27 15:50:57.967 17021 17702 I MANAGER : 15:50:57 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-28 16:55:32.017 26943 28105 I MANAGER : 16:55:32 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-28 16:55:35.188 26943 28105 I MANAGER : 16:55:35 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-28 16:55:39.153 26943 28105 I MANAGER : 16:55:39 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-28 16:55:43.305 26943 28177 I MANAGER : 16:55:43 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-28 17:37:48.827 22016 23457 I MANAGER : 17:37:48 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-28 17:37:52.406 22016 23457 I MANAGER : 17:37:52 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-28 17:37:56.239 22016 23457 I MANAGER : 17:37:56 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-28 17:38:00.228 22016 23457 I MANAGER : 17:38:00 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-28 18:17:47.888 19507 20258 I MANAGER : 18:17:47 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-28 18:17:51.087 19507 20223 I MANAGER : 18:17:51 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-28 18:17:55.010 19507 20223 I MANAGER : 18:17:55 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-28 18:17:59.022 19507 20223 I MANAGER : 18:17:59 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 未通过

- ❌ 先清掉目标
- ❌ 管理 App 已绑定共享库根
- ❌ 旧目录已选为导入来源
- ❌ 首次导入成功（新增） — 超时
- ❌ 再次导入返回已最新 — 超时
- ❌ 内容不符时整包拒绝 — 超时
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ❌ 恢复来源后不再被拒 — 超时
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 11-29 03:13:00.508 12811 14411 I MANAGER : 03:13:00 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 11-29 03:13:04.042 12811 14411 I MANAGER : 03:13:04 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 11-29 03:13:07.979 12811 14410 I MANAGER : 03:13:07 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 11-29 03:13:12.069 12811 14410 I MANAGER : 03:13:12 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 12-07 14:32:29.213 28397 29570 I MANAGER : 14:32:29 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 12-07 14:32:37.106 28397 29577 I MANAGER : 14:32:37 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 12-07 14:32:44.991 28397 29570 I MANAGER : 14:32:44 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 12-07 14:32:53.080 28397 29570 I MANAGER : 14:32:53 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。

## A17 旧目录导入三态 · 通过

- ✅ 先清掉目标
- ✅ 管理 App 已绑定共享库根
- ✅ 旧目录已选为导入来源
- ✅ 首次导入成功（新增） — 12-07 16:52:42.940 30448 31621 I MANAGER : 16:52:42 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：新增 66048 字节 source=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FLegacySmoke) sourceDeleted=false
- ✅ 再次导入返回已最新 — 12-07 16:52:50.547 30448 31623 I MANAGER : 16:52:50 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 内容不符时整包拒绝 — 12-07 16:52:58.489 30448 31623 I MANAGER : 16:52:58 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c 被拒绝：HASH_MISMATCH 来源文件摘要不符：weights.bin
- ✅ 拒绝时库内包仍完整
- ✅ 源目录没有被写入 — config.json,manifest.json,weights.bin
- ✅ 恢复来源后不再被拒 — 12-07 16:53:06.613 30448 31621 I MANAGER : 16:53:06 导入 smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c：已是最新
- ✅ 导入后包已发布

导入只读来源；三态用日志区分，拒绝路径不改共享库也不改来源。
