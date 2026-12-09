# 列表刷新性能

## 现场（Redmi K60 Ultra / HyperOS，共享目录 6 个包）

| 场景 | 之前 | 现在 |
| --- | --- | --- |
| 打开管理 App（诊断 + 列表） | 两次全量扫描，各 ≈680ms | 一次扫描 682ms，第二次命中缓存 0ms |
| 1s 内重复触发刷新 | 每次都扫 | 短路（`列表：…ms 内已刷新，跳过重复请求`） |

`MODELSDK` 日志：`list count=6 elapsedMs=682 cached=false` → `elapsedMs=0 cached=true`。

## 做了什么

1. `SafeModelLibrary` 增加 1.2s 的内存列表缓存：`list()` 命中时直接返回并打 `cached=true`；`ensure/import/delete/cleanup` 入口 `invalidateListCache()`，写操作后不会读到旧状态。
2. 管理 App `refreshModels()` 加 1s 去抖：同一窗口内重复触发直接跳过。
3. `list()` 增加 `elapsedMs/cached` 计时日志，便于后续回归对比。

## 没做什么（以及为什么）

- **没有跳过逐文件 stat**：`ready.json` 的 `filesFingerprint` 校验本身也要 stat，跳过就等于把 W1-05 的「外部改动查询期降级」取消；`verify()` 全量路径保持不动。
- **没有并行 SAF 查询**：`DocumentsProvider` 的 binder 调用并行收益不确定，先不动。

## 冷启动仍慢的原因

单次冷扫描 682ms / 6 个包 ≈ 40 次 `ContentResolver` 调用（列目录、读 manifest、读 ready、逐文件 stat），每次 10–20ms，这是 SAF + FUSE 的固有成本；后续若要再降，需要把「展示用轻量状态」与「校验用完整状态」拆开，那会改变 A18/W1-05 的语义，需单独立项。
