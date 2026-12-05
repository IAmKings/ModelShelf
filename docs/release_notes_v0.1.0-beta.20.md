# ModelShelf v0.1.0-beta.20（内测）

发布日期：2026-12-05。这一版处理接入方 issue #5/#6，**纯新增 API，无破坏性变更**。

## 这一版改了什么

### 1. 库身份冲突有了自己的类型（#5）

以前「目录被换掉过」和「目录暂时不可达」共用 `Rejected(DIRECTORY_UNAVAILABLE)`，调用方只能
匹配中文文案，或者对所有 `DIRECTORY_UNAVAILABLE` 盲目带 `confirmIdentity = true`。

```kotlin
when (val opened = ModelLibrarySdk.open(context, selection)) {
    is LibraryOpen.RequiresIdentityConfirmation -> {
        // opened.location / opened.storedLibraryId / opened.currentLibraryId
        // 确认后：open(context, selection, confirmIdentity = true)
    }
    is LibraryOpen.Rejected -> // DIRECTORY_UNAVAILABLE 现在只表示目录不可达
}
```

### 2. 新增 `openWithConfirmation`（#6）

把「问用户 → 带标志重开」的往返收进 SDK，调用方只需要回答是/否：

```kotlin
val opened = ModelLibrarySdk.openWithConfirmation(context, selection) { confirmation ->
    when (confirmation) {
        is LibraryConfirmation.ForeignEntries -> askUser(...)
        is LibraryConfirmation.IdentityChanged -> askUser(...)
    }
}
```

- 内部复用同一个 `selection`，不需要从 `location` 反推；
- 拒绝时原样返回 `Requires*`，仍可自行展示或延后；
- 最多重试 2 次；`onConfirm` 可能在任意线程，KDoc 已写明；
- 旧 `open(...)` 四个重载全部保留，两条路并存。

### 3. 管理 App

收到身份冲突时显示「确认库身份并继续」，确认后重开；不再只给一句「模型库不可用」。

## 验证

| 用例 | 结果 |
| --- | --- |
| A61 | `identityOpen result=RequiresIdentityConfirmation` → `confirmOpen accept=true result=Ready` |
| A62 | 拒绝时原样返回 `RequiresIdentityConfirmation`，且没有打开库 |
| `./gradlew check` | 绿 |
| 公开 API | 1700 行一致（含新增类型与 `openWithConfirmation`） |

## 产物

| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `modelshelf-manager-0.1.0-beta.20.apk` | 2,027,491 | `aba7693d81b720921c619c5e3f5089c4e679bd18176fd31739b349e6ff7ef250` |
| `modelshelf-sdk-0.1.0-beta.20.aar` | 209,031 | `7abfa0578dd4d1718eaebe9bca6944cb1343f34cb1b00b92fe6abd78042e051f` |
| `modelshelf-core-0.1.0-beta.20.jar` | 223,326 | `6f097add864f059b3f9f635697a92a9d6257148fa1e33e476fe5e3c5e0d4e840` |

`SHA256SUMS` 随资产发布，`shasum -a 256 -c` 三条通过；manager/core 因 CI 重签与本地不同，以 Release 为准。

## 升级提示（源码级）

`LibraryOpen` 是 sealed 类型：如果你对所有分支做穷举、没有 `else`，升级后 `when` 会要求补
`RequiresIdentityConfirmation` 分支。加一个分支或 `else` 即可，**不是运行期破坏**，已安装的
旧 APK 也不需要立即改。`samples/consumer` 就是这么被 CI 抓到的。

## 已知限制

- `openWithConfirmation` 不弹 UI，弹窗仍由接入方负责（SDK 不引 Compose）。
- 其余限制见 `docs/acceptance/README.md` 的「已知限制」。
