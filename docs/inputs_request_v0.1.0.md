# §9.1 开工输入清单与兼容缓存测量方案（v0.1.0）

> 用途：把 PRD §9.1 的五项待补输入收敛成可填写的表，供接入负责人、模型负责人、发布负责人、产品分别补齐。
> 状态：待填写。填完请把本文件放回仓库（或直接把表格内容贴回对话），我们按「最小可开工子集」先动。
> 关联：[PRD v1.0](Android_Shared_Model_Library_PRD_v1.0.md) · [完成情况](prd_completion_v0.1.0-beta.20.md) · [beta.3 发布说明](release_notes_v0.1.0-beta.3.md)

## 0. 阅读顺序

| 角色 | 需要填的章节 |
| --- | --- |
| 接入负责人 | 第 1 节（包与版本） |
| 模型/算法负责人 | 第 2 节（真实模型） |
| 发布/后端负责人 | 第 3 节（下载端点） |
| 产品 | 第 4 节（品牌与网络策略）、第 5 节里「预算确认」 |
| 我们（SDK） | 第 5 节测量执行与判定 |

## 1. 输入一：包与版本

| 字段 | 说明 | 业务 App 1 | 业务 App 2 | 业务 App 3 | 业务 App 4 |
| --- | --- | --- | --- | --- | --- |
| `applicationId` | 正式包名 | | | | |
| `minSdk` | 最低支持 API（我们编译下限 26） | | | | |
| `targetSdk` | 影响存储与明文策略 | | | | |
| 签名 SHA-256 | 四者必须互不相同（A20 用） | | | | |
| 核心机型 | 至少 2 台 + Android 版本 | | | | |
| 是否已上架 | 灰度还是全量 | | | | |

另需：

| 字段 | 填法 |
| --- | --- |
| 中心 App 包名 | 现临时用 `com.modelshelf.manager`，是否改成你们的命名空间： |
| 中心 App 签名 | 与四个业务 App 是否必须不同（我们默认不同）： |

签名指纹取法：

```bash
~/Library/Android/sdk/build-tools/36.0.0/apksigner verify --print-certs <apk> | grep SHA-256
```

## 2. 输入二：真实模型（先给两个）

| 字段 | 模型 A | 模型 B |
| --- | --- | --- |
| `modelId`（稳定，不随版本变） | | |
| `compatVersion`（内容变才 +1） | | |
| `entry`（引擎真正加载的文件） | | |
| 引擎名 / 版本 | | |
| 必需 ABI | | |
| 总字节数 | | |
| 文件数 | | |
| 是否可原地读 FD（已知/待测） | | |
| 测试样本（输入 → 期望输出） | | |
| 存量位置（assets/私有目录/网络） | | |
| 是否已有线上版本在跑 | | |

文件清单按这个格式给（每个文件一行）：

```text
path,size,sha256
encoder.onnx,104857600,3f2a...
tokens.txt,4096,9c1b...
```

要求：路径相对、不含 `..`、SHA-256 小写 64 位；内容标识由我们按 RFC 8785 规范化后重算，会和你们给的对一遍。

## 3. 输入三：下载端点

| 字段 | 填法 | 备注 |
| --- | --- | --- |
| 清单 URL 模板 | `https://…/models/{modelId}/{ver}/manifest.json` | 文件地址 = 清单目录 + 相对路径 |
| 文件 URL 规则 | 同目录相对路径 / 独立 CDN 前缀 | 后者需要改 SDK |
| 鉴权 | 公开 / 自定义头 / 签名 URL | 自定义头需要改 SDK，属排期项 |
| Range | 支持 206 + `Content-Range` | 续传前提 |
| `If-Range` | 支持强 ETag | 断点有效性前提 |
| 强 ETag 规则 | 内容变则必须变 | |
| 416 支持 | 建议支持 `bytes */total` | 检查点自愈 |
| 重定向 | 是否 302/307 | 我们跟随 GET 重定向 |
| 测试 base / 生产 base | | |
| 证书 | 是否系统信任 | 自签需另议 |
| 限速 / 并发 / 配额 | | |
| 分片 | 是否支持多段 Range | 多连接下载是后续优化 |

自检四条（复制可跑）：

```bash
curl -sI https://<base>/models/smoke-tiny/1/manifest.json | head -5
curl -sI -H 'Range: bytes=100-' https://<base>/models/smoke-tiny/1/weights.bin | grep -Ei 'HTTP/|content-range|etag'
curl -sI -H 'Range: bytes=100-' -H 'If-Range: "bogus"' https://<base>/models/smoke-tiny/1/weights.bin | grep -Ei 'HTTP/|content-range'
curl -sI -H 'Range: bytes=999999999-' https://<base>/models/smoke-tiny/1/weights.bin | grep -Ei 'HTTP/|content-range'
```

## 4. 输入四：品牌与网络策略

| 字段 | 默认值 | 请填 |
| --- | --- | --- |
| 默认目录名 | `Documents/ModelLibrary` | |
| 目录命名约束 | 无 `/`、控制字符、`..`；1–64 字符；不以空格或 `.` 结尾 | 认可 / 补充 |
| 授权页文案 | 见下 | 改用 / 补充 |
| 下载确认阈值 | 100MB | |
| 网络默认 | 计量网络允许 | 仅 Wi-Fi / 计量需确认 / 允许 |
| 是否允许选外部 SD 卡 | 允许 | |
| 旧目录兼容 | 建议方案 B（探测旧品牌目录并提示） | A / B / C |

授权页默认文案：

> 选择一个共享文件夹，多个应用就能共用同一份模型文件，只需下载一次。文件夹里的其他文件不会被改动。

下载确认默认文案：

> 将向共享目录下载「<模型名>」，约 <体积>。当前网络：<Wi-Fi/移动网络>。

### 4.1 错误码文案（15 条，默认稿）

| 错误码 | 用户可见文案 | 可重试 |
| --- | --- | --- |
| `DIRECTORY_AUTH_REQUIRED` | 需要授权共享目录才能继续 | 否 |
| `DIRECTORY_UNAVAILABLE` | 存储目录暂时不可用，请检查是否被移除 | 否 |
| `UNSUPPORTED_STORAGE` | 这个位置不支持共享存储，请换一个目录 | 否 |
| `READ_ONLY_DIRECTORY` | 目录是只读的，无法写入模型 | 否 |
| `SCHEMA_UNSUPPORTED` | 目录由更新版本的应用创建，请升级 | 否 |
| `INSUFFICIENT_SPACE` | 存储空间不足，还需要 <X> MB | 是 |
| `NETWORK_DISALLOWED` | 当前网络不允许下载，请连接 Wi-Fi | 是 |
| `TRANSFER_FAILED` | 下载中断了，可以重试续传 | 是 |
| `HASH_MISMATCH` | 文件校验不通过，已丢弃重新下载 | 是 |
| `MODEL_MISSING` | 模型文件不完整，请重新下载 | 是 |
| `ENGINE_INCOMPATIBLE` | 当前设备不支持这个模型 | 否 |
| `NON_SEEKABLE` | 这个位置不支持断点续传 | 否 |
| `BUSY` | 其他应用正在使用，请稍后再试 | 是 |
| `CLEANUP_PENDING` | 还有残留文件没清理完，可以重试 | 是 |
| `IO_ERROR` | 读写失败，请重试 | 是 |

### 4.2 改名三方案

| 方案 | 做法 | 代价 | 备注 |
| --- | --- | --- | --- |
| A 沿用 `ModelLibrary` | 不改 | 零 | 品牌弱 |
| B 新名 + 旧目录探测 | 启动时探测旧品牌目录，提示「发现旧版本目录，可重新授权迁移」 | 约 1 天 | 推荐；不做文件搬移 |
| C 新名 + 静默重下 | 用户重新下载 | 590MB 流量 | 不推荐 |

## 5. 输入五：兼容缓存预算与测量

### 5.1 它是什么

只有「引擎不能直接读 FD」时才需要：把共享库文件复制（或切片）到 App 私有目录再加载。代价是磁盘翻倍与失效管理。当前**未实现**。

### 5.2 预算四项（测完回填）

| 指标 | 含义 | 建议起点 | 测量后确认值 |
| --- | --- | --- | --- |
| 缓存上限 | 单 App 私有缓存最多占多少 | `min(2×最大模型, 可用空间 10%)` | |
| 保留时长 | 多久没访问就清 | 7 天（LRU） | |
| 加载性能预算 | 缓存命中时加载耗时上限 | 直读的 1.5 倍以内 | |
| 峰值空间 | 下载/复制瞬间最大额外占用 | 模型体积 + 64MB | |

### 5.3 完整测量表（2 机型 × 2 模型 × 3 模式 = 12 组）

每组跑 3 次冷启动取中位数，另记一次热加载。填这张表：

| 编号 | 机型 | Android | 模型 | 模式 | 冷/热 | 首字节 ms | 加载完成 ms | RSS 峰值 MB | 私有目录峰值 MB | 备注 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| M1-01 | 机型 1 | | embedding 440MB | FD 直读 | 冷 | | | | 0 | 无复制 |
| M1-02 | 机型 1 | | embedding 440MB | 整包复制 | 冷 | | | | | |
| M1-03 | 机型 1 | | embedding 440MB | 64MB 切片 | 冷 | | | | | |
| M1-04 | 机型 1 | | embedding 440MB | FD 直读 | 热 | | | | 0 | |
| M1-05 | 机型 1 | | embedding 440MB | 整包复制 | 热 | | | | | |
| M1-06 | 机型 1 | | embedding 440MB | 64MB 切片 | 热 | | | | | |
| M1-07 | 机型 1 | | asr 150MB | FD 直读 | 冷 | | | | 0 | |
| M1-08 | 机型 1 | | asr 150MB | 整包复制 | 冷 | | | | | |
| M1-09 | 机型 1 | | asr 150MB | 64MB 切片 | 冷 | | | | | |
| M2-01 | 机型 2 | | embedding 440MB | FD 直读 | 冷 | | | | 0 | |
| M2-02 | 机型 2 | | embedding 440MB | 整包复制 | 冷 | | | | | |
| M2-03 | 机型 2 | | embedding 440MB | 64MB 切片 | 冷 | | | | | |
| M2-04 | 机型 2 | | asr 150MB | FD 直读 | 冷 | | | | 0 | |
| M2-05 | 机型 2 | | asr 150MB | 整包复制 | 冷 | | | | | |
| M2-06 | 机型 2 | | asr 150MB | 64MB 切片 | 冷 | | | | | |

派生表（由上面算）：

| 模型 | 机型 | 整包复制 / 直读 | 切片 / 直读 | 是否 ≤1.5× |
| --- | --- | --- | --- | --- |
| embedding 440MB | 机型 1 | | | |
| embedding 440MB | 机型 2 | | | |
| asr 150MB | 机型 1 | | | |
| asr 150MB | 机型 2 | | | |

### 5.4 测量步骤（我们执行，业务方只需给机型与模型）

1. 安装 release 包；确保模型已 `ensure` 到共享库；关闭其他占用 App。
2. 每轮前 `adb shell am force-stop <pkg>`，清一次缓存目录。
3. **FD 直读**：夹具「读 <模型>」→ 记 `read` 日志耗时与 `digest1M`；引擎侧加载用接入方 sample。
4. **整包复制**：复制到 `filesDir/model-cache/<digest>/payload`，记复制耗时；再加载。
5. **切片**：按 64MB 分段复制，记首次可用时间。
6. 采样：RSS 用 `adb shell dumpsys meminfo <pkg> | grep -E 'TOTAL|Native'`，每 200ms 一次取峰值；私有目录用 `adb shell du -sm /data/data/<pkg>/files` 轮询。
7. 每组冷启动 3 次取中位数；热加载单独记 1 次。

命令参考：

```bash
adb shell am force-stop com.modelshelf.fixture.alpha
adb shell dumpsys meminfo com.modelshelf.fixture.alpha | grep -E 'TOTAL|Native Heap'
adb shell du -sm /data/data/com.modelshelf.fixture.alpha/files
```

### 5.5 判定门槛

| 观测 | 结论 |
| --- | --- |
| 引擎能直接读 FD，加载耗时与私有文件相当 | **不做兼容缓存** |
| 必须复制，整包复制加载 ≤ 1.5× 直读 | 做缓存，上限 `min(2×最大模型, 10% 可用)`，TTL 7 天 |
| 复制后 > 1.5×，或 RSS 超预算 | 先优化加载（切片/mmap），缓存不掩盖引擎问题 |
| 切片能显著降峰值 | 缓存按 64MB 分段，边用边取 |

### 5.6 缓存目录草案（若做）

```text
filesDir/model-cache/<packageDigest>/
  ├── .complete            # 全部写完最后写
  ├── payload/<相对路径>    # 与共享库同结构
  └── state.json           # contentId、字节数、lastAccessMillis
```

命中条件：`state.json` 的 contentId 与请求一致且 `.complete` 存在；写入先 `.partial` 后原子改名；包被删或摘要变化即丢弃；LRU 淘汰；诊断里 `sharedBytes` 与 `cacheBytes` 分开记。

### 5.7 工期与产出

| 阶段 | 工期 | 产出 |
| --- | --- | --- |
| 测量 | 1 天 | 5.3 的两张表 |
| 实现 | 3–5 天 | 缓存目录 + LRU + 诊断分账 |
| 验收 | 2 天 | A16 兼容路径补测 + 证据 |

## 6. 可直接填的 YAML

```yaml
apps:
  - applicationId: ""
    minSdk: 26
    targetSdk: 35
    signingSha256: ""
    devices: ["", ""]
manager:
  applicationId: "com.modelshelf.manager"
models:
  - modelId: ""
    compatVersion: 1
    entry: ""
    engine: { name: "", version: "", requiredAbis: ["arm64-v8a"] }
    totalBytes: 0
    files:
      - { path: "", size: 0, sha256: "" }
    testSample: { input: "", expect: "" }
    legacyLocation: ""
endpoint:
  manifestUrlTemplate: ""
  auth: "none"
  range: true
  strongEtag: true
  testBaseUrl: ""
  notes: ""
brand:
  directoryName: "ModelLibrary"
  networkPolicy: "metered-allowed"   # 或 wifi-only / metered-confirm
  confirmThresholdBytes: 104857600
  legacyDirectoryPlan: "B"
cache:
  maxBytesFormula: "min(2*maxModel, 10% free)"
  ttlDays: 7
  loadBudgetRatio: 1.5
  peakOverheadBytes: 67108864
```

## 7. 最小可开工子集

不用等五项齐，只要：

1. 一个业务 App 的 `applicationId` + `minSdk` + 签名 SHA-256
2. 一个真实模型的清单（含 `entry`）与引擎版本
3. 一个支持 `Range` + 强 ETag 的 HTTPS 地址（可以免鉴权）

我们就能做「真实接入竖切」，把 A02/A06/A07 在真实模型上重跑；其余三个 App 与第二个模型后补。

拿到后我们的产出：

- `docs/inputs/` 下的填写结果与校验（清单摘要重算一致才算过）
- 接入方初始化样例（`ModelLibrarySdk.open` + `ensure` + `openModel`）
- 真实模型上的 A02/A06/A07/A16/A17 证据
- 兼容缓存测量报告与最终预算

## 8. 回执模板

```text
【已提供】
- 包与版本：App1 ✅ / App2 ✅ / App3 ⬜ / App4 ⬜
- 真实模型：A ✅ / B ⬜
- 下载端点：测试 https://… （Range ✅ / 强 ETag ✅ / 鉴权：无）
- 品牌：目录名 ____；网络 ____；确认阈值 ____
【待定】
- 旧目录兼容：A / B / C
- 兼容缓存预算：等测量
【联系人与时间】
- 接入负责人 ____；模型负责人 ____；发布负责人 ____
- 期望灰度时间 ____
```
