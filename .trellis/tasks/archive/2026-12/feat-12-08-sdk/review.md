# 评审

## 契约一致性

- `upgradeOffer` / `migrateToShared` 均为**新增默认实现**，不破坏既有实现（AAR 二进制兼容；sealed 未新增分支）。
- `pendingSharedUpgrade()` 保留，避免破坏 0.1.x 接入方。
- `UpgradeOffer` 属于 `:core` 数据面，不含 URI，只含 `opaqueRootId`，与 A19 的隐私口径一致。

## 边界

- 只读评估：`upgradeOffer()` 不写任何文件（打开目标 store 只为读 `ready.json` 求和）。
- 不申请权限：仍由 App 自己拿 SAF/全盘。
- 不自动迁移：`migrateToShared` 只能显式调用；`autoMigrate` 仅在打开共享库时迁移到当前库，私有会话只打日志。

## 文档

- README 新增「存储与拷贝」表 + 三条规则；`integration_guide` §21；`api_contract` 增量表。
- 三处对「卸载删私有库、不动共享目录」「不删别人东西」「迁移显式」表述一致。
