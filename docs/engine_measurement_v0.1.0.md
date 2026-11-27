# 真实引擎冷/热加载测量（§9.1 第五项）

测量日期 2026-11-28　设备 Xiaomi 23078PND5G（Android 14 / API 34 / arm64-v8a / 12GB RAM）
引擎 ONNX Runtime Android **1.29.0**（仅验收夹具依赖，不进 SDK 与中心 App）
模型 真实模型，非合成：

| modelId | 文件 | 字节 | 来源 |
| --- | --- | --- | --- |
| `vad-silero@1` | `silero_vad.onnx` | 1,807,522 | Sonlet `assets/vad/silero_vad.onnx` |
| `sensevoice@1` | `model.int8.onnx` | 239,233,841 | Sonlet `assets/sensevoice/model.int8.onnx` |

生成方式：`python3 scripts/gen_real_models.py`（复制 + 复算 SHA-256 + 写 manifest/index，不改源文件）。
测量代码：夹具 A 的「引擎测小模型 / 引擎测239MB」，证据见 `docs/acceptance/evidence/A37/`。

## 测法

- **冷**：本进程第一次 `createSession`（模型文件刚由 ensure 落盘，页缓存可能已被下载过程温热——见限制 3）。
- **热**：紧接着第二次 `createSession`。
- 三种取数方式：
  - `fd`：`openModel()` 拿 fd → `readBytes()` 读进内存 → `createSession(bytes)`；
  - `fd_stream`：fd 流式复制到私有文件 → `createSession(path)`（`fd` 撞堆上限时的合法替代）；
  - `cache`：`ModelLibrary.cache()` 的私有路径 → `createSession(path)`，第二次 `reused=true` 只付建 session 成本。

## 结果（单次测量，同一进程）

| 模型 | 方式 | 字节 | 复制/读取 | 冷合计 | 热合计 | 热/冷 |
| --- | --- | --- | --- | --- | --- | --- |
| vad-silero | `fd` | 1.8 MB | 5 ms | **36 ms** | **28 ms** | 0.78 |
| vad-silero | `cache` | 1.8 MB | 复用 | **26 ms** | **21 ms** | 0.81 |
| sensevoice | `fd` | 239 MB | — | **OutOfMemoryError** | — | — |
| sensevoice | `fd_stream` | 239 MB | 0 ms（已存在） | **1057 ms** | **961 ms** | 0.91 |
| sensevoice | `cache` | 239 MB | 复用 | **973 ms** | **955 ms** | 0.98 |

原始日志（A37）：

```
realEngine model=vad-silero mode=fd bytes=1807522 readMs=5 coldMs=36 hotMs=28 sessionColdMs=31 sessionHotMs=23
realEngine model=vad-silero mode=cache bytes=1807522 reused=true coldMs=26 hotMs=21
realEngine model=sensevoice mode=fd result=FAILED error=OutOfMemoryError:Failed to allocate a 239233856 byte allocation … growth limit 268435456
realEngine model=sensevoice mode=fd_stream bytes=239233841 copyMs=0 coldMs=1057 hotMs=961 sessionColdMs=1057 sessionHotMs=961
realEngine model=sensevoice mode=cache bytes=239233841 reused=true coldMs=973 hotMs=955
```

## 结论

1. **239 MB 模型不能按「fd 读进内存」加载**：256 MB 堆上限下直接 OOM，`fd` 方式在真机上不可用。
   只能流式落盘（`fd_stream`）或复用兼容缓存（`cache`）。
2. **兼容缓存在大模型上最划算**：`fd_stream` 每次都要把 239 MB 抄一遍私有目录，`cache` 命中后省掉这一步；
   建 session 本身约 1 s，这是引擎固定成本，缓存改变不了。
3. **小模型不需要缓存**：1.8 MB 的 `fd` 冷 36 ms、热 28 ms，与缓存路径（26/21 ms）在同一量级，
   多存一份 1.8 MB 换不到可感知收益。
4. **热/冷比在 0.78–0.98**：本次「冷」的页缓存已被下载预热，真实冷盘（drop_caches）未测（需 root）。

## 对默认值的建议（待业务方第五项预算确认后落地）

- 缓存默认**按体积开启**：`enabled = (模型字节 > 64 MB)`，或引擎只接受路径时开启。
- 上限沿用 `min(2 × 最大模型字节, 10% 可用空间)`，TTL 7 天；当前 239 MB 模型 → 上限约 478 MB。
- 小模型（< 8 MB）不复制；`fd` 直读即可。
- 诊断里继续分开报 `sharedBytes` 与 `cacheBytes`，便于观测真实命中率。

## 限制（写进 `docs/acceptance/README.md`）

1. 只测了 1 台设备（PRD 要求 2 台核心机型，第二台待业务方给机型）。
2. 只测了 2 个真实模型（1.8 MB 与 239 MB）；业务方两个真实模型到位后按同一套按钮复测。
3. 「冷」是进程内首次，不是磁盘冷；真要量盘冷需 `echo 3 > /proc/sys/vm/drop_caches`（需 root）。
4. 只测「建 session」，不含真实推理的算子耗时；推理耗时不属本项预算。
