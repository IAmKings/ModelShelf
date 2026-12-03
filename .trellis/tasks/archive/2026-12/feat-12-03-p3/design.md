# 设计：镜像排序与鉴权头

## 目标

清单里的 `url`/`urls` 是**单文件的候选地址**；缺的是「统一镜像前缀」和「请求头」。两件事都不改
内容标识：`path/size/sha256` 仍是摘要输入（`HfManifestParityTest` 与 `PackageContentIdTest` 都锁了）。

## 决策

1. **镜像用 policy 表达，不写进清单**：`ModelRule.mirrors` + `ModelRule.preferMirror`，由中心 App
   写入库根 `models.policy.json`，SDK 在 `ensure` 时读取；缺省是「镜像追加在原址之后」。
   - 理由：镜像属于部署环境，换镜像不该让包 digest 变化，也不该要求重新生成清单。
   - 清单自带 `urls` 的顺序仍然优先，policy 只在其上叠加。
2. **镜像展开规则**：`mirror + 原地址的 rawPath + (?query)`；非法镜像（非 https、非回环 http、
   带 userinfo/fragment/控制字符）保留为 `Rejected`，不吞掉原址。
3. **鉴权头只走 `ModelSource.headers`**：不写清单、不进日志、不落盘。`HttpSourceClient` 三条路径
   （fetchText/openStream/open）统一带上。
4. **切源语义**：4xx（429 除外）立即切源，5xx/超时退避后切源，长度或摘要不符丢弃该源；全失败聚合
   成一条 `TRANSFER_FAILED`，message 里逐源给原因。切源前 `createFile` 清空目标文件，避免跨源拼接。
5. **SAF 外部删除的容错**：提供方在目录被 `rm -rf` 后会让 `isChildDocument` 抛
   `IllegalArgumentException: Missing file for ...`；`SafPathStore` 统一把这类查询异常当「不存在」。

## 接口变化（只增不改）

- `ModelRule`：新增 `preferMirror: Boolean = false`。
- `ModelSource`：新增 `headers: Map<String, String> = emptyMap()`。
- `FileSources.candidates(...)`：新增 `mirrors`、`preferMirror` 两个带默认值参数。
- 其余行为变化都在实现内部，公开 API 基线由脚本复验。

## 验证

- 单测：镜像顺序、`preferMirror` 提前、非法镜像保留、重复去重、`urls` 不改 digest。
- 真机：A54（镜像优先 / 404 回落）、A56（Bearer 成功 / 不带 401），mock 增加 `/mirror/` 与 `/__auth`。
- 回归：A43（单 `url`）、A44（非法 URL）、A09（坏 206）、A23（暂停续传）由本轮脚本覆盖。
