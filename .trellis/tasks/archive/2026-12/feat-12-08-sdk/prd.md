# PRD：把迁移评估与带进度迁移下沉为 SDK 契约

## 背景

`pendingSharedUpgrade()` / `migratePrivate()` / 管理 App 的 `detectUpgrade()` 各自实现了一部分「私有库搬到共享目录」的能力，接入方拿不到完整语义，只能弹自己的提示或干脆不提示。

## 目标

1. SDK 提供**只读评估**：私有库 + 有效写授权时返回 `UpgradeOffer`（模型数、字节、共享已有字节、可读理由），不写、不弹窗、不申请权限。
2. SDK 提供**私有会话内可调用**的带进度迁移 `migrateToShared(onProgress)`，内部自己找最近一条写授权。
3. 首次 `open(AppPrivate)` 成功后打一条 `MODELSDK upgrade offer …` 日志，开发者看日志即可发现。
4. README 写清「存储与拷贝：谁占空间、谁复制」的边界表与三条规则；`integration_guide` 给接入示例。

## 非目标

- 不自动弹窗、不自动迁移、不申请权限。
- 不动 SAF/全盘路径的既有语义。
- 不新增设备用例（迁移行为已由 A64/A65/A66 覆盖）。

## 验收

- `upgradeOffer()`：私有库 + 授权 → 非空且 `benefitBytes = bytes - alreadySharedBytes`；共享库/无授权 → null。
- `migrateToShared()`：私有会话调用可完成迁移，逐包回调 `MigrationRecord`（含 `fraction`），成功后删私有副本。
- 默认实现返回 `null` / `MigrationSummary.None`，旧实现无需修改。
- README/guide/api_contract 三处文档一致；`./gradlew check` 绿；公开 API 基线重冻（1839 行）。
