# 评审：issue #1–#3

## 契约一致性

- `packageDigest` 输入未变（path/size/sha256），`url` 为可选字段，不参与摘要。
- 新增均为「只增不改」：`nativeFd/nativePath/nativeStream`、`openFile`、`ensure` 5 参重载、`CacheResult.Ready.file`。
- `nativePath()` 在不可重开时抛 `IO_ERROR`，不返回坏路径（不做静默降级）。

## 关键判断

- 拒绝 issue #1 的 `openNativePath()` 建议：SAF/FUSE 上重开 `/proc/self/fd` 被拒（EACCES），A41 有日志原文。
- 拒绝 issue #3 的「path 写 URL」形态：改为 `files[].url`，避免镜像差异影响内容标识。
- 进度用回调而不是 Flow：少一条契约面，调用方可自行包 Flow。

## 风险

- `nativeFd()` 每次新开描述符，长生命周期引擎需自行管理句柄，文档已写「句柄关闭即失效」。
- `url` 允许回环 http 仅为本地 mock；生产 https 由清单生成方保证。
