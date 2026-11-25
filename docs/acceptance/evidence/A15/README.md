
## A15 授权丢失时状态可区分 · 未通过

- ✅ 初始可用 — 11-26 02:24:51.117 29669 31720 I FIXTURE : 夹具 A 02:24:51 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 本 App 授权已撤销 — 11-26 02:24:54.900 29669 29669 I FIXTURE : 夹具 A 02:24:54 revoke result=OK count=1 saved=true
- ✅ 显式打开返回 AUTH_REQUIRED — 11-26 02:24:57.535 29669 31720 I FIXTURE : 夹具 A 02:24:57 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ❌ 重新授权后恢复可用 — 超时

已知限制：真机仅有 external storage 提供方，无法演练『不支持的提供方』；○ 拔卡/同名目录场景留待接入试点设备覆盖。

## A15 授权丢失时状态可区分 · 未通过

- ✅ 初始可用 — 11-26 02:26:08.293 30618 32742 I FIXTURE : 夹具 A 02:26:08 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 本 App 授权已撤销 — 11-26 02:26:11.956 30618 30618 I FIXTURE : 夹具 A 02:26:11 revoke result=OK count=1 saved=true
- ✅ 显式打开返回 AUTH_REQUIRED — 11-26 02:26:15.047 30618 32742 I FIXTURE : 夹具 A 02:26:15 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ❌ 重新授权后恢复可用

已知限制：真机仅有 external storage 提供方，无法演练『不支持的提供方』；拔卡/同名目录场景留待接入试点设备覆盖。

## A15 授权丢失时状态可区分 · 通过

- ✅ 初始可用 — 11-26 02:26:49.990 31205  2325 I FIXTURE : 夹具 A 02:26:49 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 本 App 授权已撤销 — 11-26 02:26:53.838 31205 31205 I FIXTURE : 夹具 A 02:26:53 revoke result=OK count=1 saved=true
- ✅ 显式打开返回 AUTH_REQUIRED — 11-26 02:26:56.532 31205  2325 I FIXTURE : 夹具 A 02:26:56 open selection=SharedTree(treeUri=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary) rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED
- ✅ 重新授权后恢复可用

已知限制：真机仅有 external storage 提供方，无法演练『不支持的提供方』；拔卡/同名目录场景留待接入试点设备覆盖。
