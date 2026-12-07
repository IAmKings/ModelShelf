
## A64 私有库一键迁移 · 未通过

- ❌ 切到私有目录 — 超时
- ✅ 私有库已就绪 — 12-07 22:55:05.549 28982 29130 I FIXTURE : 夹具 A 22:55:05 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=191
- ✅ 重新打开共享库 — 12-07 22:55:19.777 28982 29130 I FIXTURE : 夹具 A 22:55:19 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 迁移成功 — 超时
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ❌ 管理端看到迁移记录 — 超时

迁移只能由持有私有库的 App 发起；SDK 代劳，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 未通过

- ❌ 切到私有目录 — 超时
- ✅ 私有库已就绪 — 12-07 23:01:35.149 32048 32199 I FIXTURE : 夹具 A 23:01:35 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=8
- ✅ 重新打开共享库 — 12-07 23:01:49.409 32048 32199 I FIXTURE : 夹具 A 23:01:49 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 迁移调用成功 — 超时
- ❌ 夹具能看到迁移记录 — 超时
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ❌ 管理端看到迁移记录 — 传输 | 共享模型库 · AVAILABLE | 服务端与目标 | embedding-large | 服务端地址 | http://127.0.0.1:8080 | 下载目标 | embedding-large | 当前 | asr-streaming | smoke-tiny | embedding-large-v2 | 仅 Wi-Fi 下载 | 移动网络下不发请求 | 开 | 开始下载 | 暂停 | 继续 | 取消下载 | 进度 | — | — | 存储位置 | 模型列表 | 传输 | 导入 | 诊断 | 关于

迁移只能由持有私有库的 App 发起；SDK 代劳，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 未通过

- ❌ 切到私有目录 — 超时
- ✅ 私有库已就绪 — 12-07 23:22:24.818  6873  7008 I FIXTURE : 夹具 A 23:22:24 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=9
- ✅ 重新打开共享库 — 12-07 23:22:38.451  6873  7008 I FIXTURE : 夹具 A 23:22:38 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 共享库写下迁移记录 — 无
- ❌ 记录含来源包名
- ❌ 记录状态为 completed
- ❌ 管理端读到迁移记录 — 12-07 23:22:49.216  6974  7978 I MANAGER : 23:22:49 migrations count=0

迁移只能由持有私有库的 App 发起；SDK 代劳，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 未通过

- ✅ 私有库里有一份实体 — copied
- ✅ 拿到共享授权 — 12-07 23:24:39.060  8863  9107 I FIXTURE : 夹具 C 23:24:39 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 共享库写下迁移记录 — 40s 内没有记录
- ❌ 记录含来源包名
- ❌ 记录状态为 completed
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ❌ 管理端读到迁移记录 — 12-07 23:26:10.144  9204 10253 I MANAGER : 23:26:10 migrations count=0

私有库只有持有者能读；拿到共享授权后由 SDK 代劳迁移，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 未通过

- ✅ 私有库里有一份实体 — manifest.json
payload
ready.json
- ✅ 拿到共享授权 — 12-07 23:27:23.506 10907 11162 I FIXTURE : 夹具 C 23:27:23 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 共享库写下迁移记录 — 40s 内没有记录
- ❌ 记录含来源包名
- ❌ 记录状态为 completed
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ❌ 管理端读到迁移记录 — 12-07 23:28:54.436 11292 12516 I MANAGER : 23:28:54 migrations count=0

私有库只有持有者能读；拿到共享授权后由 SDK 代劳迁移，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 未通过

- ✅ 私有库里有一份实体 — manifest.json
payload
ready.json
- ✅ 拿到共享授权 — 12-07 23:30:20.234 14072 14427 I FIXTURE : 夹具 C 23:30:20 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 共享库写下迁移记录 — 40s 内没有记录
- ❌ 记录含来源包名
- ❌ 记录状态为 completed
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ❌ 管理端读到迁移记录 — 12-07 23:31:51.055 14548 15864 I MANAGER : 23:31:51 migrations count=0

私有库只有持有者能读；拿到共享授权后由 SDK 代劳迁移，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 未通过

- ✅ 私有库里有一份实体 — manifest.json
payload
ready.json
- ✅ 拿到共享授权 — 12-07 23:32:56.513 16820 17094 I FIXTURE : 夹具 A 23:32:56 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 共享库写下迁移记录 — 40s 内没有记录
- ❌ 记录含来源包名
- ❌ 记录状态为 completed
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ❌ 管理端读到迁移记录 — 12-07 23:34:27.490 17170 17950 I MANAGER : 23:34:27 migrations count=0

私有库只有持有者能读；拿到共享授权后由 SDK 代劳迁移，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 未通过

- ✅ 私有库里有一份实体 — manifest.json
payload
ready.json
- ✅ 拿到共享授权 — 12-07 23:36:28.164 18773 18950 I FIXTURE : 夹具 A 23:36:28 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ 共享库写下迁移记录 — 40s 内没有记录
- ❌ 记录含来源包名
- ❌ 记录状态为 completed
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ❌ 管理端读到迁移记录 — 12-07 23:37:58.538 19003 19649 I MANAGER : 23:37:58 migrations count=0

私有库只有持有者能读；拿到共享授权后由 SDK 代劳迁移，中心 App 只读共享库里的记录。

## A64 私有库一键迁移 · 通过

- ✅ 私有库里有一份实体 — manifest.json
payload
ready.json
- ✅ 拿到共享授权 — 12-07 23:46:37.404 21169 21326 I FIXTURE : 夹具 A 23:46:37 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 共享库写下迁移记录 — com.modelshelf.fixture.alpha-21fcd133.json
- ✅ 记录含来源包名 — {"packageName":"com.modelshelf.fixture.alpha","modelId":"smoke-tiny","compatVersion":1,"digest":"21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c","state":"completed","bytes":66048,"to
- ✅ 记录状态为 completed — {"packageName":"com.modelshelf.fixture.alpha","modelId":"smoke-tiny","compatVersion":1,"digest":"21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c","state":"completed","bytes":66048,"to
- ✅ 共享库里有实体 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/ready.json
- ✅ 管理端读到迁移记录 — 12-07 23:46:47.956 21379 21747 I MANAGER : 23:46:47 migrations count=1 com.modelshelf.fixture.alpha:smoke-tiny:completed

私有库只有持有者能读；拿到共享授权后由 SDK 代劳迁移，中心 App 只读共享库里的记录。
