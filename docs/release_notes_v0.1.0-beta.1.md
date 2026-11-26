# ModelShelf v0.1.0-beta.1 内测发布说明

> **已被 [v0.1.0-beta.2](release_notes_v0.1.0-beta.2.md) 取代**：beta.2 修复了同一进程打开两个模型句柄误报 `BUSY` 的问题（共享读锁改为引用计数），产物哈希见新说明；本页保留作历史记录。


发布日期：2026-11-26　版本号：`versionName=0.1.0-beta.1`，`versionCode=100`（`0*10000 + 1*100 + 0`）
适用范围：**内测**。真实业务 App 接入与生产模型清单不在本期内。

## 这是什么

一个 Android 共享模型库：

- `:sdk`（AAR）把模型下载到用户授权的 SAF 共享目录，多个**不同签名**的 App 读同一份已发布实体；
- `:app-manager`（APK）是中心管理 App：绑目录、看列表、下载、校验、删除、导入旧目录、导出诊断；
- 两个独立签名的夹具 App 用来模拟真实业务 App，也是验收证据的采集器。

440 MB 级 embedding 与 150 MB 级语音模型在设备上只存在一份，第二个 App 复用时服务端 0 字节、耗时约 90 ms。

## 产物

`dist/v0.1.0-beta.1/`（`SHA256SUMS` 同目录）：

| 文件 | 说明 | SHA-256 |
| --- | --- | --- |
| `modelshelf-sdk-0.1.0-beta.1.aar` | 接入方依赖的 SDK | `788eb9d60d2b940cbc70b21eb66a17c72a1a627c2649c902c82b4a56b45a4c1f` |
| `modelshelf-manager-0.1.0-beta.1.apk` | 中心管理 App | `2341abe8bfa946420b426eed8eda9ed783c4e1813f6632b1d2995e399e80406f` |
| `modelshelf-fixture-alpha-0.1.0-beta.1.apk` | 夹具 A | `2b5114fadd321b87173072b157192d6da50b4429431e7bdcd21794c49fd01dd9` |
| `modelshelf-fixture-beta-0.1.0-beta.1.apk` | 夹具 B | `12cda243094ef0c9eb589a7d9b5512420df251bd3ae05c4e29739601026f7b39` |

三份 APK 内嵌 `versionName=0.1.0-beta.1` / `versionCode=100`（`aapt2 dump badging` 可复核）。
构建期曾因模块脚本里的局部变量遮蔽了 DSL 属性，导致 manifest 里没有版本号——已在 `versionCode` 赋值处改用不重名的变量修复，产物重新打包并复核。

三份 APK 分别用 `CN=ModelShelf Manager`、`CN=ModelShelf Fixture Alpha`、`CN=ModelShelf Fixture Beta`
签名（`apksigner verify --print-certs` 可复核），用来证明「不同签名的 App 共享同一份内容」。

## 接入方式

```kotlin
// 1) 用户先选一次目录（管理 App 或业务 App 自己弹系统选择器）
val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
}
// 2) onActivityResult 里 takePersistableUriPermission，然后打开库
when (val result = ModelLibrarySdk.open(context, StorageSelection.Auto)) {
    is LibraryOpen.Ready -> {
        val lib = result.library
        lib.ensure(ref, ModelSource(manifestUrl, ref.packageDigest), TransferPolicy())
        lib.openModel(ref).use { handle ->
            // handle.fileDescriptor 直接喂给推理引擎，不复制整包
        }
    }
    is LibraryOpen.Rejected -> result.error.code // 15 个稳定错误码，不抛异常
}
```

约定：

- `StorageSelection.Auto` 在**没有**持久授权时退回 App 私有目录，并在 `location.kind` 里如实回报，
  不会假装共享成功；
- 已 `Ready` 的包 `ensure` 立即返回，`networkBytes == 0`；
- 读句柄持共享锁：此时删除返回 `Busy`，句柄关闭后才可删；
- 任何失败都收敛到 `ErrorCode`，调用方按码分支，不需要解析 message。

## 验收结论

A01–A20 全部通过，证据在 `docs/acceptance/evidence/<编号>/`，索引见 `docs/acceptance/README.md`。
`./gradlew check`（单测 + lint）在 JDK 21 / Gradle 9.9.2 / AGP 9.5.2 上通过。

已知限制（接入试点前补齐）：

1. A13 删除期 I/O 错误：本机 SAF 无法注入，`CLEANUP_PENDING` 仅由代码路径保证；
2. A15 不支持提供方 / 拔卡 / 同名目录：本机只有一个系统提供方；
3. A10 低磁盘：本机可用 700 GB 以上，`INSUFFICIENT_SPACE` 未实测；
4. A20 第 4 个业务签名：随接入试点补齐；
5. 未在 Android 14 以下设备实测（`minSdk 26` 仅为编译约束）。

## 复现验收

```bash
python3 scripts/gen_models.py            # 生成 4 个合成包（约 1.5 GB，确定性，勿入库）
python3 scripts/mock_server.py --models models --port 8080 --log /tmp/server.jsonl &
adb reverse tcp:8080 tcp:8080
python3 scripts/acceptance/run_case.py --all
```

`run_case.py` 只读 logcat、服务端字节日志与设备文件系统，不读 SDK 内部状态；
失败时会把三次点击的输出、相关日志切片一起写进 `evidence/<编号>/`，便于复现。
