# review：P2 HF 清单生成器

## 与契约一致性

| 契约 | 处理 |
| --- | --- |
| `sha256` 小写 64 位 | LFS 用 `lfs.oid`（HF 保证是 sha256）；非 LFS 流式计算后写入 |
| `contentId` 只含 path/size/sha256 | 生成器 `content_id()` 只取这三个字段，`urls` 不参与；`HfManifestParityTest` 对拍 |
| `files[].path` 相对路径 | 直接用 tree API 的仓库内相对路径（`onnx/model.onnx`），不做改写 |
| `url`/`urls` 语义 | 首选 HF 写 `url`，`urls = [HF, hf-mirror]`；`--no-mirror` 省略第二条 |
| `entry` 唯一命中 | 默认取体积最大的文件；显式 `--entry` 必须命中入选集合 |

## 关键取舍

1. **LFS 不下载**：`lfs.oid` 与 `lfs.size` 已给出，省一次 90–240MB 下载；代价是只对 LFS 文件成立。
2. **非 LFS 流式哈希**：`stream_sha256()` 边读边算，不落临时文件；代价是无法从中断处续算（小文件可接受）。
3. **`--offline` 是硬失败**：不猜、不填占位符，退出码 3 并在 stderr 给出两条出路。
4. **索引合并方案**：读旧 `models/index.json`、覆盖同 `modelId`、`sort_keys=True` 重写，保持与 `gen_models.py` 相同形状。
5. **不改 SDK**：多源下载是 beta.11 已有的，本任务只产出清单。

## 有意不做

- 不做 HF 动态解析（`hf` 字段），清单保持自包含、可离线端到端复现。
- 不处理 git-lfs pointer 文件（tree API 已解引用）。
- 不做鉴权集成测试（P3 的 `ModelSource.headers` 才是正式入口）。
- 不自动挑 `entry` 的引擎格式（用户显式传 `--entry` 更可控）。

## 风险

- 私有仓库需要 `HF_TOKEN`；脚本只从环境变量读，不写日志。
- HF tree API 分页依赖 `Link: rel="next"`，已在 `next_link()` 实现。
