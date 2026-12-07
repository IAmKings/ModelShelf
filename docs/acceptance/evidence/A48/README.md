
## A48 Auto 无授权不静默落私有目录 · 未通过

- ✅ 夹具 A 可打开共享库 — 11-30 16:19:42.436 29990 31103 I FIXTURE : 夹具 A 16:19:42 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 撤销本 App 授权 — 11-30 16:19:46.318 29990 29990 I FIXTURE : 夹具 A 16:19:46 revoke result=OK count=1 saved=true
- ❌ Auto 返回 AUTH_REQUIRED — 超时
- ❌ 原因说明可操作
- ✅ 显式 AppPrivate 才进私有目录 — 11-30 16:20:22.841 29990 31103 I FIXTURE : 夹具 A 16:20:22 open selection=AppPrivate status=AVAILABLE kind=APP_PRIVATE opaqueRoot=ccdfd5b9cfea0d51 display=AppPrivate
- ✅ 恢复共享授权 — 11-30 16:20:31.842 29990 31103 I FIXTURE : 夹具 A 16:20:31 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary

Auto = 恢复已保存共享授权；没有授权就报错，私有目录只能显式进入。

## A48 Auto 无授权不静默落私有目录 · 通过

- ✅ 夹具 A 可打开共享库 — 11-30 16:21:17.544 28533 32506 I FIXTURE : 夹具 A 16:21:17 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 撤销本 App 授权 — 11-30 16:21:21.199 28533 28533 I FIXTURE : 夹具 A 16:21:21 revoke result=OK count=1 saved=true
- ✅ Auto 返回 AUTH_REQUIRED — 11-30 16:21:24.491 28533 32506 I FIXTURE : 夹具 A 16:21:24 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ✅ 原因说明可操作 — 11-30 16:21:24.491 28533 32506 I FIXTURE : 夹具 A 16:21:24 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ✅ 显式 AppPrivate 才进私有目录 — 11-30 16:21:28.110 28533 32506 I FIXTURE : 夹具 A 16:21:28 open selection=AppPrivate status=AVAILABLE kind=APP_PRIVATE opaqueRoot=ccdfd5b9cfea0d51 display=AppPrivate
- ✅ 恢复共享授权 — 11-30 16:21:36.213 28533 32506 I FIXTURE : 夹具 A 16:21:36 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary

Auto = 恢复已保存共享授权；没有授权就报错，私有目录只能显式进入。

## A48 Auto 无授权不静默落私有目录 · 通过

- ✅ 夹具 A 可打开共享库 — 12-07 14:55:32.540 20860 21412 I FIXTURE : 夹具 A 14:55:32 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 撤销本 App 授权 — 12-07 14:55:37.730 20860 20860 I FIXTURE : 夹具 A 14:55:37 revoke result=OK count=1 saved=true
- ✅ Auto 返回 AUTH_REQUIRED — 12-07 14:55:42.017 20860 21412 I FIXTURE : 夹具 A 14:55:42 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ✅ 原因说明可操作 — 12-07 14:55:42.017 20860 21412 I FIXTURE : 夹具 A 14:55:42 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ✅ 显式 AppPrivate 才进私有目录 — 12-07 14:55:46.322 20860 21412 I FIXTURE : 夹具 A 14:55:46 open selection=AppPrivate status=AVAILABLE kind=APP_PRIVATE opaqueRoot=ccdfd5b9cfea0d51 display=AppPrivate
- ✅ 恢复共享授权 — 12-07 14:55:58.583 20860 21412 I FIXTURE : 夹具 A 14:55:58 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary

Auto = 恢复已保存共享授权；没有授权就报错，私有目录只能显式进入。

## A48 Auto 无授权不静默落私有目录 · 通过

- ✅ 夹具 A 可打开共享库 — 12-07 17:13:20.458 21847 22360 I FIXTURE : 夹具 A 17:13:20 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 撤销本 App 授权 — 12-07 17:13:25.580 21847 21847 I FIXTURE : 夹具 A 17:13:25 revoke result=OK count=1 saved=true
- ✅ Auto 返回 AUTH_REQUIRED — 12-07 17:13:29.813 21847 22360 I FIXTURE : 夹具 A 17:13:29 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ✅ 原因说明可操作 — 12-07 17:13:29.813 21847 22360 I FIXTURE : 夹具 A 17:13:29 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ✅ 显式 AppPrivate 才进私有目录 — 12-07 17:13:34.000 21847 22360 I FIXTURE : 夹具 A 17:13:34 open selection=AppPrivate status=AVAILABLE kind=APP_PRIVATE opaqueRoot=ccdfd5b9cfea0d51 display=AppPrivate
- ✅ 恢复共享授权 — 12-07 17:13:48.193 21847 22360 I FIXTURE : 夹具 A 17:13:48 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary

Auto = 恢复已保存共享授权；没有授权就报错，私有目录只能显式进入。
