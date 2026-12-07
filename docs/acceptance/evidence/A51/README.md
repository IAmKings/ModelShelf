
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

## A51 多库注册表切换与移除 · 未通过

- ✅ 主库可打开 — 12-07 03:38:07.916 15301 15627 I MANAGER : 03:38:07 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 第二个库根可打开 — 12-07 03:38:30.209 15301 15637 I MANAGER : 03:38:30 open status=AVAILABLE kind=SHARED_TREE opaque=c789f602dce8ae4a
- ❌ 注册表已有两个库根 — --------- beginning of main
12-07 03:38:05.944 15301 15301 I MANAGER : 03:38:05 start sdk=0.1.0-beta.20 pkg=com.modelshelf.manager
12-07 03:38:05.946 15301 15301 I MANAGER : 03:38:05 theme mode=SYSTEM
12-07 03:38:06.247 15301 15301 I MANAGER : 03:38:06 theme dark=false
12-07 03:38:07.916 15301 15627 I MANAGER : 03:38:07 libraries count=3 current=84aa6d149c333945 name=ModelLibrary
12-07 03:38:07.916 15301 15627 I MANAGER : 03:38:07 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
12-07 03:38:08.720 15301 15637 I MANAGER : 03:38:08 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
12-07 03:38:29.126 15301 15301 I MANAGER : 03:38:29 已绑定共享目录（原始 URI 不落日志）
12-07 03:38:30.209 15301 15637 I MANAGER : 03:38:30 libraries count=4 current=c789f602dce8ae4a name=RegistryAlt
12-07 03:38:30.209 15301 15637 I MANAGER : 03:38:30 open status=AVAILABLE kind=SHARED_TREE opaque=c789f602dce8ae4a
12-07 03:38:30.233 15301 15627 I MANAGER : 03:38:30 列表 0 项：
- ✅ Alt 库不显示主库模型 — 12-07 03:38:30.233 15301 15627 I MANAGER : 03:38:30 列表 0 项：
- ✅ 切回主库 — 12-07 03:38:49.385 15301 15301 I MANAGER : 03:38:49 切换库根 opaque=84aa6d149c333945 name=ModelLibrary
- ✅ 主库列表恢复 — 12-07 03:38:08.720 15301 15637 I MANAGER : 03:38:08 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
- ❌ 移除的是 Alt 条目 — 12-07 03:39:18.964 15301 15301 I MANAGER : 03:39:18 移除库根 opaque=c789f602dce8ae4a remaining=3（未撤销授权、未删除文件）
- ❌ 移除后还剩主库 — 12-07 03:39:18.964 15301 15301 I MANAGER : 03:39:18 移除库根 opaque=c789f602dce8ae4a remaining=3（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。

## A51 多库注册表切换与移除 · 未通过

- ✅ 主库可打开 — 12-07 03:40:37.448 18865 19060 I MANAGER : 03:40:37 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ❌ 第二个库根可打开 — 超时
- ❌ 注册表已有两个库根 — --------- beginning of main
12-07 03:40:34.841 18865 18865 I MANAGER : 03:40:34 start sdk=0.1.0-beta.20 pkg=com.modelshelf.manager
12-07 03:40:34.842 18865 18865 I MANAGER : 03:40:34 theme mode=SYSTEM
12-07 03:40:35.104 18865 18865 I MANAGER : 03:40:35 theme dark=false
12-07 03:40:37.447 18865 19060 I MANAGER : 03:40:37 libraries count=3 current=84aa6d149c333945 name=ModelLibrary
12-07 03:40:37.448 18865 19060 I MANAGER : 03:40:37 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
12-07 03:40:38.422 18865 19091 I MANAGER : 03:40:38 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
12-07 03:40:57.939 18865 18865 I MANAGER : 03:40:57 已绑定共享目录（原始 URI 不落日志）
12-07 03:40:58.229 18865 19091 I MANAGER : 03:40:58 open result=RequiresIdentityConfirmation stored=270f3a47
- ❌ Alt 库不显示主库模型 — 超时
- ✅ 切回主库 — 12-07 03:42:49.604 18865 18865 I MANAGER : 03:42:49 切换库根 opaque=84aa6d149c333945 name=ModelLibrary
- ✅ 主库列表恢复 — 12-07 03:40:38.422 18865 19091 I MANAGER : 03:40:38 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
- ✅ 移除的是 Alt 条目 — 12-07 03:44:27.363 18865 18865 I MANAGER : 03:44:27 移除库根 opaque=84aa6d149c333945 remaining=2（未撤销授权、未删除文件）
- ✅ 移除后还剩主库 — 12-07 03:44:27.363 18865 18865 I MANAGER : 03:44:27 移除库根 opaque=84aa6d149c333945 remaining=2（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。

## A51 多库注册表切换与移除 · 未通过

- ✅ 主库可打开 — 12-07 03:45:19.330 21547 21717 I MANAGER : 03:45:19 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 第二个库根可打开 — 12-07 03:45:41.523 21547 21718 I MANAGER : 03:45:41 open status=AVAILABLE kind=SHARED_TREE opaque=3d512020caa7d8d7
- ❌ 注册表已有两个库根 — --------- beginning of main
12-07 03:45:16.797 21547 21547 I MANAGER : 03:45:16 start sdk=0.1.0-beta.20 pkg=com.modelshelf.manager
12-07 03:45:16.801 21547 21547 I MANAGER : 03:45:16 theme mode=SYSTEM
12-07 03:45:17.169 21547 21547 I MANAGER : 03:45:17 theme dark=false
12-07 03:45:19.329 21547 21717 I MANAGER : 03:45:19 libraries count=3 current=84aa6d149c333945 name=ModelLibrary
12-07 03:45:19.330 21547 21717 I MANAGER : 03:45:19 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
12-07 03:45:20.196 21547 21718 I MANAGER : 03:45:20 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
12-07 03:45:40.514 21547 21547 I MANAGER : 03:45:40 已绑定共享目录（原始 URI 不落日志）
12-07 03:45:41.522 21547 21718 I MANAGER : 03:45:41 libraries count=4 current=3d512020caa7d8d7 name=RegistryAlt86316
12-07 03:45:41.523 21547 21718 I MANAGER : 03:45:41 open status=AVAILABLE kind=SHARED_TREE opaque=3d512020caa7d8d7
12-07 03:45:41.538 21547 21718 I MANAGER : 03:45:41 列表 0 项：
- ✅ Alt 库不显示主库模型 — 12-07 03:45:41.538 21547 21718 I MANAGER : 03:45:41 列表 0 项：
- ✅ 切回主库 — 12-07 03:46:00.704 21547 21547 I MANAGER : 03:46:00 切换库根 opaque=84aa6d149c333945 name=ModelLibrary
- ✅ 主库列表恢复 — 12-07 03:45:20.196 21547 21718 I MANAGER : 03:45:20 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
- ✅ 移除的是 Alt 条目 — 12-07 03:46:30.377 21547 21547 I MANAGER : 03:46:30 移除库根 opaque=3d512020caa7d8d7 remaining=3（未撤销授权、未删除文件）
- ✅ 移除后还剩主库 — 12-07 03:46:30.377 21547 21547 I MANAGER : 03:46:30 移除库根 opaque=3d512020caa7d8d7 remaining=3（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。

## A51 多库注册表切换与移除 · 未通过

- ✅ 主库可打开 — 12-07 03:48:20.998 23242 23417 I MANAGER : 03:48:20 open status=AVAILABLE kind=SHARED_TREE opaque=3d512020caa7d8d7
- ✅ 第二个库根可打开 — 12-07 03:48:42.319 23242 23404 I MANAGER : 03:48:42 open status=AVAILABLE kind=SHARED_TREE opaque=2025e2c22833b161
- ✅ 注册表已有两个库根 — --------- beginning of main
12-07 03:48:20.248 23242 23242 I MANAGER : 03:48:20 start sdk=0.1.0-beta.20 pkg=com.modelshelf.manager
12-07 03:48:20.249 23242 23242 I MANAGER : 03:48:20 theme mode=SYSTEM
12-07 03:48:20.519 23242 23242 I MANAGER : 03:48:20 theme dark=false
12-07 03:48:20.998 23242 23417 I MANAGER : 03:48:20 libraries count=1 current=3d512020caa7d8d7 name=RegistryAlt86316
12-07 03:48:20.998 23242 23417 I MANAGER : 03:48:20 open status=AVAILABLE kind=SHARED_TREE opaque=3d512020caa7d8d7
12-07 03:48:21.015 23242 23404 I MANAGER : 03:48:21 列表 0 项：
12-07 03:48:41.357 23242 23242 I MANAGER : 03:48:41 已绑定共享目录（原始 URI 不落日志）
12-07 03:48:42.319 23242 23404 I MANAGER : 03:48:42 libraries count=2 current=2025e2c22833b161 name=RegistryAlt86499
12-07 03:48:42.319 23242 23404 I MANAGER : 03:48:42 open status=AVAILABLE kind=SHARED_TREE opaque=2025e2c22833b161
12-07 03:48:42.338 23242 23417 I MANAGER : 03:48:42 列表 0 项：
- ✅ Alt 库不显示主库模型 — 12-07 03:48:21.015 23242 23404 I MANAGER : 03:48:21 列表 0 项：
- ❌ 切回主库 — 超时
- ❌ 主库列表恢复 — 超时
- ✅ 移除的是 Alt 条目 — 12-07 03:51:25.405 23242 23242 I MANAGER : 03:51:25 移除库根 opaque=2025e2c22833b161 remaining=1（未撤销授权、未删除文件）
- ✅ 移除后还剩主库 — 12-07 03:51:25.405 23242 23242 I MANAGER : 03:51:25 移除库根 opaque=2025e2c22833b161 remaining=1（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。

## A51 多库注册表切换与移除 · 通过

- ✅ 主库可打开 — 12-07 03:52:09.089 25334 25484 I MANAGER : 03:52:09 open status=AVAILABLE kind=SHARED_TREE opaque=2025e2c22833b161
- ✅ 第二个库根可打开 — 12-07 03:52:30.173 25334 25490 I MANAGER : 03:52:30 open status=AVAILABLE kind=SHARED_TREE opaque=9ef3dbfb4e457299
- ✅ 注册表已有两个库根 — --------- beginning of main
12-07 03:52:08.336 25334 25334 I MANAGER : 03:52:08 start sdk=0.1.0-beta.20 pkg=com.modelshelf.manager
12-07 03:52:08.337 25334 25334 I MANAGER : 03:52:08 theme mode=SYSTEM
12-07 03:52:08.627 25334 25334 I MANAGER : 03:52:08 theme dark=false
12-07 03:52:09.088 25334 25484 I MANAGER : 03:52:09 libraries count=1 current=2025e2c22833b161 name=RegistryAlt86499
12-07 03:52:09.089 25334 25484 I MANAGER : 03:52:09 open status=AVAILABLE kind=SHARED_TREE opaque=2025e2c22833b161
12-07 03:52:09.107 25334 25490 I MANAGER : 03:52:09 列表 0 项：
12-07 03:52:29.118 25334 25334 I MANAGER : 03:52:29 已绑定共享目录（原始 URI 不落日志）
12-07 03:52:30.172 25334 25490 I MANAGER : 03:52:30 libraries count=2 current=9ef3dbfb4e457299 name=RegistryAlt86728
12-07 03:52:30.173 25334 25490 I MANAGER : 03:52:30 open status=AVAILABLE kind=SHARED_TREE opaque=9ef3dbfb4e457299
12-07 03:52:30.202 25334 25490 I MANAGER : 03:52:30 列表 0 项：
- ✅ Alt 库不显示主库模型 — 12-07 03:52:09.107 25334 25490 I MANAGER : 03:52:09 列表 0 项：
- ✅ 切回主库 — 12-07 03:52:57.297 25334 25490 I MANAGER : 03:52:57 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 主库列表恢复 — 12-07 03:52:58.221 25334 25490 I MANAGER : 03:52:58 列表 5 项：smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
- ✅ 移除的是 Alt 条目 — 12-07 03:53:28.273 25334 25334 I MANAGER : 03:53:28 移除库根 opaque=9ef3dbfb4e457299 remaining=2（未撤销授权、未删除文件）
- ✅ 移除后还剩主库 — 12-07 03:53:28.273 25334 25334 I MANAGER : 03:53:28 移除库根 opaque=9ef3dbfb4e457299 remaining=2（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。

## A51 多库注册表切换与移除 · 通过

- ✅ 主库可打开 — 12-07 14:58:36.491 21935 23949 I MANAGER : 14:58:36 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 第二个库根可打开 — 12-07 14:58:58.259 21935 23949 I MANAGER : 14:58:58 open status=AVAILABLE kind=SHARED_TREE opaque=106aef21ac95979c
- ✅ 注册表已有两个库根 — --------- beginning of main
12-07 14:58:57.301 21935 21935 I MANAGER : 14:58:57 已绑定共享目录（原始 URI 不落日志）
12-07 14:58:58.259 21935 23949 I MANAGER : 14:58:58 libraries count=2 current=106aef21ac95979c name=RegistryAlt26714
12-07 14:58:58.259 21935 23949 I MANAGER : 14:58:58 open status=AVAILABLE kind=SHARED_TREE opaque=106aef21ac95979c
12-07 14:58:58.281 21935 23949 I MANAGER : 14:58:58 列表 0 项：
- ✅ Alt 库不显示主库模型 — 12-07 14:58:58.281 21935 23949 I MANAGER : 14:58:58 列表 0 项：
- ✅ 切回主库 — 12-07 14:59:27.439 21935 23949 I MANAGER : 14:59:27 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 主库列表恢复 — 12-07 14:59:28.450 21935 23965 I MANAGER : 14:59:28 列表 5 项：asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
- ✅ 移除的是 Alt 条目 — 12-07 14:59:57.187 21935 21935 I MANAGER : 14:59:57 移除库根 opaque=106aef21ac95979c remaining=1（未撤销授权、未删除文件）
- ✅ 移除后还剩主库 — 12-07 14:59:57.187 21935 21935 I MANAGER : 14:59:57 移除库根 opaque=106aef21ac95979c remaining=1（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。

## A51 多库注册表切换与移除 · 通过

- ✅ 主库可打开 — 12-07 17:16:18.611 22946 24729 I MANAGER : 17:16:18 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 第二个库根可打开 — 12-07 17:16:39.823 22946 24729 I MANAGER : 17:16:39 open status=AVAILABLE kind=SHARED_TREE opaque=a5cab6a6392bc1bd
- ✅ 注册表已有两个库根 — --------- beginning of main
12-07 17:16:38.880 22946 22946 I MANAGER : 17:16:38 已绑定共享目录（原始 URI 不落日志）
12-07 17:16:39.821 22946 24729 I MANAGER : 17:16:39 libraries count=2 current=a5cab6a6392bc1bd name=RegistryAlt34976
12-07 17:16:39.823 22946 24729 I MANAGER : 17:16:39 open status=AVAILABLE kind=SHARED_TREE opaque=a5cab6a6392bc1bd
12-07 17:16:39.865 22946 24729 I MANAGER : 17:16:39 列表 0 项：
- ✅ Alt 库不显示主库模型 — 12-07 17:16:39.865 22946 24729 I MANAGER : 17:16:39 列表 0 项：
- ✅ 切回主库 — 12-07 17:17:07.327 22946 24729 I MANAGER : 17:17:07 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 主库列表恢复 — 12-07 17:17:08.198 22946 24729 I MANAGER : 17:17:08 列表 5 项：asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ✓ 就绪 150.0 MiB | smoke-tiny@1#21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c ✓ 就绪 64.5 KiB | embedding-large@1#ff5db9280bd6422e0f30b30094936e2933df983337c63962126da6b17014ed3c ✓ 就绪 440.0 MiB | vad-silero@1#2f03666f77c8db3124393218de5572773361cd001fa6c3f302613021ce4c6767 ✓ 就绪 1.7 MiB | sensevoice@1#319459fde368a541df07db10069707408cd38fa1680a43c534835f8224f2f955 ✓ 就绪 228.2 MiB
- ✅ 移除的是 Alt 条目 — 12-07 17:17:38.375 22946 22946 I MANAGER : 17:17:38 移除库根 opaque=a5cab6a6392bc1bd remaining=1（未撤销授权、未删除文件）
- ✅ 移除后还剩主库 — 12-07 17:17:38.375 22946 22946 I MANAGER : 17:17:38 移除库根 opaque=a5cab6a6392bc1bd remaining=1（未撤销授权、未删除文件）
- ✅ 移除不删目录 — yes

两个库根各自独立；移除条目不影响目录与授权。
