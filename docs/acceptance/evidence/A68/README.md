
## A68 默认位置常量 · 未通过

- ❌ 常量可读 — 超时
- ❌ tree URI 指向 primary:Documents/ModelLibrary
- ❌ 文件路径以主存储开头

接入方不需要自己拼 paths；这一处常量同时服务 SAF 与全盘两条入口。

## A68 默认位置常量 · 通过

- ✅ 常量可读 — 12-08 03:38:08.776 17748 17748 I FIXTURE : 夹具 A 03:38:08 defaultLocation tree=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary path=/storage/emulated/0/Documents/ModelLibrary relative=Documents/ModelLibrary
- ✅ tree URI 指向 primary:Documents/ModelLibrary — 12-08 03:38:08.776 17748 17748 I FIXTURE : 夹具 A 03:38:08 defaultLocation tree=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary path=/storage/emulated/0/Documents/ModelLibrary relative=Documents/ModelLibrary
- ✅ 文件路径以主存储开头 — 12-08 03:38:08.776 17748 17748 I FIXTURE : 夹具 A 03:38:08 defaultLocation tree=content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FModelLibrary path=/storage/emulated/0/Documents/ModelLibrary relative=Documents/ModelLibrary

接入方不需要自己拼 paths；这一处常量同时服务 SAF 与全盘两条入口。
