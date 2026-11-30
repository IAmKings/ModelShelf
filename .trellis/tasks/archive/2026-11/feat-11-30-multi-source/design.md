# 设计：多源候选与切换

## 数据结构

- `ModelFile(path, size, sha256, url: String?, urls: List<String>)`；`toJson()` 只序列化存在的字段。
- `FileSources.candidates(manifestUrl, path, urls, legacyUrl): List<Resolution>`：
  去重保序；相对地址按清单目录拼绝对地址；每个候选校验后保留 `Ok(url)` / `Rejected(url, reason)`。
- `PackageContentId.of()` 显式只取 path/size/sha256 构造规范 JSON，不再复用 `ModelFile.toJson()`。

## 下载循环

外层按候选遍历，内层保留原「单文件多尝试」逻辑：
- 4xx（除 429）错误在 HttpSourceClient 标为非可重试 → 内层立即结束、记原因、切下一个候选；
- 5xx/429/网络错误按退避重试，用尽后切候选；
- 每次切候选 `createFile` 清空目标、`currentFileBytes=0`、`etag=null`，避免跨源拼接；
- 长度校验用 `Content-Range/Content-Length` 的 total，与清单 `size` 不符直接判该源失败；
- 完整下载后算 sha256，不符则记原因、清文件、切候选；
- 全部候选失败：`discardStaging()` 后抛 `TRANSFER_FAILED`，message 聚合 `源 i/n url：原因`。

## 兼容

`url` 语义不变；旧清单无需修改。`TransferProgress` 新增字段有默认值，旧调用方不受影响。

## 取舍

- 不做跨源续传复用：镜像内容一致性无法在下载前证明，宁可重下。
- 429 视为可重试（限流），4xx 其他立即切源（地址错/无权限重试无意义）。
