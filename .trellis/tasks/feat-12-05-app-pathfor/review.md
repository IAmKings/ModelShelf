# 评审：管理 App 的 pathFor 进度

## 变更面

`ManagerController.preparePath` + `ManagerUi.ModelsPage` 一行按钮与进度条。SDK 未改，公开 API 1648 行一致。

## 行为

- 未打开库 → 日志「路径：库未打开」，不崩。
- `Shared`：显示「共享路径可用（未复制）」。
- `Copied`：首次「复制完成 150.0 MiB」，再次「已复用私有副本」。
- `NeedsSpace`：显示所需/可用两个字节数，由用户决定是否去清空间。
- `Unavailable`：显示错误码。

## 测试

A60 覆盖首次复制、二次复用、结果文案；日志含 `reused/bytes/path/elapsedMs` 便于后续排障。

## 取舍

不做取消按钮：复制是本地 IO，中断会留下半截缓存；由 `CachePolicy` 的 TTL/LRU 兜底。
