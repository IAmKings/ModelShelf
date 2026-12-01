# 设计：真实引擎冷/热倍率测量

## 做法

- `scripts/gen_real_models.py`：把 Sonlet 仓库里的真实 ONNX 复制进 `models/<id>/<ver>/`，复算 SHA-256，
  写 manifest 与 index（与 `gen_models.py` 合并，顺序：先合成后真实）。
- `:testing` 增加 `com.microsoft.onnxruntime:onnxruntime-android:1.29.0`（仅夹具，不进 SDK/中心 App）。
- 夹具新增两个按钮：「引擎测小模型」「引擎测239MB」，走 `measureRealEngine(modelKey)`：
  1. `ensure` 模型到位；
  2. `fd`：`openModel()` → `readBytes()` → `createSession(bytes)`，冷/热各一次；
  3. 若 `fd` 抛 `OutOfMemoryError`，自动降级 `fd_stream`：fd 流式复制到私有文件 → `createSession(path)`；
  4. `cache`：`lib.cache(ref, CachePolicy(enabled=true, maxBytes=1GiB))` → 私有路径 → `createSession(path)`。
- 日志统一格式 `realEngine model=… mode=fd|fd_stream|cache … coldMs=… hotMs=…`，供 A37 断言与证据提取。

## 取舍

- 只测建 session：加载成本的主体是读文件 + 图初始化，推理耗时属另一个预算项。
- 内存直读失败是**结论**而非缺陷：256MB 堆下 239MB 模型必须流式落盘或缓存。
- 单设备/单次测量，测量噪声用同一进程连续两次对照；第二台机型待业务方提供。
