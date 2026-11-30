# PRD：Auto 无授权时明确报错

## 背景

接入方反馈「下载后模型不在公共目录，删 App 就重下」。排查结论：调用方没有共享授权，
`StorageSelection.Auto` 静默回落到了 `filesDir/ModelLibrary`，而 PRD §2.2 要求的是
「恢复已保存授权；尚未选择时提示授权」。静默回落既违背 PRD，也违背仓库「不做静默降级」的约定。

## 目标

1. `Auto` 只恢复本 App 已持久化的共享目录授权；没有授权时返回
   `LibraryOpen.Rejected(status = AUTH_REQUIRED, error.code = DIRECTORY_AUTH_REQUIRED)`，
   message 明确给出两条出路（选择目录并 `takePersistableUriPermission`，或显式 `AppPrivate`）。
2. `StorageSelection.AppPrivate` 成为进入私有目录的唯一途径，行为不变。
3. 行为变更写进 `docs/api_contract_v0.1.0.md` 与 `docs/integration_guide.md`。

## 非目标

- 不新增「自动拉起系统选择器」的便捷 API（Activity 生命周期属于调用方）。
- 不改 `SharedTree` 的既有语义与错误码集合。

## 验收

- A48：撤权后 `Auto` → `AUTH_REQUIRED` + 可操作 message；`AppPrivate` → `AVAILABLE/APP_PRIVATE`；随后恢复授权。
- 回归 A03（取消选择不影响已授权库）、A04（两 App 授权隔离）、A15（撤权重授权）。
- `./gradlew check` 绿；公开 API 基线一致（本变更不改签名）。
