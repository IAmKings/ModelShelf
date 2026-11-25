# T1 平台能力探针结论

**执行**：`./scripts/acceptance/probe_lock.sh`（真机 6D8H6TXSDYXC85PZ，Xiaomi 23078PND5G / Android 14 / SDK 34）
**原始日志**：同目录 `probe-logcat.txt`
**被测对象**：`:testing` 中的 `ProbeActivity`，由两个不同签名的夹具 App（`com.modelshelf.fixture.alpha` / `.beta`）各自运行。

## 结论 1：两个不同签名的 App 可各自持久持有同一个共享目录

```
11-25 16:54:06.358  8320 I PROBE : dump: persisted=1 [...tree/primary%3ADocuments%2FModelLibrary r=true w=true]
11-25 16:54:10.891  9545 I PROBE : dump: persisted=1 [...tree/primary%3ADocuments%2FModelLibrary r=true w=true]
```

- 两个包名不同、签名不同的 App，`takePersistableUriPermission` 各自成功，同一个 tree URI。
- 授权在 `am force-stop` 之后仍然存在（探针第二次冷启动仍读到 `persisted=1`）。
- 因此 PRD §2「多 App 读同一份已发布实体」的前提成立，不需要任何额外豁免或系统权限。

## 结论 2：FUSE 之上的共享目录支持可用的 FileLock

关键一行：文件描述符落在 `/storage/emulated/0/Documents/ModelLibrary/sdk-library.lock`，
即外部存储的 FUSE 挂载，而锁语义完整：

| 语义 | 证据 | 结果 |
| --- | --- | --- |
| 共享锁可被两进程同时持有 | 16:54:15 beta `shared acquired=true`；16:54:19 alpha `shared acquired=true` | 通过 |
| 共享持有时独占失败 | 16:54:23 alpha `exclusive acquired=false` | 通过 |
| 独占持有时独占失败 | 16:54:48 alpha `exclusive acquired=false`（beta 16:54:42 起持 20s） | 通过 |
| 持锁进程被杀即释放 | beta 16:54:51 被 force-stop；alpha 16:54:54 拿到独占（早于 beta 的 16:55:02 自然释放点） | 通过 |

因此 PRD §5 的互斥方案（锁键 = libraryId + packageDigest，读用共享锁、写用独占锁）
**按原设计实现即可**，不需要退回到「独占文档创建 + 心跳」这类降级协调方式。

## 结论 3：两处必须写进实现的平台细节

1. **共享锁需要可读通道**。同一个 SAF `ParcelFileDescriptor`，用 `FileOutputStream` 包裹后
   调 `tryLock(0, MAX, true)` 会抛 `NonReadableChannelException`；必须用 `FileInputStream`
   包裹（独占锁则要求可写）。实测：

   ```
   lock: shared acquired=EXCEPTION java.nio.channels.NonReadableChannelException
   ```

   实现上对锁文件同时持有一个 `"rw"` 的 PFD，按需包成读通道（共享）或写通道（独占）；
   同一进程内不要同时持有同一文件的共享与独占锁，`FileChannel` 会抛
   `OverlappingFileLockException`。

2. **系统选择器可用 `EXTRA_INITIAL_URI` 预定位**。传
   `content://com.android.externalstorage.documents/document/primary%3ADocuments%2FModelLibrary`
   可让 DocumentsUI 直接落在目标目录，用户只需点「使用此文件夹」再确认一次。
   验收脚本据此避免在目录树里盲点；产品侧同样应使用该能力减少用户操作步骤（对应 A03 的取消指引）。

## 对设计的影响

- 共享/私有存储的主路径确定：SAF 树 + `sdk-library.lock` 独占锁 + `locks/<digest>.lock` 包级锁。
- 锁文件放在库根目录而非 `/sdcard` 根，避免越权与多库冲突。
- 需要为「选择器取消」和「授权被撤销」准备独立的指引文案与状态（A03 / A15），
  探针已验证取消路径会回调 `RESULT_CANCELED`，此时不应触发任何下载。

## 尚未覆盖（留待后续任务）

- 不同提供方（本地 / 云盘 DocumentsProvider）的行为差异（A15）。
- 低磁盘、网络中断、进程在提交过程中被杀等故障注入（A09/A10）。
- Android 14 以下机型的 FUSE 行为（当前仅一台设备可用）。
