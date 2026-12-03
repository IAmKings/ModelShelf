# A53（host）HF 清单生成与 contentId 对拍

执行命令：

```bash
# 1) LFS 文件：不下载，直接用 lfs.oid
python3 scripts/gen_hf_manifest.py \
  --repo sentence-transformers/all-MiniLM-L6-v2 --revision main \
  --model-id minilm-l6-test --compat-version 1 --include "onnx/model.onnx" \
  --engine-name onnxruntime --engine-version 1.29.0 --engine-abi arm64-v8a \
  --out /tmp/hf-test/minilm-l6/1 --index /tmp/hf-test/index.json

# 2) 非 LFS 文件：下载一次算 sha256
python3 scripts/gen_hf_manifest.py \
  --repo openai-community/gpt2 --revision main \
  --model-id gpt2-test --compat-version 1 --include "config.json" \
  --out /tmp/hf-test/gpt2/1 --index /tmp/hf-test/index.json

# 3) --offline 对非 LFS 必须失败
python3 scripts/gen_hf_manifest.py --repo openai-community/gpt2 \
  --model-id x --include "config.json" --offline \
  --out /tmp/hf-test/x/1 --index /tmp/hf-test/index.json
echo $?   # 3

# 4) Kotlin 侧复算 contentId
./gradlew :core:test --tests "com.modelshelf.core.HfManifestParityTest"
```

结果：

| 样本 | size | sha256 | contentId |
| --- | --- | --- | --- |
| `minilm-l6` `onnx/model.onnx`（LFS） | 90,405,214 | `6fd5d72f…46452` | `7ebc9ed4ab9e0a169bde9b15c330740a2c3dadc424195b8162f9a50ba9582167` |
| `gpt2` `config.json`（非 LFS） | 665 | `0daed774…bb7b4` | `ff56039d15c486e5cccbfe845524e10e601b67ef9d30abaf7bdcd7cfa1e41ba4` |

- LFS 分支没有下载 90MB（命令 < 1s 完成）。
- `--offline` 退出码 3。
- Kotlin `HfManifestParityTest` 三个用例绿：两个真实值 + `urls` 不改变 digest。
- `./gradlew check` BUILD SUCCESSFUL（254 tasks）。
- 公开 API 基线「完全一致」。
