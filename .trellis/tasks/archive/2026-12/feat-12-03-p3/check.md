# 检查：镜像排序与鉴权头

## 门禁

- `./gradlew check :core:jar :sdk:assembleRelease`：BUILD SUCCESSFUL。
- `python3 scripts/verify_public_api.py --aar … --core-jar …`：`公开 API 与基线完全一致`（1503 行）。
- `:core:test`：`FileSourcesTest` 17 例全绿（新增 4 例镜像用例）。

## 真机验收

| 用例 | 结果 | 关键证据 |
| --- | --- | --- |
| A53 | 通过 | HF tree API → 清单；`7ebc9ed4…`、`ff56039d…` 与 Kotlin 对拍一致 |
| A54 | 通过 | 镜像优先：两条 `"mirror": true` 的 200；404 回落：两条 `/missing/` 404 + 原址 200，最终 `Ready` |
| A56 | 通过 | 带 Bearer `Ready bytes=66048`；不带 `TRANSFER_FAILED … HTTP 401`，服务端 `kind=auth` |

## 回归

- A43（单 `url`）、A44（非法 URL 不可重试）、A09（坏 206 → `TRANSFER_FAILED`）、A23（暂停续传）
  在本轮构建上复跑通过。

## 已知限制

- 镜像是 mock 的 `/mirror/` 前缀，真实 hf-mirror 域名禁止自动化依赖（它会 308 回 HF）。
- A56 的「不带头」用常量 v2 ref 触发，绕开需要鉴权的 `index.json`。
