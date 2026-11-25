
## A05 切换库根不影响在途任务 · 未通过

- ✅ 下载已开始 — 11-26 02:02:55.970 16972 17992 I MANAGER : 02:02:55 开始下载 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ← http://127.0.0.1:8080/models/asr-streaming/1/manifest.json
- ✅ 管理 App 已切到新库根 — 11-26 02:02:47.232 16972 17991 I MANAGER : 02:02:47 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ❌ 在途任务照常完成 — 超时
- ❌ 产物落在旧库根 X
- ✅ 新库根 Y 没有混入在途产物 — /storage/emulated/0/Documents/ModelLibraryAlt/packages=''

库根是「打开库时」的参数：切库根不会改变已在跑的传输的目标目录。

## A05 切换库根不影响在途任务 · 未通过

- ✅ 下载已开始 — 11-26 02:10:17.920 18048 21214 I MANAGER : 02:10:17 开始下载 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ← http://127.0.0.1:8080/models/asr-streaming/1/manifest.json
- ✅ 管理 App 已切到新库根 — 11-26 02:10:47.817 18048 21218 I MANAGER : 02:10:47 open status=AVAILABLE kind=SHARED_TREE opaque=0a9641787351db84
- ✅ 新库根已初始化 — /storage/emulated/0/Documents/ModelLibraryAlt/sdk-library.json
- ✅ 在途任务照常完成 — 11-26 02:11:06.511 18048 21214 I MANAGER : 02:11:06 下载完成 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 bytes=157290496 network=157290496 resumedFrom=0
- ❌ 产物落在旧库根 X
- ❌ 新库根 Y 没有混入在途产物 — /storage/emulated/0/Documents/ModelLibraryAlt/packages='98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2'
- ✅ 库根切回 ModelLibrary — 11-26 02:11:18.947 18048 21675 I MANAGER : 02:11:18 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945

库根是「打开库时」的参数：切库根不会改变已在跑的传输的目标目录。

## A05 切换库根不影响在途任务 · 通过

- ✅ 库根固定在 ModelLibrary — 11-26 02:14:18.335 20630 22804 I MANAGER : 02:14:18 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945
- ✅ 下载已开始 — 11-26 02:14:27.511 20630 22805 I MANAGER : 02:14:27 开始下载 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 ← http://127.0.0.1:8080/models/asr-streaming/1/manifest.json
- ✅ 管理 App 已切到新库根 — 11-26 02:14:57.938 20630 22806 I MANAGER : 02:14:57 open status=AVAILABLE kind=SHARED_TREE opaque=0a9641787351db84
- ✅ 新库根已初始化 — /storage/emulated/0/Documents/ModelLibraryAlt/sdk-library.json
- ✅ 在途任务照常完成 — 11-26 02:15:21.218 20630 22805 I MANAGER : 02:15:21 下载完成 asr-streaming@1#98e4cbc4e753f53884f74b4b10adffffe5d8dacb8fc3b21077854dd1e20d0ba2 bytes=157290496 network=157290496 resumedFrom=0
- ✅ 产物落在旧库根 X
- ✅ 新库根 Y 没有混入在途产物 — /storage/emulated/0/Documents/ModelLibraryAlt/packages=''
- ✅ 库根切回 ModelLibrary — 11-26 02:15:33.866 20630 22806 I MANAGER : 02:15:33 open status=AVAILABLE kind=SHARED_TREE opaque=84aa6d149c333945

库根是「打开库时」的参数：切库根不会改变已在跑的传输的目标目录。
