# PRD：多库注册表与共享模型配置

## 背景

中心管理 App 现在只记一个 `treeUri`，换目录要重新走系统选择器；「启用哪些模型、默认版本、
镜像优先级」只存在于各 App 的代码里，无法集中配置。这两点让 Manager 更像「单库查看器」，
而不是中心。

约束：**不申请全盘文件权限**。Manager 只能管理用户授权的库根；隔离是特性，不是缺陷。

## 目标

1. **多库注册表**：记住多个已授权的库根（显示名 + opaqueId + 最近使用时间），可直接切换、
   重命名、移除；切换时复用该根的持久授权，授权丢失则提示重新授权，不静默回落。
2. **共享模型配置**：在库根写入 `models.policy.json`，包含每个 modelId 的启用状态、默认
   `compatVersion`、镜像优先级；Manager 编辑，所有 App 通过 SDK 读同一份。

## 非目标

- SDK 不强制执行策略（`ensure` 不会因为 `enabled=false` 拒绝）；策略是「建议 + 一致性」，
  强制逻辑留给接入方。
- 不做跨库聚合列表；一次只操作一个库根。
- 不引入全盘权限，不做跨 App 私有副本的枚举。

## 交付

### A. 多库注册表（Manager 本地）

- 存储：`SharedPreferences("modelshelf-libraries")`，JSON 数组
  `[{treeUri, displayName, opaqueId, lastUsedAtMillis}]`，上限 8 个，按 `lastUsedAt` 倒序。
- 切换：`ModelLibrarySdk.open(SharedTree(uri))`；持久授权缺失 → `AUTH_REQUIRED`，UI 给
  「重新授权」按钮；`libraryId` 变化 → 走已有的 `confirmIdentity` 确认。
- UI：存储位置页列出「已知库根」，当前项高亮，操作为「切换 / 重命名 / 移除」；
  「添加库根」复用现有选择器。
- 诊断导出只写 opaqueId，不写 URI 原文。

### B. 共享模型配置

- 文件：库根下 `models.policy.json`（`LibraryLayout.POLICY_JSON`，加入 `rootEntries`，
  避免被当成无关文件）。
- 结构：
  ```json
  {"schemaVersion":1,"updatedAtMillis":0,"updatedBy":"com.modelshelf.manager",
   "models":{"smoke-tiny":{"enabled":true,"defaultCompatVersion":1,"mirrors":["https://…"]}}}
  ```
- SDK：`ModelPolicy`（core）、`ModelLibrary.policy(): ModelPolicy?` 只读；
  `ModelLibrary.savePolicy(policy)` 在库锁内原子写（Manager 用）。默认实现返回空/`IO_ERROR`，
  保证旧 AAR 兼容。
- Manager：「模型列表」页每个模型增加「启用/停用」「默认版本」「镜像（逗号分隔）」，
  保存后写文件并打日志；`policy()` 在其它 App 侧可读。
- 一致性：写入带 `updatedAtMillis` 与 `updatedBy`，后写覆盖先写。

## 验收

| 编号 | 判据 |
| --- | --- |
| A51 | 注册两个库根（`ModelLibrary` / `ModelLibraryAlt`），切换后各自列出本库的包、不串；移除一个不影响另一个；撤掉一个根的授权后切换 → `AUTH_REQUIRED`，重新授权恢复 |
| A52 | Manager 写入 policy（停用 `smoke-tiny`、默认版本 2、镜像一条）；夹具调用 `policy()` 读到完全一致的内容；文件在库根、`rootEntries` 不把它当无关文件；删除 policy 后 `policy()` 返回 `null` |
| 回归 | A05（切库根）、A04（撤权隔离）、A25（诊断）、A48（Auto 语义）通过；`./gradlew check` 绿；公开 API 基线只增不改 |

## 风险

- 策略被误当成强制：文档必须写明「SDK 不拦截」。
- 多库切换时的授权丢失：UI 必须明确提示，不能显示空列表了事。
- policy 并发写：用库锁 + `updatedAtMillis` 后写覆盖，不做合并。
