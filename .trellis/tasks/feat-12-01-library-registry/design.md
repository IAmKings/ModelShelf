# 设计：多库注册表与共享模型配置

## 1. 模块边界

| 模块 | 改动 |
| --- | --- |
| `:core` | `ModelPolicy`/`ModelRule` 数据模型、`LibraryLayout.POLICY_JSON`、`rootEntries` 加一项 |
| `:sdk` | `ModelLibrary.policy()`、`ModelLibrary.savePolicy()`；`SafeModelLibrary` 读写实现（库锁内原子写） |
| `:app-manager` | 库注册表（prefs + UI）、策略编辑（模型列表页）、切换/重命名/移除 |
| `:testing` | 夹具新增「读取策略」按钮，打 `policy enabled=… defaultVersion=… mirrors=…` |
| `scripts/acceptance` | A51/A52 |

## 2. 多库注册表

- 位置：Manager 自己的 `SharedPreferences`（不是共享文件）——它是「这台设备上这个 App
  用过的库」，换 App 不该看到别人选过哪些目录。
- 结构：`{"treeUri":"content://…","displayName":"ModelLibrary","opaqueId":"84aa6d14…","lastUsedAt":0}`，
  上限 8，`lastUsedAt` 倒序；UI 不显示 URI 原文。
- 切换流程：
  1. 查 `persistedUriPermissions` 是否仍有写权限；
  2. 有 → `open(SharedTree(uri), confirmIdentity = true)`（身份变化由已有机制确认）；
  3. 没有 → 设 `AUTH_REQUIRED` 提示，保留条目，点「重新授权」走选择器；
  4. 成功后更新 `lastUsedAt`，并写 prefs 的当前 `treeUri`（兼容旧逻辑）。
- 移除条目只删注册表项，不 revoke 授权、不删文件；「撤销本 App 授权」仍是独立动作。

## 3. 共享模型配置

- 文件名 `models.policy.json`，放库根；`LibraryLayout.rootEntries` 增加，避免被
  `foreignEntries` 误判。
- 结构（`ModelPolicy`）：
  - `schemaVersion: Int = 1`
  - `updatedAtMillis: Long`
  - `updatedBy: String`（包名）
  - `models: Map<String, ModelRule>`，`ModelRule(enabled: Boolean = true,
    defaultCompatVersion: Int? = null, mirrors: List<String> = emptyList())`
- 写入：`savePolicy` 在库锁内 `writeAtomic`；`updatedBy` 用 `context.packageName`；
  `updatedAtMillis` 由 SDK 填，调用方不用传。
- 读取：`policy()` 解析失败或文件不存在 → `null`；schemaVersion 过高 → 抛
  `SCHEMA_UNSUPPORTED`（与 `sdk-library.json` 同规则）。
- **不强制**：`ensure`/`openModel` 不检查策略；文档与 PRD 都写明，接入方自行决定。

## 4. Manager UI

- 存储位置页：
  - 「已知库根」列表：显示名 + opaqueId 前缀 + 「当前」；
  - 操作：切换 / 重命名 / 移除；底部「添加库根」。
- 模型列表页：选中模型后展示「策略」面板：启用开关、默认版本数字、镜像文本框（逗号分隔），
  「保存策略」写文件并打 `policy saved models=…`。
- 空列表仍按 A50 的提示逻辑。

## 5. 验收

- **A51**：准备 `ModelLibraryAlt`（空库）→ 注册两个根 → 切到 Alt，`list` 为空、不显示主库模型；
  切回主库，`list` 有模型；移除 Alt 条目，主库仍可打开；撤掉主库授权后切换 → `AUTH_REQUIRED`；
  重新授权恢复。
- **A52**：Manager 保存策略（停用比 `smoke-tiny`、`defaultCompatVersion=2`、一条镜像）→
  `cat` 文件断言字段；夹具「读取策略」日志完全一致；`foreignEntries` 不报
  `models.policy.json`；删除文件后 `policy()` 返回 `null`。
- 回归 A05/A04/A25/A48；`check` 绿；API 基线只增。

## 6. 取舍

- 不做策略合并与冲突提示：后写覆盖，`updatedAtMillis` 可见。
- 不做「跨库聚合」：一次一个库根，语义清晰。
- 不做策略强制：SDK 只提供事实，不替业务做启用/禁用决定。
