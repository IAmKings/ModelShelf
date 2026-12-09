# 设计

- `SafeModelLibrary`：`listCache` + `listCachedAtMillis`（`@Volatile`），TTL 1200ms；`invalidateListCache()` 在 `ensure/import/delete/cleanup` 入口调用；`list()` 打 `MODELSDK list count/elapsedMs/cached`。
- `ManagerController.refreshModels(force=false)`：1s 去抖，日志「列表：…ms 内已刷新，跳过重复请求」；需要强刷时传 `force=true`。
- 语义红线：`query()` 的逐文件存在/大小/指纹检查不改，`verify()` 全量路径不改。
