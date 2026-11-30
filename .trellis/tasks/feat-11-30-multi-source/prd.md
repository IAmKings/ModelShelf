# PRD：清单文件支持有序多源与自动切换（issue #4）

## 来源与诉求

Sonlet 反馈：`files[].url` 只能给一个地址，上游 `huggingface.co` 在国内不可达、`hf-mirror.com` 可用。
只剩单源意味着镜像抖动就让所有用户装不上模型。要求每个文件给**有序多源**，按顺序尝试并在下列情况切换：
连接失败/超时/DNS、HTTP 非 2xx、下载完成但 sha256 不符、Content-Length 与 size 明显不符；
全部失败报 `TRANSFER_FAILED` 且保留每源原因。`urls` 不改变 `packageDigest`。

## 契约

```json
{ "path": "model.int8.onnx", "size": 239233841, "sha256": "c71f0ce0…",
  "urls": ["https://github.com/…/model.int8.onnx", "https://hf-mirror.com/…/model.int8.onnx"] }
```

- `url` 保留，等价单元素；两者同时存在以 `urls` 为准；都不给则用「清单目录 + path」。
- `path` / `size` / `sha256` 仍是 `contentId()` 唯一输入；`urls` 不参与摘要。
- 非法 URL（非 https、非回环 http、带 userinfo/fragment）保留为候选里的 Rejected，在全部失败时列出原因。

## 行为

- 逐源尝试；4xx/429 立即切源（不重试），5xx/网络错误按 `RetryPolicy` 退避，用尽后切源。
- 切源丢弃上一源的分片（不同源字节不能假设前缀一致），进度通过 `TransferProgress.sourceIndex/sourceCount` 暴露。
- 全失败：`TRANSFER_FAILED`，message 形如
  `文件 x 的所有源都失败：\n  - 源 1/2 <url>：下载失败：HTTP 404 …\n  - 源 2/2 …`；staging 被清除，不产生 READY。

## 验收

A45 主源 404 → 备用源成功；A46 主源同长度篡改 → 摘要不符切源成功；A47 两源都 404 → 失败且 message 含两源原因、无 READY；
A48 单元测试：加 `urls` 前后 `contentId()` 相同；回归 A43/A44/A09 与 `./gradlew check`、API 基线一致。

## 非目标

- 不做源之间的「前缀复用」：切源一律从头下（`url` 与 `urls` 之间也不复用）。
- 不做并行多源下载、带宽调度。
