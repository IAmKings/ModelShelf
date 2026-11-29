# 检查：A41–A44 与门禁

| 项 | 结果 |
| --- | --- |
| A41 原生句柄 | 通过：`fdRead1=65536 fdRead2=65536 pathReopen=false`，`nativePath()` 抛 `IO_ERROR`（EACCES） |
| A42 按文件打开 | 通过：`openFile(ref,"tokens.txt")` 读到 4096 字节 |
| A43 外链权重 | 通过：绝对 URL 下载 Ready，服务端有 200，无 404 |
| A44 负向 http | 通过：公网 `http` → `TRANSFER_FAILED` 且含「url 不合法」 |
| `./gradlew check` | EXIT=0 |
| 公开 API 基线 | 1487 行（`:sdk` AAR + `:core` jar），「与基线完全一致」 |
| Issue 回帖 | #1/#2/#3 均已评论并关闭 |

已知限制：`nativePath()` 在 SAF/FUSE 不可用（限制 21）；回环 http 仅用于本机 mock。
