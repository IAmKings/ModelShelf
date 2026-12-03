# PRD：P2 HF 清单生成器与多源清单

## 背景

`files[].urls` 已支持任意 https 绝对地址，但没有任何工具把 HF 仓库变成我们的清单格式。
本阶段只做「生成 + 校验」，不改 SDK 下载逻辑。

## 目标

新增 `scripts/gen_hf_manifest.py`，从 HF 仓库生成 `manifest.json` 并合并 `models/index.json`：

- LFS 文件：直接用 tree API 的 `lfs.oid`（SHA-256）与 `lfs.size`，**不下载**；
- 非 LFS 文件：默认下载一次算 sha256；`--offline` 时拒绝，`--skip-non-lfs` 时跳过；
- 每文件写 `url`（首选）与 `urls`（首选 + hf-mirror 回落）；`--no-mirror` 只写一条；
- 支持 `--include/--exclude` 过滤、`--revision`、`--model-id`、`--compat-version`、`--entry`、`--engine-name/--engine-version/--engine-abis`；
- 生成的 `contentId` 与 Kotlin `PackageContentId` 完全一致（同一个规范化算法）。

## 非目标

- 不改 `TransferEngine`/`FileSources`（多源已支持）。
- 不做 HF 动态解析（`hf` 字段），不做鉴权头（P3）。

## 验收

- **A53（host）**：对 `sentence-transformers/all-MiniLM-L6-v2` 的 `onnx/model.onnx` 生成清单，`lfs.oid == sha256`、`size` 一致；`contentId` 与本地 Kotlin 重算一致（用一个 JVM 测试读生成文件复算）。
- **A53b（可选）**：`--offline` 遇到非 LFS 文件时非零退出并给出可读错误。
- 生成的文件能被现有 mock 服务端托管（路径映射 `/models/<dir>/<path>`）。

## 风险

- 非 LFS 小文件需要联网读一次，仓库大时慢；用 `--include` 收窄。
- HF tree API 分页依赖 `Link: rel="next"`，要处理 cursor。
