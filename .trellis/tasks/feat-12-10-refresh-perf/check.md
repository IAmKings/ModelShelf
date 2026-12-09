# 检查

| 项 | 结果 |
| --- | --- |
| 冷扫描 | `list count=6 elapsedMs=682 cached=false` |
| 复用 | 同一次打开内 `elapsedMs=0 cached=true` |
| 去抖 | 1s 内重复刷新打「跳过重复请求」 |
| `./gradlew check` | 绿 |
| 公开 API 基线 | 不变（仅内部类改动） |
