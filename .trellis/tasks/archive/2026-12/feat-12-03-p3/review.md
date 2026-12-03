# 评审：镜像排序与鉴权头

## 契约一致性

- `ModelRule`/`ModelSource`/`FileSources.candidates` 都是**尾插默认参数**，旧调用二进制兼容；
  `verify_public_api.py` 只新增、未改签名（基线 1497 → 1503，增量 6 行）。
- `headers` 不进 `PackageManifest.toJson()`，`contentId()` 只读 path/size/sha256；单测
  `多源地址不参与内容标识` 与 `HfManifestParityTest` 双重锁定。
- 镜像策略是「事实」不是开关：`enabled=false` 不会让 `ensure` 拒绝，符合 beta.13 的契约说明。

## 实现检查

- 切源循环复用原有的「单文件多候选」逻辑：`FileSources.candidates` 只负责生成顺序，重试/退避/
  清空/校验仍由 `TransferEngine` 一处实现，没有第二套下载路径。
- `4xx 立即切源` 同时修掉了「4xx 被当瞬时故障退避 31s」的超时问题（A45/A47）。
- `SafPathStore.queryOrNull` 仅吞 `IllegalArgumentException`/`FileNotFoundException`；
  `SecurityException` 仍然上抛成 `AUTH_REQUIRED`，避免把「授权被撤」伪装成「目录不存在」。

## 有意不做

- 不做「镜像健康检查缓存」：每次 ensure 按顺序试，失败自然落到下一个；健康检查会成为新的状态源。
- 不做「镜像并发下载」：并发会把单一写者与断点续传的复杂度放大，收益有限。
- 不把镜像写进清单：部署环境变化不应改变内容标识。
