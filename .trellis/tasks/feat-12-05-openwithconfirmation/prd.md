# PRD：结构化身份确认与 openWithConfirmation（issue #5/#6）

## 背景

接入方指出两件事：库身份冲突只给 `Rejected(DIRECTORY_UNAVAILABLE)`，与「目录不可达」无法区分；
`RequiresConfirmation` 的「问用户 → 带标志重开」往返要靠每个接入方自己写状态机，漏一步用户就卡死。

## 范围

1. 新增 `LibraryOpen.RequiresIdentityConfirmation(location, storedLibraryId, currentLibraryId)`；
   身份冲突不再抛 `DIRECTORY_UNAVAILABLE`，该错误码只表示目录不可达。
2. 新增 `LibraryConfirmation { ForeignEntries, IdentityChanged }` 与
   `ModelLibrarySdk.openWithConfirmation(context, selection, onConfirm)`：
   复用同一个 selection 重试、最多 2 次、拒绝时原样返回 `Requires*`。
3. 管理 App 收到身份冲突时给出「确认库身份并继续」，确认后重开。
4. 夹具补「身份冲突打开 / 带确认打开 / 带确认拒绝」，验收 A61/A62。

## 非目标

- 不引入 Compose 依赖、不做开箱即用弹窗；`open()` 现有重载全部保留。
- 不改 `BUSY` 语义：不要在持锁上下文里调用。

## 验收

| 编号 | 判据 |
| --- | --- |
| A61 | 改库身份后 `identityOpen result=RequiresIdentityConfirmation`；`openWithConfirmation` 收到 `IdentityChanged`，确认后 `Ready` |
| A62 | 拒绝时 `confirmOpen accept=false result=RequiresIdentityConfirmation`，且没有打开库 |
| 回归 | `./gradlew check` 绿；API 基线更新后一致 |
