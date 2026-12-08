
## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 11-26 01:22:29.573 18817 21805 I FIXTURE : 夹具 A 01:22:29 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-26 01:22:34.939 19976 21966 I FIXTURE : 夹具 B 01:22:34 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ❌ B 显式打开被拒 — 超时
- ✅ A 仍持有授权 — 11-26 01:23:12.244 21042 22368 I FIXTURE : 夹具 A 01:23:12 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 11-26 01:24:48.465 21872 23071 I FIXTURE : 夹具 A 01:24:48 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ❌ B 打开同一个共享库 — 11-26 01:24:53.609 22026 23220 I FIXTURE : 夹具 B 01:24:53 open selection=Auto status=AVAILABLE kind=APP_PRIVATE opaqueRoot=7d162f534e686f5b display=AppPrivate
- ✅ B 撤销自己的授权
- ❌ B 显式打开被拒 — 超时
- ✅ A 仍持有授权 — 11-26 01:25:30.956 22423 23589 I FIXTURE : 夹具 A 01:25:30 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 11-26 01:27:07.271 23271 24327 I FIXTURE : 夹具 A 01:27:07 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ❌ B 打开同一个共享库 — 11-26 01:27:12.354 23652 24479 I FIXTURE : 夹具 B 01:27:12 open selection=Auto status=AVAILABLE kind=APP_PRIVATE opaqueRoot=7d162f534e686f5b display=AppPrivate
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-26 01:28:14.057 23652 24479 I FIXTURE : 夹具 B 01:28:14 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-26 01:28:14.856 24181 25079 I FIXTURE : 夹具 A 01:28:14 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 11-26 01:30:28.254 25138 26250 I FIXTURE : 夹具 A 01:30:28 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ❌ B 打开同一个共享库 — 11-26 01:30:33.322 25656 26409 I FIXTURE : 夹具 B 01:30:33 open selection=Auto status=AVAILABLE kind=APP_PRIVATE opaqueRoot=7d162f534e686f5b display=AppPrivate
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-26 01:31:30.957 25656 26409 I FIXTURE : 夹具 B 01:31:30 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-26 01:31:31.784 25913 27022 I FIXTURE : 夹具 A 01:31:31 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 11-26 01:33:20.148 26306 28032 I FIXTURE : 夹具 A 01:33:20 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-26 01:33:25.356 26455 28329 I FIXTURE : 夹具 B 01:33:25 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-26 01:33:31.880 26455 28329 I FIXTURE : 夹具 B 01:33:31 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-26 01:33:32.617 27079 28712 I FIXTURE : 夹具 A 01:33:32 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-26 01:34:51.205 28147 29986 I FIXTURE : 夹具 A 01:34:51 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-26 01:34:57.172 28456 30256 I FIXTURE : 夹具 B 01:34:57 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-26 01:35:03.620 28456 30256 I FIXTURE : 夹具 B 01:35:03 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-26 01:35:04.327 28855 30676 I FIXTURE : 夹具 A 01:35:04 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-27 00:15:47.757 23340 24685 I FIXTURE : 夹具 A 00:15:47 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-27 00:15:53.123 24105 24841 I FIXTURE : 夹具 B 00:15:53 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-27 00:16:01.098 24105 24841 I FIXTURE : 夹具 B 00:16:01 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-27 00:16:01.798 24490 25027 I FIXTURE : 夹具 A 00:16:01 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-27 00:29:46.631  7302  8656 I FIXTURE : 夹具 A 00:29:46 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-27 00:29:51.938  8175  8865 I FIXTURE : 夹具 B 00:29:51 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-27 00:29:58.522  8175  8865 I FIXTURE : 夹具 B 00:29:58 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-27 00:29:59.233  8460  9109 I FIXTURE : 夹具 A 00:29:59 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-27 01:09:19.049  3368  5469 I FIXTURE : 夹具 A 01:09:19 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-27 01:09:24.318  4847  5835 I FIXTURE : 夹具 B 01:09:24 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-27 01:09:31.150  4847  5835 I FIXTURE : 夹具 B 01:09:31 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-27 01:09:31.874  5160  6225 I FIXTURE : 夹具 A 01:09:31 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-27 15:06:47.173 19988 21187 I FIXTURE : 夹具 A 15:06:47 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-27 15:06:52.438 20806 21327 I FIXTURE : 夹具 B 15:06:52 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-27 15:06:59.337 20806 21327 I FIXTURE : 夹具 B 15:06:59 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-27 15:07:00.023 21013 21528 I FIXTURE : 夹具 A 15:07:00 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-27 15:31:53.017  3942  6057 I FIXTURE : 夹具 A 15:31:53 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-27 15:31:58.794  5155  6328 I FIXTURE : 夹具 B 15:31:58 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-27 15:32:05.800  5155  6328 I FIXTURE : 夹具 B 15:32:05 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-27 15:32:06.549  5788  6601 I FIXTURE : 夹具 A 15:32:06 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-28 16:36:24.676 12749 14267 I FIXTURE : 夹具 A 16:36:24 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-28 16:36:29.902 13881 14420 I FIXTURE : 夹具 B 16:36:29 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-28 16:36:36.692 13881 14420 I FIXTURE : 夹具 B 16:36:36 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-28 16:36:37.436 14105 14615 I FIXTURE : 夹具 A 16:36:37 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-28 17:19:08.248 10079 12144 I FIXTURE : 夹具 A 17:19:08 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-28 17:19:13.587 10735 12295 I FIXTURE : 夹具 B 17:19:13 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-28 17:19:20.517 10735 12295 I FIXTURE : 夹具 B 17:19:20 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-28 17:19:21.261 11979 12512 I FIXTURE : 夹具 A 17:19:21 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-28 17:59:10.693  8100  9146 I FIXTURE : 夹具 A 17:59:10 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-28 17:59:16.108  8779  9294 I FIXTURE : 夹具 B 17:59:16 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-28 17:59:22.871  8779  9294 I FIXTURE : 夹具 B 17:59:22 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-28 17:59:23.574  8982  9481 I FIXTURE : 夹具 A 17:59:23 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 11-30 16:22:16.253 31158  3316 I FIXTURE : 夹具 A 16:22:16 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ A 可读大包
- ✅ B 打开同一个共享库 — 11-30 16:23:21.628 32618  4641 I FIXTURE : 夹具 B 16:23:21 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-30 16:23:28.905 32618  4641 I FIXTURE : 夹具 B 16:23:28 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-30 16:23:29.581  2329  4997 I FIXTURE : 夹具 A 16:23:29 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 11-30 16:25:36.048  4763  6532 I FIXTURE : 夹具 A 16:25:36 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ A 可读大包
- ✅ B 打开同一个共享库 — 11-30 16:26:41.008  5121  7433 I FIXTURE : 夹具 B 16:26:41 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-30 16:26:49.884  5121  7433 I FIXTURE : 夹具 B 16:26:49 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-30 16:26:50.611  6211  7769 I FIXTURE : 夹具 A 16:26:50 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ❌ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 11-30 16:29:03.189  6642  9205 I FIXTURE : 夹具 A 16:29:03 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 11-30 16:29:08.597  7562  9487 I FIXTURE : 夹具 B 16:29:08 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 11-30 16:29:15.346  7562  9487 I FIXTURE : 夹具 B 16:29:15 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ A 仍持有授权 — 11-30 16:29:16.066  7868  9905 I FIXTURE : 夹具 A 16:29:16 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 12-07 02:25:10.257 26919 28671 I FIXTURE : 夹具 A 02:25:10 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 02:25:17.076 28013 28831 I FIXTURE : 夹具 B 02:25:17 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-07 02:25:27.377 28013 28831 I FIXTURE : 夹具 B 02:25:27 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-07 02:25:28.155 28501 29181 I FIXTURE : 夹具 A 02:25:28 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 12-07 02:51:37.569 14845 15541 I FIXTURE : 夹具 A 02:51:37 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 02:51:44.475 14847 15909 I FIXTURE : 夹具 B 02:51:44 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-07 02:51:53.844 14847 15909 I FIXTURE : 夹具 B 02:51:53 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-07 02:51:54.599 15207 16355 I FIXTURE : 夹具 A 02:51:54 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 12-07 03:05:00.259 23325 24621 I FIXTURE : 夹具 A 03:05:00 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ❌ B 打开同一个共享库 — 12-07 03:05:07.185 23326 24807 I FIXTURE : 夹具 B 03:05:07 open selection=Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=Auto 没有可用的共享目录授权：请让用户选择目录并 takePersistableUriPermission，或显式使用 StorageSelection.AppPrivate
- ❌ B 撤销自己的授权
- ❌ B 显式打开被拒 — 超时
- ✅ A 仍持有授权 — 12-07 03:08:09.332 24424 26194 I FIXTURE : 夹具 A 03:08:09 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 12-07 03:13:26.359 29231 29618 I FIXTURE : 夹具 A 03:13:26 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 03:13:33.306 29232 29817 I FIXTURE : 夹具 B 03:13:33 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-07 03:13:43.355 29232 29817 I FIXTURE : 夹具 B 03:13:43 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-07 03:13:44.109 29440 30018 I FIXTURE : 夹具 A 03:13:44 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 12-07 03:58:13.287 27726 28135 I FIXTURE : 夹具 A 03:58:13 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 03:58:20.158 27729 28338 I FIXTURE : 夹具 B 03:58:20 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-07 03:58:30.213 27729 28338 I FIXTURE : 夹具 B 03:58:30 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-07 03:58:30.945 27951 28543 I FIXTURE : 夹具 A 03:58:30 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 12-07 12:40:52.388 19106 19580 I FIXTURE : 夹具 A 12:40:52 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 12:40:59.075 19107 19744 I FIXTURE : 夹具 B 12:40:59 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ❌ B 显式打开被拒 — 超时
- ✅ A 仍持有授权 — 12-07 12:41:40.483 19359 20282 I FIXTURE : 夹具 A 12:41:40 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 未通过

- ✅ A 打开共享库 — 12-07 12:52:48.035 27285 27549 I FIXTURE : 夹具 A 12:52:48 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 12:52:54.794 27381 27733 I FIXTURE : 夹具 B 12:52:54 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-07 12:53:05.585 27381 27733 I FIXTURE : 夹具 B 12:53:05 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-07 12:53:06.329 27382 27952 I FIXTURE : 夹具 A 12:53:06 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ❌ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 12-07 14:07:55.817 15304 16172 I FIXTURE : 夹具 A 14:07:55 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 14:08:02.561 15305 16463 I FIXTURE : 夹具 B 14:08:02 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-07 14:08:13.110 15305 16463 I FIXTURE : 夹具 B 14:08:13 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-07 14:08:13.857 15780 16847 I FIXTURE : 夹具 A 14:08:13 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 12-07 16:34:06.161 20296 20718 I FIXTURE : 夹具 A 16:34:06 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-07 16:34:12.936 20297 20893 I FIXTURE : 夹具 B 16:34:12 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-07 16:34:23.395 20297 20893 I FIXTURE : 夹具 B 16:34:23 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-07 16:34:24.114 20546 21120 I FIXTURE : 夹具 A 16:34:24 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。

## A04 授权按 App 隔离 · 通过

- ✅ A 打开共享库 — 12-09 01:36:09.908  3783  5485 I FIXTURE : 夹具 A 01:36:09 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ A 可读大包
- ✅ B 打开同一个共享库 — 12-09 01:36:16.609  3784  5899 I FIXTURE : 夹具 B 01:36:16 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销自己的授权
- ✅ B 显式打开被拒 — 12-09 01:36:26.971  3784  5899 I FIXTURE : 夹具 B 01:36:26 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED message=共享目录的持久授权已失效
- ✅ A 仍持有授权 — 12-09 01:36:27.770  5086  6431 I FIXTURE : 夹具 A 01:36:27 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ B 撤销后 A 仍能读
- ✅ B 可重新授权

持久授权按包隔离：撤销只影响自己，另一个 App 的读取不受影响。
