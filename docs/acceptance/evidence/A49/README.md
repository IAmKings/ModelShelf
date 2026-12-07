
## A49 共享实体与各 App 复制互不影响 · 未通过

- ✅ 夹具 A 绑定共享目录 — 12-01 17:48:48.687 27676 28103 I FIXTURE : 夹具 A 17:48:48 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 共享实体就绪 — 12-01 17:48:52.604 27676 28103 I FIXTURE : 夹具 A 17:48:52 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=112
- ❌ 按路径复制到沙箱 — 超时
- ✅ 沙箱里确实多了一份 — cacheKb=87
- ✅ 共享实体未被二次复制 — before=703246336 after=703246336
- ✅ 卸载 App 后共享实体仍在 — yes
- ❌ 重装后可重新绑定 — 12-01 17:51:02.588 27677 29305 I FIXTURE : 夹具 A 17:51:02 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ❌ 重装后零网络命中 — 超时
- ❌ 重装后重新复制（不再下载） — 超时

共享实体只存一份；需要路径的 App 各复制一份；卸载只删自己那份。

## A49 共享实体与各 App 复制互不影响 · 未通过

- ❌ 夹具 A 绑定共享目录 — 12-01 17:55:27.697 27834 31011 I FIXTURE : 夹具 A 17:55:27 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ❌ 共享实体就绪 — 超时
- ❌ 按路径复制到沙箱 — 超时
- ❌ 沙箱里确实多了一份 — cacheKb=
- ✅ 共享实体未被二次复制 — before=703246336 after=703246336
- ✅ 卸载 App 后共享实体仍在 — yes
- ✅ 重装后可重新绑定 — 12-01 17:59:21.475 28157 32635 I FIXTURE : 夹具 A 17:59:21 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 重装后零网络命中 — 12-01 17:59:25.498 28157 32635 I FIXTURE : 夹具 A 17:59:25 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=126
- ✅ 重装后重新复制（不再下载） — 12-01 17:59:29.648 28157 32635 I FIXTURE : 夹具 A 17:59:29 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c

共享实体只存一份；需要路径的 App 各复制一份；卸载只删自己那份。

## A49 共享实体与各 App 复制互不影响 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-01 18:00:01.216 29363  1188 I FIXTURE : 夹具 A 18:00:01 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 共享实体就绪 — 12-01 18:00:05.266 29363  1188 I FIXTURE : 夹具 A 18:00:05 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=122
- ✅ 按路径复制到沙箱 — 12-01 18:00:09.252 29363  1188 I FIXTURE : 夹具 A 18:00:09 cache enabled result=Ready bytes=66048 reused=true path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c
- ✅ 沙箱里确实多了一份 — cacheKb=87
- ✅ 共享实体未被二次复制 — before=703246336 after=703246336
- ✅ 卸载 App 后共享实体仍在 — yes
- ✅ 重装后可重新绑定 — 12-01 18:00:25.779 31065  2053 I FIXTURE : 夹具 A 18:00:25 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 重装后零网络命中 — 12-01 18:00:29.637 31065  2053 I FIXTURE : 夹具 A 18:00:29 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=120
- ✅ 重装后重新复制（不再下载） — 12-01 18:00:33.670 31065  2053 I FIXTURE : 夹具 A 18:00:33 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c

共享实体只存一份；需要路径的 App 各复制一份；卸载只删自己那份。

## A49 共享实体与各 App 复制互不影响 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-07 14:56:03.391 21075 21885 I FIXTURE : 夹具 A 14:56:03 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 共享实体就绪 — 12-07 14:56:10.206 21075 21885 I FIXTURE : 夹具 A 14:56:10 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1603
- ✅ 按路径复制到沙箱 — 12-07 14:56:20.286 21075 21885 I FIXTURE : 夹具 A 14:56:20 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c
- ✅ 沙箱里确实多了一份 — cacheKb=87
- ✅ 共享实体未被二次复制 — before=860711936 after=860711936
- ✅ 卸载 App 后共享实体仍在 — yes
- ✅ 重装后可重新绑定 — 12-07 14:56:40.240 21276 22291 I FIXTURE : 夹具 A 14:56:40 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 重装后零网络命中 — 12-07 14:56:48.888 21276 22291 I FIXTURE : 夹具 A 14:56:48 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=146
- ✅ 重装后重新复制（不再下载） — 12-07 14:56:57.902 21276 22291 I FIXTURE : 夹具 A 14:56:57 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c

共享实体只存一份；需要路径的 App 各复制一份；卸载只删自己那份。

## A49 共享实体与各 App 复制互不影响 · 通过

- ✅ 夹具 A 绑定共享目录 — 12-07 17:13:52.671 22030 22872 I FIXTURE : 夹具 A 17:13:52 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 共享实体就绪 — 12-07 17:13:59.444 22030 22872 I FIXTURE : 夹具 A 17:13:59 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=1625
- ✅ 按路径复制到沙箱 — 12-07 17:14:08.384 22030 22872 I FIXTURE : 夹具 A 17:14:08 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c
- ✅ 沙箱里确实多了一份 — cacheKb=87
- ✅ 共享实体未被二次复制 — before=860711936 after=860711936
- ✅ 卸载 App 后共享实体仍在 — yes
- ✅ 重装后可重新绑定 — 12-07 17:14:28.169 22228 23373 I FIXTURE : 夹具 A 17:14:28 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 重装后零网络命中 — 12-07 17:14:36.333 22228 23373 I FIXTURE : 夹具 A 17:14:36 ensure key=smoke-tiny result=Ready bytes=66048 network=0 resumedFrom=0 elapsedMs=119
- ✅ 重装后重新复制（不再下载） — 12-07 17:14:46.190 22228 23373 I FIXTURE : 夹具 A 17:14:46 cache enabled result=Ready bytes=66048 reused=false path=/data/user/0/com.modelshelf.fixture.alpha/files/model-cache/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c

共享实体只存一份；需要路径的 App 各复制一份；卸载只删自己那份。
