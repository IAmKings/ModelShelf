# PRD：HF/hf-mirror 下载渠道与全盘权限零拷贝（规划）

## 背景

接入方希望：
1. 能从 HuggingFace / hf-mirror 直接下载模型，再由 ModelShelf 统一管理；
2. 若接入方 App 已有全盘读写权限，就不要再把模型复制进私有目录，直接读共享目录里的实体。

## 目标

- 给出可执行方案：清单生成、镜像偏好、鉴权、零拷贝与回退，全部基于现有 `urls`/`policy`/`ModelHandle` 能力扩展，不推翻存储契约。
- 明确哪些是 SDK 责任、哪些必须由接入方承担（尤其是 `MANAGE_EXTERNAL_STORAGE`）。
- 拆出后续实现任务与验收编号，本轮不改代码。

## 非目标

- 不替接入方申请全盘权限，不在 SDK 清单里声明 `MANAGE_EXTERNAL_STORAGE`。
- 不实现 HF 动态解析（`hf` 字段）作为首版；静态 `urls` 优先。
- 不改 `contentId` 语义；`urls`/镜像都不参与摘要。

## 交付

- `docs/hf_mirror_and_all_files_plan.md`：实测数据、方案、阶段、验收草案、风险、待决问题。
- 后续实现任务拆分（P2–P5）。

## 验收（本轮）

- 文档包含 HF/hf-mirror 的可复现实测（resolve 307/302、ETag、`accept-ranges`、tree API `lfs.oid`）。
- 明确 hf-mirror 当前会 308 跳回 `huggingface.co`，不承诺「一定绕开上游」。
- 明确零拷贝的启用条件、路径映射规则、回退顺序与一致性检查策略。

## 已定决策（2026-12-03）

- 镜像**默认开启**，但排在清单地址之后，只在首选失败时使用；`--no-mirror` 可只生成一条。
- policy `mirrors` 覆盖默认关闭，需要「一律先走镜像」的接入方显式配置。

## 已定决策（2026-12-03）

- 镜像默认开启、仅失败回落；policy 覆盖默认关闭。
- 非 LFS 小文件允许在线算 sha256；`--offline` 时拒绝。
- 零拷贝默认关闭，显式开关启用。

## 子任务

- `feat-12-03-p2-hf`：HF 清单生成器与多源清单（A53）。
- `feat-12-03-p3`：镜像偏好与鉴权头接入下载（A54/A56）。
- `feat-12-03-p4`：全盘权限零拷贝读取（A55，默认关闭）。

## 风险

- Play 审核；路径映射只覆盖 `primary:`；HF token 泄漏；镜像非缓存导致体验差异。
