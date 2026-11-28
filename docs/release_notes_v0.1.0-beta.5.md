> 已被 `v0.1.0-beta.6` 取代：缓存默认策略落地 + 夹具按钮布局修复。

# ModelShelf v0.1.0-beta.5

发布日期：2026-11-27　基线：`v0.1.0-beta.4`　规模：1 个 AAR + 4 个 APK

## 这一版改了什么

1. **路径型引擎的兼容缓存通路**（W2-15）：`ModelLibrary.cache(ref, CachePolicy(enabled = true, …))` 返回私有目录
   `model-cache/<digest>/payload/` 下的真实路径，可直接交给只认文件路径的引擎。默认关闭，一个字节都不写。
2. **缓存命中改为三重校验**：contentId 一致 + 未过 TTL（新增 `CachePolicy.isFresh`）+ 每个缓存文件大小与清单一致；
   任一不符就重建，不信任旧副本。
3. **诊断新增 `sharedBytes` / `cacheBytes`**（默认 0，只增不改），管理 App 导出 JSON 同步带上，缓存存在时多一条
   `CACHE_PRESENT` 说明。
4. **夹具新增「路径引擎读150MB」**：开缓存 → 拿路径 → 按路径读 1 MiB，日志带 `reused / copyMs / readMs`。
5. **验收**：新增 A36（路径引擎缓存）；A07 用例补「清 staging」前置，避免从断点续传导致服务端字节数偏低。

## 验收结论

- 全量回归 **34/34 通过**（A01–A20、A22–A36，debug 构建，`/tmp/regress5.log`）。
- release 上抽查：A02（`network=0`）、A22（同进程双句柄）、A34（前台服务退后台完成 461,373,440 字节）、A36 通过。
- A36 关键数：首次 `reused=false copyMs=332`、缓存 153,779 KiB；二次 `reused=true copyMs=111`；
  两次按路径读 1 MiB 摘要一致（`646509dc…`），共享目录前后均 `619,437,056` 字节、未被复制改动。
- `./gradlew check` 绿；公开 API 基线与 `docs/api/public_api.txt` 一致（140 行）。

## 产物

| 文件 | 字节 | SHA-256 |
| --- | --- | --- |
| `modelshelf-sdk-0.1.0-beta.5.aar` | 174029 | `a43caefb9dbd540b77ffcef76cfc6cb473a75156508df061c8cb0accf3b37980` |
| `modelshelf-manager-0.1.0-beta.5.apk` | 1711362 | `7f87f1137af276bfa476acafa2cd90aa9d1db2c38f27c5f90f076dcaeeb22850` |
| `modelshelf-fixture-alpha-0.1.0-beta.5.apk` | 1431957 | `16d075f4d9bbe2d3f578c446493d3653184838cbf927a45880ad0eed01d52a79` |
| `modelshelf-fixture-beta-0.1.0-beta.5.apk` | 1431961 | `a249d5737d2d10335a4ffe0a2370c55db8c318b1e897ed38d451fe00885dc6bf` |
| `modelshelf-fixture-gamma-0.1.0-beta.5.apk` | 1431957 | `e1fcbee9173e41f84c13426936190e296bc6659f9304e0812158fcdd2d37e811` |

三份 APK 的签名证书 SHA-256：

- Manager `6d80e5e4…`（`CN=ModelShelf Manager`）
- Fixture Alpha `0dcab51c…`、Beta `7c56155a…`、Gamma `4cd947a5…`

四份 APK 的 `versionCode=100`、`versionName=0.1.0-beta.5`。

## 复现

```bash
./gradlew check
python3 scripts/gen_models.py            # 生成 1.5GB 合成模型（已被 .gitignore）
python3 scripts/mock_server.py --models models --port 8080 \
    --log docs/acceptance/evidence/logs/server.jsonl &
adb reverse tcp:8080 tcp:8080
python3 scripts/acceptance/run_case.py --all
./gradlew :sdk:assembleRelease :app-manager:assembleRelease \
    :fixtures:alpha:assembleRelease :fixtures:beta:assembleRelease :fixtures:gamma:assembleRelease
```

## 已知限制（相对 beta.4 未变的部分见 `docs/acceptance/README.md`）

- 缓存默认关闭；A36 的数字来自合成模型，只能证明通路与复用有效。真实引擎（sherpa-onnx 等）的冷/热倍率还需按
  `docs/inputs_request_v0.1.0.md` 的测量表在真机上量，届时再定默认值与上限。
- release 构建不可 `run-as`，A35/A36 的文件系统断言在该构建上自动降级为 logcat 证据（已写入限制 14）。
- 云盘/虚拟提供方导入（W2-10）按产品决定搁置，本版不包含。

上一版：`v0.1.0-beta.4`（已被本版取代）。
