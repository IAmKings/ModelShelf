# 检查

## 文档一致性

- 章节表逐条对照 PRD §2–§9，状态与证据路径对应；「部分/未做/未开始」均写具体缺口。
- 与代码事实核对：`TaskState` 十一态、`FilesFingerprint`、`CachePolicy.forModel`、`TransferService`、`CapabilityProbe`、
  `SharedLockRegistry`、`LegacySource`（sealed）、`ModelLibrary.cleanup/probes/details/progresses/cache/telemetry`。
- 验收数字核对：A01–A20 + A22–A38 共 37 条；完整回归 36/36（`/tmp/regress8.log`）；A38 后续单独通过。
- 外部输入：明确 1/5（第五项本机基线）、缺口 4/5，并列出四项内容。

## 链接

- `README.md`、`docs/ci_and_release.md`、`docs/prd_remaining_work.md` 指向新文档。
- `docs/prd_completion_v0.1.0-beta.6.md` 顶部加「已被取代」横幅，保留历史快照。

## 结论

文档可直接给业务方与审计使用；不涉及代码改动，无需重跑用例。
