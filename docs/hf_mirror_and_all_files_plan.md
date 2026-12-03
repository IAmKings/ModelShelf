# 调研与规划：HF/hf-mirror 渠道 + 全盘权限零拷贝

状态：调研稿（2026-12-03），**本轮不改代码**。任务：`feat-12-03-hf`。

## 1. 结论摘要

| 问题 | 结论 |
| --- | --- |
| 现在能接 HF 吗 | 清单 `files[].urls` 已支持任意 https 绝对地址（beta.11 多源），把 HF 的 `resolve` 地址填进去就能下载，不需要改 SDK |
| 还缺什么 | ① 从 HF 仓库自动生成我们格式的清单（含 sha256）；② 把「镜像偏好」从 policy 真正接到下载；③ gated/private 仓库的 Bearer 头 |
| hf-mirror 好用吗 | 实测**当前不是独立缓存源**：`hf-mirror.com` 对 `resolve` 路径返回 `308` 跳到 `huggingface.co`，再 `302` 到 CDN。可配置、但不保证绕开上游，不能当作「一定更快」承诺 |
| 全盘权限能零拷贝吗 | 能，但只对**自己被授予 `MANAGE_EXTERNAL_STORAGE`** 的接入方；SDK 只能探测，不能代替对方申请。SAF 目录在 primary 存储时可映射成 `/storage/emulated/0/...` 真实路径直接读 |
| 不建议 | 让 SDK 声明 `MANAGE_EXTERNAL_STORAGE` 替所有接入方要权限；Play 对它有严格的核心用途审查 |

## 2. 现状（代码事实）

- 清单模型：`core/Package.kt` 的 `ModelFile(path, size, sha256, url?, urls?)`，`contentId()` 只按 path/size/sha256 排序摘要。
- 多源：`FileSources.candidates()` 已实现「有序候选 + 校验（https 任意域，http 仅回环）」；`TransferEngine` 已实现逐源切换（4xx 立即切、5xx 退避、长度/摘要不符切源、全失败聚合）。
- policy：`core/ModelPolicy` 的 `ModelRule(mirrors)` 已有字段与读写 API（`savePolicy`/`policy()`），**但下载链路目前不消费 `mirrors`**。
- 取数：`ModelHandle` 提供 `nativeFd()` / `nativeStream()`；`nativePath()` 在 SAF/FUSE 上显式抛 `IO_ERROR`（`/proc/self/fd` 不可重开，EACCES）。
- 缓存：`ModelLibrary.cache()` 把包复制到 App 私有目录（按体积 >64MB 开启），这是「引擎只吃路径」时的兜底，也是当前唯一能拿到真实路径的办法。

## 3. 实测（2026-12-03，`curl -I`）

HF 小文件：

```
HEAD https://huggingface.co/openai-community/gpt2/resolve/main/config.json
→ 307 /api/resolve-cache/models/.../config.json?download=true&etag=%22<b>%22
→ 200，content-length 665，etag "10c66461…"（git blob sha1），accept-ranges: bytes
```

HF LFS 文件：

```
HEAD https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2/resolve/main/onnx/model.onnx
→ 302 https://us.aws.cdn.hf.co/xet-bridge-us/...（签名 URL）
→ 200，content-length 90405214，accept-ranges: bytes，x-linked-size: 90405214
```

hf-mirror：

```
HEAD https://hf-mirror.com/openai-community/gpt2/resolve/main/config.json
→ 308 https://huggingface.co/...   （不是缓存副本）
```

树 API：`GET /api/models/{repo}/tree/{rev}?recursive=1&expand=0`

- LFS 条目带 `lfs.oid`（**SHA-256**）与 `lfs.size` —— 正好等于我们需要的 `sha256`/`size`。
- 非 LFS 条目只有 git blob 的 `size` 与 `oid`（sha1），**没有 sha256**；这类文件（config/tokenizer，KB 级）必须在生成清单时下载一次算摘要。

## 4. 方案 A：HF / hf-mirror 作为下载渠道

### A1 清单生成器（必做，工具链）

新增 `scripts/gen_hf_manifest.py`：

```
python3 scripts/gen_hf_manifest.py \
  --repo sentence-transformers/all-MiniLM-L6-v2 \
  --revision main \
  --model-id minilm-l6 \
  --compat-version 1 \
  --include "onnx/*.onnx" --include "*.json" --include "*.txt" \
  --out models/minilm-l6/1
```

规则：

- LFS 文件：直接用 `lfs.oid` / `lfs.size`，不下载。
- 非 LFS 文件：下载一次算 sha256（可 `--skip-non-lfs` 跳过）。
- 每个文件写 `urls`：`https://huggingface.co/{repo}/resolve/{rev}/{path}` 与 `https://hf-mirror.com/{repo}/resolve/{rev}/{path}`（顺序可配）。
- 生成 `manifest.json` + 合并 `models/index.json`，`contentId` 与现有 Kotlin 实现一致（对拍一次）。

### A2 镜像偏好真正生效（必做，SDK 侧小改）

`ModelPolicy.models[modelId].mirrors: List<String>` 语义定为「镜像前缀表，按顺序优先」：

- `mirrors = ["https://hf-mirror.com"]` 时，对一个原本是 `https://huggingface.co/{repo}/resolve/...` 的 url，按 `mirror + 原路径` 生成候选，排在同域原地址之前（或之后，见开关）。
- 仍未命中的，走清单里自带的 `urls`。
- 这只影响下载地址，不改 `contentId`，所以不会触发重下。

需要新增：`FileSources` 增加 `prefixes` 拼接与去重；`TransferEngine` 在 `candidates()` 后按 policy 排序。工作量约 0.5–1 天。

### A3 鉴权（gated/private，按需）

`ModelSource` 增加 `headers: Map<String, String> = emptyMap()`（调用方传 `Authorization: Bearer hf_xxx`），`HttpSourceClient` 对所有请求带同一组头。**token 不进清单、不进 policy、不写日志**。

### A4 动态 HF 源（可选，不建议首版）

清单不写死 url，写 `"hf": {"repo": "...", "revision": "main"}`，`ensure` 时调 tree API 现解析。好处是换 revision 免重发清单；代价是清单不再自包含、离线不可用、多一次 API 依赖。建议**暂缓**，先把静态 `urls` 打通。

## 5. 方案 B：全盘权限下的零拷贝

### B1 探测（SDK 侧）

```kotlin
Environment.isExternalStorageManager()  // API 30+
```

为 true 时，SDK 才能尝试把 SAF 目录映射成真实路径；SDK **只探测、不申请**，权限由接入方自己声明与引导。

### B2 路径映射

`treeUri` 的 docId 形如 `primary:Documents/ModelLibrary`：

- `primary` → `Environment.getExternalStorageDirectory()`；
- 其余 volume（SD 卡/OTG）→ `StorageManager.getStorageVolumes()` 里按 UUID 找 `getDirectory()`；
- 拼接后做 canonical 前缀校验（必须在共享存储根下、不能是 `Android/data`），再 `File(path).canRead()` 实测。

成功则 `nativePath()` 返回真实路径，`openFile()`/`Handle` 直接用 `FileInputStream`；`cache()` 不再需要（引擎直接用路径）。

### B3 回退顺序（保持不变的部分）

```
全盘权限 + primary 路径可读 → 真实路径（零拷贝）
否则 → nativeFd() / nativeStream()（现有默认）
引擎只吃路径且没有全盘权限 → cache() 复制一份（现有兜底）
```

### B4 一致性

真实路径是共享存储里的普通文件，其他拥有全盘权限的 App 也能改。建议：

- 打开时默认只校验 `filesFingerprint`（size+mtime），不逐字节哈希；
- 提供 `verifyOnOpen=true` 走完整 sha256；
- `diagnose` 里报告「本次打开走的是真实路径 / fd / 缓存副本」三种来源。

### B5 风险

- Play 对 `MANAGE_EXTERNAL_STORAGE` 审核严格（仅文件管理/杀毒/备份等核心用途）；我们只把它作为**可选加速路径**，SDK 不声明权限。
- 路径映射依赖 `primary:` 这类 docId 约定；第三方 DocumentsProvider 无法映射，自动回退。
- 多用户/工作资料、SD 卡热插拔需要额外处理，首版只支持 primary。

## 6. 分阶段计划

| 阶段 | 内容 | 预估 | 验收 |
| --- | --- | --- | --- |
| P1 | 本调研 + 决策（本文件） | 0.5 天 | 文档通过 |
| P2 | HF 清单生成器 + `urls` 打通 | 2 天 | A53 |
| P3 | policy `mirrors` 接入下载 + `ModelSource.headers` | 1.5 天 | A54、A56 |
| P4 | 全盘权限零拷贝（探测/映射/回退/诊断来源） | 2–3 天 | A55 |
| P5 | 文档与 `beta.15` 发布 | 0.5 天 | 完成（2026-12-03） |

A53–A56 草案：

- **A53** `gen_hf_manifest.py` 对 LFS 模型生成清单，`ensure` 走 HF 地址下载，`sha256` 与 `lfs.oid` 一致；mock 服务端无关。
- **A54** policy 设 `mirrors = ["http://127.0.0.1:8080/mirror"]`（本机测试镜像）时，请求先到镜像；镜像 404 时回落到清单原址。
- **A55** 授予 `MANAGE_EXTERNAL_STORAGE` 后 `nativePath` 返回 `/storage/emulated/0/...`，`cache()` 目录为空也能加载；撤销后自动回落到 fd。
- **A56** `ModelSource.headers` 带 Bearer，对要求鉴权的 mock 端点成功；不带头时 `TRANSFER_FAILED`。

## 7. 默认策略（已定，2026-12-03）

**镜像默认开启，但只作「失败回落」的第二候选；首选永远是清单里的原始地址。**

- 生成清单时默认写两条：`[huggingface.co/...resolve...]` 第一、`[hf-mirror.com/...resolve...]` 第二；
  可用 `--no-mirror` 只生成一条。
- 正常运行只请求首选地址；首选 4xx/5xx/超时/长度或摘要不符时才轮到镜像，**不增加常态请求**。
- policy 的 `mirrors` 覆盖**默认关闭**：企业若明确要求「一律先走镜像」，在 policy 里写前缀，
  属于显式配置，不由 SDK 猜。
- 理由：hf-mirror 目前 308 跳回 HF，常态切过去没有收益；但等它恢复为真实缓存源时，
  已在清单里的第二候选可以立即生效，不需要重新发布模型。
- 一键关闭：`--no-mirror`；运行期关掉镜像候选由 policy 的显式配置决定。

## 8. 待决问题

1. ~~清单里默认几条镜像？~~ 已定：HF 首选 + hf-mirror 失败回落（见 §7）。
2. 非 LFS 文件是否允许生成清单时联网算摘要（推荐允许，加 `--offline` 则拒绝）。
3. 全盘权限零拷贝是否要在 `beta.15` 前后作为默认路径？建议**默认关闭**，接入方显式 `StorageSelection`/开关后启用。
4. 是否需要「HF 仓库直连、不预生成清单」的动态模式？建议留到 P3 之后再评估。
