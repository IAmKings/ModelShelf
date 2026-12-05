# 已被 beta.19 取代（历史文档）

# ModelShelf v0.1.0-beta.18（内测）

发布日期：2026-12-05 · 上一版：`v0.1.0-beta.17`

## 这次没有改用户可见行为

beta.18 是一次**验收补强版**：把三条「代码里存在、真机没证据」的故障路径补成了可复现的真机证据。
产品行为与 beta.17 完全一致，SDK 公开 API 仍是 1648 行、没有任何增删。

## 改了什么

- 新增测试用故障注入点 `com.modelshelf.sdk.internal.Faults`（`internal` 包，不参与 API 基线，
  业务 App 无法引用）：
  - `spaceShortfallBytes`：让「可用空间」读数变小，用来稳定复现磁盘不足；
  - `failNextDeletion`：让下一次删除在写出 `delete.pending` 之后失败一次。
- 接入三处边界：`TransferEngine` 的空间检查、`pathFor` 的空间判断、`finishDeletion` 的第一步。
  默认值下行为与 beta.17 逐字节一致。

## 补上的证据

| 编号 | 现在能证明 |
| --- | --- |
| A10 | 空间不足 → `ensure` 返回 `INSUFFICIENT_SPACE`，不留下 `ready.json`；解除后同一命令完成 |
| A13 | 删除中途失败 → `Failed code=CLEANUP_PENDING`，`delete.pending` 留在盘上；`cleanup()` 一次收敛并删净 |
| A59 | `pathFor` 在 `available=0` 时返回 `NeedsSpace(required, available)`，不写副本 |

## 顺带修掉的测试脚本缺陷

- `scripts/acceptance/ui.py` 原先在长页面里只会向下翻，位于上方的按钮（删包后再点下载）永远等不到；
  现在先回顶部、再单向向下扫。
- A13 的断言原来按 `result=CLEANUP_PENDING` 查找，夹具实际输出是 `result=Failed code=CLEANUP_PENDING`。

## 产物

| 文件 | 大小 | SHA-256（CI） |
| --- | --- | --- |
| `modelshelf-manager-0.1.0-beta.18.apk` | 1.9 MB | 待 CI 发布后回填 |
| `modelshelf-sdk-0.1.0-beta.18.aar` | 192 KB | 待 CI 发布后回填 |
| `modelshelf-core-0.1.0-beta.18.jar` | 202 KB | 待 CI 发布后回填 |

`SHA256SUMS` 随附。夹具 APK 不随 Release 分发。

## 升级

beta.14 起签名已稳定，可直接覆盖安装；beta.13 及更早需先卸载管理 App（共享目录里的模型不受影响）。
