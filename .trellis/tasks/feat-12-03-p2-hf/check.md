# check：P2 HF 清单生成器与多源清单

## 门禁

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | BUILD SUCCESSFUL（254 tasks） |
| 公开 API 基线 | `公开 API 与基线完全一致`（脚本带 `--core-jar`） |
| 新增单测 | `HfManifestParityTest` 3/3 绿 |

## A53（host）

证据：`docs/acceptance/evidence/A53/`（README + 两份生成的 manifest）。

- `minilm-l6` 的 `onnx/model.onnx`：LFS，`lfs.oid` = `6fd5d72f…46452`，size 90,405,214，未下载 90MB；
  Python 算得 contentId `7ebc9ed4…82167`，Kotlin 复算一致。
- `gpt2` 的 `config.json`：非 LFS，下载一次算得 `0daed774…bb7b4`，contentId `ff56039d…1ba4`，Kotlin 一致。
- `--offline` 遇到非 LFS 文件退出码 3，错误信息给出两条出路。
- `urls` 不改变 digest（单测第三条）。

## A53b

`--offline` 行为已在 A53 第 3 步覆盖。

## 已知限制

- 非 LFS 文件需要联网读一次；大仓库请用 `--include` 收窄。
- 只处理 `type=file`，不展开 git-lfs pointer 文件（tree API 已给 `lfs` 字段）。
- 未对 HF 私有仓库做集成测试（只验证了请求头形状）。
