# 评审

- 契约只增不改：`urls` 可选、`TransferProgress` 两个带默认值字段；`contentId()` 明确排除地址。
- 安全：仍只允许 https（回环 http 例外），逐候选校验，非法候选不发起请求。
- 失败语义：全源失败时抛 `TRANSFER_FAILED`，不保留 staging/READY；message 可贴日志。
- 有意不做：跨源前缀复用、并行下载、源健康度打分。
