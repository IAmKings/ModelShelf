# PRD：在管理 App 展示 pathFor 的复制进度

## 目标

模型页新增「准备路径」：为当前选中的包调用 `ModelLibrary.pathFor`，把复制进度显示成
「复制中 120 MB / 150 MB」并配进度条；完成后显示「复制完成 / 已复用私有副本 / 共享路径可用 /
空间不足」四类结果之一。

## 非目标

- 不做取消按钮（复制是本地 IO，中断会留下半截缓存，交给 CachePolicy 的清理）。
- 不改 SDK 接口：`pathFor` 的 `onProgress` 已存在。

## 验收

| 编号 | 判据 |
| --- | --- |
| A60 | 清空管理 App 缓存后点「准备路径」：出现 `pathFor 开始`、`pathFor key=asr-streaming result=Copied`、`reused=false`；再点一次得到 `已复用私有副本`；界面进度条在复制期间不为 0 |
