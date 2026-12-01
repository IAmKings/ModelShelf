
## A51 多库注册表切换与移除 · 未通过

- ✅ 主库可打开 — 12-01 18:06:37.311  3274  5717 I MANAGER : 18:06:37 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 第二个库根可打开 — 12-01 18:06:37.311  3274  5717 I MANAGER : 18:06:37 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ❌ 注册表已有两个库根 — --------- beginning of main
12-01 18:06:35.657  3274  3274 I MANAGER : 18:06:35 start sdk=0.1.0-beta.12 pkg=com.modelshelf.manager
12-01 18:06:35.659  3274  3274 I MANAGER : 18:06:35 theme mode=LIGHT
12-01 18:06:35.943  3274  3274 I MANAGER : 18:06:35 theme dark=false
12-01 18:06:35.975  3274  3274 I MANAGER : 18:06:35 start sdk=0.1.0-beta.12 pkg=com.modelshelf.manager
12-01 18:06:35.976  3274  3274 I MANAGER : 18:06:35 theme mode=LIGHT
12-01 18:06:36.154  3274  3274 I MANAGER : 18:06:36 theme dark=false
12-01 18:06:37.310  3274  5717 I MANAGER : 18:06:37 libraries count=1 current=84aa6d149c333945 name=ModelLibrary
12-01 18:06:37.311  3274  5717 I MANAGER : 18:06:37 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
12-01 18:06:37.728  3274  5718 I MANAGER : 18:06:37 libraries count=1 current=84aa6d149c333945 name=ModelLibrary
12-01 18:06:37.729  3274  5718 I MANAGER : 18:06:37 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
12-01 18:06:37.881  3274  5712 I MANAGER : 18:06:37 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB | sensevoice-int8@1#414332c02decae90da032dbc5fcbfcb4c81a9ba7eab61c9a6ba55938bbd55723 ↓ 部分 227.0 MiB / 228.5 MiB
12-01 18:06:38.318  3274  5718 I MANAGER : 18:06:38 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB | sensevoice-int8@1#414332c02decae90da032dbc5fcbfcb4c81a9ba7eab61c9a6ba55938bbd55723 ↓ 部分 227.0 MiB / 228.5 MiB
12-01 18:07:05.171  3274  3274 I MANAGER : 18:07:05 已绑定共享目录（原始 URI 不落日志）
- ❌ Alt 库不显示主库模型 — 超时
- ✅ 切回主库 — 12-01 18:06:37.311  3274  5717 I MANAGER : 18:06:37 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 主库列表恢复 — 12-01 18:06:37.881  3274  5712 I MANAGER : 18:06:37 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB | sensevoice-int8@1#414332c02decae90da032dbc5fcbfcb4c81a9ba7eab61c9a6ba55938bbd55723 ↓ 部分 227.0 MiB / 228.5 MiB
- ❌ 移除库根只删条目 — 12-01 18:08:17.223  3274  3274 I MANAGER : 18:08:17 移除库根 opaque=84aa6d149c333945 remaining=0（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。

## A51 多库注册表切换与移除 · 通过

- ✅ 主库可打开 — 12-01 18:09:17.989  4397  7213 I MANAGER : 18:09:17 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 第二个库根可打开 — 12-01 18:09:36.936  4397  7209 I MANAGER : 18:09:36 open status=AVAILABLE kind=SHARED_TREE opaque=0a9641787351db84
- ✅ 注册表已有两个库根 — --------- beginning of main
12-01 18:09:16.244  4397  4397 I MANAGER : 18:09:16 start sdk=0.1.0-beta.12 pkg=com.modelshelf.manager
12-01 18:09:16.245  4397  4397 I MANAGER : 18:09:16 theme mode=LIGHT
12-01 18:09:16.481  4397  4397 I MANAGER : 18:09:16 theme dark=false
12-01 18:09:17.988  4397  7213 I MANAGER : 18:09:17 libraries count=1 current=84aa6d149c333945 name=ModelLibrary
12-01 18:09:17.989  4397  7213 I MANAGER : 18:09:17 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
12-01 18:09:18.679  4397  7209 I MANAGER : 18:09:18 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB | sensevoice-int8@1#414332c02decae90da032dbc5fcbfcb4c81a9ba7eab61c9a6ba55938bbd55723 ↓ 部分 227.0 MiB / 228.5 MiB
12-01 18:09:35.928  4397  4397 I MANAGER : 18:09:35 已绑定共享目录（原始 URI 不落日志）
12-01 18:09:36.935  4397  7209 I MANAGER : 18:09:36 libraries count=2 current=0a9641787351db84 name=ModelLibraryAlt
12-01 18:09:36.936  4397  7209 I MANAGER : 18:09:36 open status=AVAILABLE kind=SHARED_TREE opaque=0a9641787351db84
12-01 18:09:36.974  4397  7207 I MANAGER : 18:09:36 列表 0 项：
- ✅ Alt 库不显示主库模型 — 12-01 18:09:36.974  4397  7207 I MANAGER : 18:09:36 列表 0 项：
- ✅ 切回主库 — 12-01 18:09:17.989  4397  7213 I MANAGER : 18:09:17 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 主库列表恢复 — 12-01 18:09:18.679  4397  7209 I MANAGER : 18:09:18 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB | sensevoice-int8@1#414332c02decae90da032dbc5fcbfcb4c81a9ba7eab61c9a6ba55938bbd55723 ↓ 部分 227.0 MiB / 228.5 MiB
- ✅ 移除的是 Alt 条目 — 12-01 18:10:16.734  4397  4397 I MANAGER : 18:10:16 移除库根 opaque=0a9641787351db84 remaining=1（未撤销授权、未删除文件）
- ✅ 移除后还剩主库 — 12-01 18:10:16.734  4397  4397 I MANAGER : 18:10:16 移除库根 opaque=0a9641787351db84 remaining=1（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。
