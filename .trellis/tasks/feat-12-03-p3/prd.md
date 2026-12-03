# PRD：P3 镜像偏好与鉴权头接入下载

## 背景

policy 里已有 `ModelRule.mirrors`，但下载链路不消费；gated 仓库也无法带 Bearer。

## 目标

1. `mirrors` 生效：policy 的镜像前缀参与候选排序（`mirror + 原路径`），默认排在清单地址**之后**（失败回落）；显式配置 `preferMirror=true` 时排在之前。
2. `ModelSource` 增 `headers: Map<String,String> = emptyMap()`，`HttpSourceClient` 对清单与文件请求都带上；**token 不进清单/policy/日志**。
3. 诊断里记录本次实际使用的源序号与是否带鉴权（只说「有/无」，不打印值）。

## 非目标

- 不改 `contentId`；不改多源切源规则（4xx 立即切、5xx 退避）。
- 不做 OAuth / token 刷新。

## 验收

- **A54**：policy 设 `mirrors=["http://127.0.0.1:8080/mirror"]`，镜像有文件时先走镜像（`preferMirror` 场景）；镜像 404 时回落清单原址并成功。
- **A56**：mock 端要求 `Authorization: Bearer test-token`，带 header 成功、不带时 `TRANSFER_FAILED` 且 message 含 401。
- 回归：A45/A46/A47（多源）通过。

## 风险

- 镜像前缀拼接不能重复路径；需要 URL 解析而不是字符串拼接。
- header 可能被重定向带到 CDN（预期），但不得写入日志。
