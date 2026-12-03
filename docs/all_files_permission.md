# 全盘访问权限（MANAGE_EXTERNAL_STORAGE）说明

面向接入方。主题：`allowAllFilesPath = true` 的零拷贝路径为什么在部分国产 ROM 上验不出来，
以及怎么在真机上自己确认。

## 1. 权限归属

- `MANAGE_EXTERNAL_STORAGE` 是**接入方 App 自己**声明与申请的权限，SDK 不声明、不申请。
- SDK 只做一件事：`Environment.isExternalStorageManager()` 为真时，把 `primary:` 目录树
  映射成 `/storage/emulated/0/...` 真实路径（`core/AllFilesPath`，有 JVM 单测）。
- 拿不到权限时 SDK 行为不变：`nativePath()` 返回 `IO_ERROR` 并提示改用 `nativeFd()`，
  `cache()` 正常复制，`openModel()` 仍可读。

接入方声明：

```xml
<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE"
    tools:ignore="ScopedStorage" />
```

申请（用户手动确认，不能静默授予）：

```kotlin
startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
    Uri.parse("package:$packageName")))
```

## 2. 为什么 `adb appops set` 在 MIUI 上无效

测试机 Redmi K60 Ultra（`23078PND5G`，HyperOS `V816.0.22.0.UMLCNXM`，Android 14）。
执行：

```
$ adb shell appops set com.modelshelf.fixture.alpha MANAGE_EXTERNAL_STORAGE allow
$ adb shell appops get com.modelshelf.fixture.alpha MANAGE_EXTERNAL_STORAGE
MANAGE_EXTERNAL_STORAGE: default; rejectTime=+4h58m18s98ms ago
```

写入没有生效，读回仍是 `default`，并留下 `rejectTime`。结论：**MIUI 把这次写入当成一次被拒绝的
请求记了下来**，而不是修改 appop。原因是 HyperOS 对「所有文件访问」这类敏感权限做了策略接管：
只有系统设置界面（`ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`）里的用户确认才改状态，
`adb`/`appops` 的写入被 ROM 静默丢弃。

同一条命令在 Pixel/AOSP 上通常是有效的——这是 ROM 差异，不是 SDK 差异。

## 3. 手动验证步骤（约 2 分钟）

1. 安装 debug 包：

   ```bash
   ./gradlew :fixtures:alpha:assembleDebug
   adb install -r fixtures/alpha/build/outputs/apk/debug/alpha-debug.apk
   ```

2. 打开系统设置 → 应用管理 → 夹具 A → 特殊权限 → **所有文件访问权限** → 允许。
   或直接：

   ```bash
   adb shell am start -a android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION \
     -d package:com.modelshelf.fixture.alpha
   ```

3. 确认状态：

   ```bash
   adb shell appops get com.modelshelf.fixture.alpha MANAGE_EXTERNAL_STORAGE
   # 期望：MANAGE_EXTERNAL_STORAGE: allow
   ```

4. 回到 App，点「全盘路径读小包」，看日志：

   ```
   allFiles path=/storage/emulated/0/Documents/ModelLibrary/packages/<digest>/payload/weights.bin read=65536/65536 size=65536
   ```

   未授权时应为：

   ```
   allFiles path=unavailable read=65536/65536 size=65536
   ```

## 4. SDK 侧的判定顺序

1. 开关：`ModelLibrarySdk.open(..., allowAllFilesPath = true)`。
2. 平台：API ≥ 30 且 `Environment.isExternalStorageManager()` 为真。
3. 目录：`treeDocId` 必须是 `primary:<相对路径>`（SD 卡/OTG 不映射）。
4. 路径：`AllFilesPath.resolve` 用 canonical 前缀确认在根内、拒绝 `Android/data`、要求 `isFile && canRead()`。
5. 任何一步不满足 → 退回 fd/stream/cache，不抛异常、不静默给坏路径。

## 5. 已覆盖 / 未覆盖

| 项 | 状态 |
| --- | --- |
| 未授权时的回落（`path=unavailable` 且仍可读 65536 字节） | 真机 A55 通过 |
| `primary:` 映射、越界、`Android/data`、不存在 | `AllFilesPathTest` 5 例 |
| 授权后的真实路径与零拷贝 | **未在真机验证**（MIUI 拒绝 appops；需按第 3 节手动授权后人工确认） |
| 非 `primary:` 卷（SD 卡、OTG） | 不映射，按回落处理 |
| 其他 ROM（ColorOS/One UI 等） | 未测 |

## 6. 发布前提醒

- Google Play 对 `MANAGE_EXTERNAL_STORAGE` 有用途审查；不通过时整个 App 会被拒。
  只在确实需要「直接读别人的共享目录」时声明，否则保持默认关闭。
- 即使拿到权限，共享目录仍可能被其他 App 删除；SDK 每次经过 `query` 都会按
  `ready.json` + 文件 size/mtime 指纹判断，必要时用 `verify(ref)` 做全量哈希。
