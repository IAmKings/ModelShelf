# PRD：把 PRD 完成情况刷新到 beta.15

## 目标

1. `docs/prd_completion_v0.1.0-beta.13.md` → `beta.15`：补 beta.14/beta.15 的 A48–A56、HF 清单、镜像、鉴权头、零拷贝、稳定签名、MIT、接入就绪包。
2. 用例口径改 55 条（A01–A20、A22–A56）。
3. 写清 A21 跳号：从未定义，不回填。
4. 更新 README 与其它文档里的链接。

## 验收

- 文档里每个「完成」都能对上 `docs/acceptance/evidence/` 的用例目录。
- A21 说明明确写出「不存在、不回填、原因」。
- 全仓 grep 不到旧文件名；`./gradlew check` 不受影响（只改文档）。
