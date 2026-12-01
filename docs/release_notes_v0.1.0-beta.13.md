# v0.1.0-beta.13 发布说明

发布日期：2026-12-01

## 本次变化

- **多库注册表（管理 App）**：记住多个共享目录（`treeUri` 不落日志、只显示不透明标识），
  可切换、移除；移除条目不会撤销授权、不会删目录。
- **共享模型策略（SDK + 管理 App）**：库根可选文件 `models.policy.json`，记录每个模型的
  `enabled`、`defaultCompatVersion`、`mirrors`。`ModelLibrary.policy()` 读、
  `savePolicy()` 在库锁内原子写并记录 `updatedBy`；**SDK 不据此拒绝下载**，策略是事实不是开关。
- **磁盘占用边界写进文档**：共享省的是重复下载，不是重复占用；要文件路径的引擎必须复制到
  自己的沙箱（`cache()`）或走 `nativeStream()`。
- **管理 App 提示**：未授权时明确「不会重新下载」并显示本 App 持久授权项数；空列表区分
  「库未打开」与「目录里没有模型」。

## 验收

| 用例 | 结论 |
| --- | --- |
| A49 | 共享实体零网络复用；沙箱复制 87 KiB；卸载只删自己那份；重装零网络重复制 |
| A50 | 撤权后 `AUTH_REQUIRED`、页面提示可操作；重新绑定后模型仍在 |
| A51 | 两个库根各自列模型；移除 Alt 后 `remaining=1`、目录保留 |
| A52 | 策略跨 App 读到同一份；删除后 `exists=false`；策略文件不算无关文件 |

完整回归 36/36 保留在 beta.10 记录；本轮新增用例与既有 A02/A03/A04/A12/A15 回归通过，
`./gradlew check` 绿，公开 API 基线 1541 行一致。

## 产物

| 文件 | 大小 |
| --- | --- |
| `modelshelf-core-0.1.0-beta.13.jar` | 208,958 |
| `modelshelf-manager-0.1.0-beta.13.apk` | 2,027,491 |
| `modelshelf-sdk-0.1.0-beta.13.aar` | 185,730 |
| `SHA256SUMS` | 302B |

本地哈希（CI 会重新签名，资产以 Release 为准）：

```
5fe077b2…  modelshelf-core-0.1.0-beta.13.jar     （CI 构建）
0c105063…  modelshelf-manager-0.1.0-beta.13.apk （CI 重签）
3abb6a67…  modelshelf-sdk-0.1.0-beta.13.aar
```

## 兼容性

- `Auto` 无持久授权仍返回 `AUTH_REQUIRED`（beta.12 起的破坏性变更），旧调用方需显式
  `StorageSelection.AppPrivate`。
- `ModelPolicy` 是新增类型，`policy()`/`savePolicy()` 有默认实现，不实现也不影响编译。

## 已知限制

- 策略的镜像与默认版本非空路径只在单测覆盖，真机只验了 `enabled=false`。
- 多库注册表是管理 App 本地状态，不跨设备同步。
