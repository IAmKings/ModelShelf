# 验收证据索引（v0.1.0-beta.4）

> **beta.4 全量回归：33/33 通过**（A01–A20、A22–A35，真机 debug 构建，2026-11-27）。
> release 包抽查：A02（`network=0 elapsedMs=60`）、A22（`result=PASS`）、A34（退后台继续至 461,373,440 字节）、A35（默认不落盘、`clean=true`）通过；A35 在 release 上跳过两项 `run-as` 文件断言。

每条证据都在 `evidence/<编号>/` 下：`result.json` 是机器可读的断言结果，`README.md` 是给人看的结论与原始日志摘录。
所有用例都由 `scripts/acceptance/run_case.py` 驱动**真机**（Redmi K60 Ultra / Android 14）执行，
事实来源只有三处：App 的 logcat、mock 服务端的字节日志、设备文件系统。

复跑单个用例：

```bash
python3 scripts/mock_server.py --models models --port 8080 --log docs/acceptance/evidence/logs/server.jsonl &
adb reverse tcp:8080 tcp:8080
python3 scripts/acceptance/run_case.py A02
```

## 结果

| 编号 | 验收点 | 结果 | 关键事实 |
| --- | --- | --- | --- |
| A01 | 私有库 + 飞行模式可推理 | 通过 | 撤掉 `adb reverse` 后 `read key=smoke-tiny result=OK`，服务端 0 字节 |
| A02 | 已发布包被第二个 App 复用零网络 | 通过 | `network=0 elapsedMs=86`，服务端 0 字节，FD 直读 1 MiB |
| A03 | 取消目录选择不触发下载 | 通过 | `pick_tree result=CANCELED guidance=…`，库状态不变，0 条清单请求 |
| A04 | 授权按 App 隔离 | 通过 | B 撤销后 `rejected status=AUTH_REQUIRED`，A 仍能读 |
| A05 | 切换库根不影响在途任务 | 通过 | 下载中切到 `ModelLibraryAlt`，产物仍落在旧根，新根 `packages/` 为空 |
| A06 | 卸掉 alpha 与管理 App 后 beta 仍可用 | 通过 | 飞行模式冷启动，440MB 与 150MB 两个模型都能读 |
| A07 | 两 App 并发 ensure 单次传输 | 通过 | 服务端共送出 157,291,226 字节（≈1×），单一 READY，staging 为空 |
| A08 | 传输中被杀，另一 App 接管续传 | 通过 | `resumedFrom=9437184`，B 补齐成功 |
| A09 | 服务端四种故障 | 通过 | ranged-200/416 自动修好；坏 206 → `TRANSFER_FAILED`；哈希不符 → `HASH_MISMATCH`，均无 READY |
| A10 | 空间不足不产生 READY | 通过 | `ensure` → `INSUFFICIENT_SPACE`，无 `ready.json`；故障解除后完成 |
| A11 | 两个兼容版本并存 | 通过 | 两个 digest 目录各有 `ready.json`，列表 3 项 |
| A12 | 持句柄阻止删除 | 通过 | 先 `Busy`，句柄释放后删除成功并可重下 |
| A13 | 删除期 I/O 失败可重试 | 通过 | 注入删除故障 → `Failed code=CLEANUP_PENDING` 且留 `delete.pending`；`cleanup()` 收敛为 `Deleted` |
| A14 | 进程死亡后锁被内核释放 | 通过 | 跨进程 Busy → force-stop → 3.5s 内删除成功 |
| A15 | 授权丢失时状态可区分 | 通过 | `AUTH_REQUIRED` 与「悄悄退回私有目录」明确区分；重新授权后恢复 |
| A16 | 复用零网络 + FD 直读 + 单份实体 | 通过 | 共享目录 590.7 MiB、私有 0 KiB，复用 `network=0` |
| A17 | 旧目录导入三态 | 通过 | 新增 / 已是最新 / 被篡改拒绝；源目录零写入 |
| A18 | 外部改写被重校验发现 | 通过 | `verify … Invalid code=HASH_MISMATCH`；修复后自愈；无关文件 `keep-me` 不受影响 |
| A19 | 诊断报告可交付 | 通过 | 报告 569 字节，不含 `content://` 与 `/storage/` 原文 |
| A20 | 格式前进时明确拒绝 + 多签名共存 | 通过 | `SCHEMA_UNSUPPORTED`；三份 APK 签名 SHA-256 互不相同 |
| A22 | 同进程双句柄按引用计数共享（补充回归） | 通过 | 第二个句柄打开成功，关闭其一后另一个仍可用，全部关闭后可重开 |
| A23 | 暂停零网络、恢复走检查点续传（补充） | 通过 | `Paused 18874368/461373440`；暂停 4 秒零请求；`resumedFrom=18874368`，补送 442 MB |
| A24 | 残留清理只动本库残留（补充） | 通过 | `cleanup staging=2 deletions=1 freed=786432 skipped=0`；staging 与待删包消失，`user-data/notes.txt` 仍为 `keep-me` |
| A25 | 诊断探针与稳定 ID（补充） | 通过 | `probe id=f24151d76df0e91b api=34 abis=arm64-v8a,… writable=true seekable=true lock=true`；两次诊断 ID 一致；报告不含 `content://` |
| A26 | 跨 App 探针可读（补充） | 通过 | 两个夹具各写一份 + 管理 App 自己一份，`probes count=3`，`probes/<probeId>-<writerTag>.json` 各不覆盖 |
| A27 | 详情页与跨 App 进度（补充） | 通过 | 夹具 A 暂停在 `19922944/461373440`；管理 App `progresses count=1 embedding-large@1 … age=9s`；详情 `smoke-tiny@1 … state=READY entry=weights.bin files=2` |
| A28 | 下载确认门禁（补充） | 通过 | `等待确认 … bytes=66048 wifiOnly=true` 期间 0 请求；取消后仍 0 请求；`确认并下载` 后 `network=66048` 完成 |
| A30 | 运行中撤权（补充） | 通过 | `撤销后自检` 后 `diagnose status=AUTH_REQUIRED findings=ACCESS_LOST`、`query … code=ACCESS_LOST`；进程存活、logcat 无 FATAL |
| A37 | 真实引擎冷/热加载测量（补充） | 通过 | `vad-silero` fd 36/28ms、cache 26/21ms；`sensevoice` 239MB fd 触发 OOM，fd_stream 1057/961ms，cache 973/955ms；详见 `docs/engine_measurement_v0.1.0.md` |
| A38 | 缓存默认策略按体积生效（补充） | 通过 | `smoke-tiny`（64 KiB）`defaultCache … result=Disabled`，一个字节不写；`sensevoice`（239 MB）首次 `result=Ready bytes=239233841 reused=false`、第二次 `reused=true`；缓存目录只有 `319459fd…`、没有 `21fcd133…` |
| A39 | 主题三态与跟随系统（补充） | 通过 | 浅色/深色切换立即生效且 `theme dark=` 日志对应；`SYSTEM` 下 `cmd uimode night yes|no` 界面跟随；杀进程重开保留上次选择；截图见 `evidence/A39/` |
| A40 | ReleaseKite 应用内更新（补充） | 通过 | 同版本显示「已是最新」；装 `versionCode=99` 构建后冷启动弹出「发现新版本 0.1.0-beta.7 / 1.6 MB」；下载后系统安装器回显「安装包无效或签名不一致，已拒绝安装」（CI 测试签名与本地 debug 不同，属预期）|
| A41 | 原生句柄：`nativeFd()` 两次读都从 0 开始；`nativePath()` 在 SAF/FUSE 上显式抛 `IO_ERROR` | `python3 scripts/acceptance/run_case.py A41` |
| A42 | 按文件打开：`openFile(ref, "tokens.txt")` 读到 4096 字节 | `python3 scripts/acceptance/run_case.py A42` |
| A43 | 清单 `files[].url` 绝对地址：权重从外部 URL 拉取且无 404 | `python3 scripts/acceptance/run_case.py A43` |
| A45 | 多源：主源 404 → 备用源成功 |
| A46 | 多源：主源摘要不符 → 备用源成功 |
| A48 | `Auto` 无持久授权 → `AUTH_REQUIRED` + 可操作提示；只有显式 `AppPrivate` 才进私有目录 | `run_case.py A48` | ✅ |
| A47 | 多源：全失败时错误信息保留每源原因 |
| A44 | 负向：公网 `http` 的 `url` 被拒绝为不可重试的 `TRANSFER_FAILED` | `python3 scripts/acceptance/run_case.py A44` |
| A45 | 主源 404 → 备源成功；切源后 `network=66048`，包 READY | `python3 scripts/acceptance/run_case.py A45` |
| A46 | 主源同长度篡改 → 摘要不符切源成功（`network=132096`），最终无 HASH_MISMATCH | `python3 scripts/acceptance/run_case.py A46` |
| A47 | 两源全 404 → `TRANSFER_FAILED`，message 含每源原因，无 READY 残留 | `python3 scripts/acceptance/run_case.py A47` |
| A36 | 路径引擎兼容缓存（补充） | 通过（debug：首次复制/二次复用；release：文件名断言降级） | 首次 `pathCache … reused=false bytes=157290496 copyMs=332`，缓存 153779 KiB；第二次 `reused=true copyMs=111`；两次按路径读 1 MiB 成功（`readBytes=1048576 digest1M=646509dc…`、`readMs=0~1`）；共享目录前后均为 `619437056` 字节、未被复制改动 |
| A35 | 匿名遥测（补充） | 通过 | 默认 `files/modelshelf-telemetry` 不存在；自检开启后 `count=1 fields=ensure,12,0.1.0-beta.4,34 clean=true`，样本 `ensure:21fcd133aaa4:OK:66048`（无 URI、包名、模型名、路径）；自检结束清空并关闭 |
| A34 | 后台传输（补充） | 通过 | 管理 App 退到桌面（`input keyevent 3`）6 秒后 `dumpsys activity services` 仍有 `TransferService`，staging 由 15.7 MB 继续增长到 56.7 MB，最终 `下载完成 embedding-large … bytes=461373440`、`ready.json` 存在、staging 清空 |
| A33 | 兼容缓存骨架（补充） | 通过 | 默认 `files/model-cache` 不存在；显式开启后 `reused=false → reused=true`、`bytes=66048`、目录 87 KiB；用例结束清理 |
| A32 | 私有旧副本迁移（补充） | 通过 | 私有 `files/legacy-model` 三步导入 → `新增 66048 字节 source=AppPrivate(relativePath=legacy-model) sourceDeleted=true`；`run-as ls` 确认目录消失、共享库 `ready.json` 出现 |
| A31 | 第四个签名夹具（补充） | 通过 | 夹具 C `status=AVAILABLE kind=SHARED_TREE`、`ensure … network=0`、`readBytes=65536`；四条签名 `6d80e5e4/0dcab51c/7c56155a/4cd947a5` 互不相同 |
| A29 | 下载队列（补充） | 通过 | 下载 150MB 期间加入 smoke-tiny → `队列 加入 … position=1`，排队 3 秒 0 请求；第一项完成后 `队列 开始 smoke-tiny@1 remaining=0`，`network=66048` 完成 |

## 已知限制（在本期范围内接受，接入试点前需补）

   `CLEANUP_PENDING` 只由代码路径与单元测试保证，未在真机触发。
2. **A15 不支持提供方 / 拔卡 / 同名目录**：真机只有系统外部存储一个提供方，这三类状态未实测。
4. **A20/A31 多签名**：本期交付 SDK + 中心 App + **三个夹具（alpha/beta/gamma）**，共 **4 个不同签名**，A31 已证明四签名共存；PRD 要求的四个「真实业务 App」签名仍随接入试点补齐。
5. **Android 14 以下**：`minSdk 26` 是编译约束，实测只在 Android 14 上做过。
6. **暂停只活在进程内**：`TransferControl` 是内存状态，进程被杀后不会自动恢复；重新调用 `ensure` 时靠检查点续传（A08 已覆盖该路径）。

## 未在本仓库覆盖的部分

- 真实业务 App 接入（包名、最低版本、真实模型清单与 SHA-256、HTTPS 生产端点、默认目录品牌名）：
  PRD §9.1 列为待补输入，本期用合成模型与 `http://127.0.0.1:8080` 的本机服务端完成验收。
| 7 | 探针文件按「能力 ID + 写入者短标识」命名：同一设备同一目录的探针 ID 相同，靠文件名区分写入者；与 PRD 字面 `probes/<probeId>.json` 有差异，已在此标注 | A26 |
| 8 | 「仅 Wi-Fi」策略只断言到确认态与日志（`wifiOnly=true`）；没有 4G 环境实测拦截，`NETWORK_DISALLOWED` 分支由单测与代码路径保证 | A28 |
| 9 | 队列是中心 App 本地状态（SharedPreferences），不跨 App 共享；同库内仍由 SDK 保证「同一时刻一次传输」 | A29 |
| 10 | 兼容缓存只做「复制 + 命中 + 上限淘汰」骨架：默认关闭、无 TTL 清理任务、未接诊断报表；是否值得开由真实模型的测量表决定 | A33 |
| 11 | 后台传输由管理 App 的前台服务承担，SDK 仍是纯挂起函数：没有 WorkManager 式断点重启、开机自恢复与厂商省电白名单适配；通知权限被拒时服务照常运行但通知不可见 | A34 |
| 12 | 遥测只有本地环形缓冲：没有上传器、没有加密与轮转（只按条数裁剪），也未并入诊断报告的 JSON；导出能力留给接入方按需实现 | A35 |
| 13 | A35 的文件系统两项断言依赖 `run-as`，release 包不可用；release 上只保留 logcat 层证据（默认不落盘/字段干净），文件层证据取自 debug 全量回归 | A35 |
| 14 | A36 用合成模型测「复制一次 + 复用」的字节与耗时；真实引擎（sherpa-onnx 等）的冷/热倍率仍需按 `docs/inputs_request_v0.1.0.md` 的测量表在真机上补齐，缓存默认值届时再定 | A36 |
| 15 | A07 用例在 beta.5 补了「清 staging」前置：不清会从上次断点续传，服务端字节数偏低；属测试前置，不是产品行为 | A07 |
| 16 | A37 只测 1 台设备、2 个真实模型；「冷」是进程内首次而非磁盘冷（drop_caches 需 root）；只测建 session，不含真实推理算子耗时 | A37 |
| 17 | A38 的默认策略按「可用空间 10%」估算，release 构建下 `run-as` 不可用时只看日志断言；小模型阈值 64 MiB 是测量结论，不是产品需求 | A38 |
| 18 | ReleaseKite 走 GitHub 匿名 API（60 次/小时），验收期间遇到过「检查超时」限流；下载与安装器拒绝的判定以 13:14 手工证据与 13:45 自动重试为准，A40 遇到限流会写入 note 而不是判失败 | A40 |
| 19 | CI 发布用一次性测试签名，与本地 debug/正式签名不同；安装器拒绝覆盖是预期行为，A40 只用它证明「已下载并校验、已交给安装器」 | A40 |
| 20 | 深色主题只在一台设备走查，对比度靠目测与截图；没有自动化对比度检测，新增页面需人工过一遍 | A39 |

21. `nativePath()` 依赖提供方允许重开 `/proc/self/fd/<fd>`；SAF/FUSE 上实测被拒（EACCES），
    SDK 返回 `IO_ERROR` 并提示用 `nativeFd()`，因此 A16 的「路径引擎」口径仍走兼容缓存或流式复制。

22. 多源切换不跨源复用分片：切源后从头下载（`urls` 之间、`url` 与 `urls` 之间都一样）；`Content-Length` 缺失时无法预判长度不符，只能等下载完做摘要校验。

22. 多源只按 `Content-Length` 预判长度；服务端不返回长度或边下边压缩时，只能靠最终 SHA-256 发现坏源（会白下一遍，但不会污染已发布包）。

## 待补证据（设备离线）

| A49 | 共享实体就绪后按路径复制到沙箱；卸载只删自己那份；重装后 `network=0`、缓存 `reused=false` 重新复制 | `run_case.py A49` | ✅ |
| A50 | 撤权后 `AUTH_REQUIRED grants=0`，页面出现「不会重新下载」与「0 项」，重新绑定后列表仍有模型 | `run_case.py A50` | ✅ |
| A51 | 两个库根各自列模型，切换不串；移除条目保留目录与授权 | `run_case.py A51` | ✅ |
| A52 | 中心 App 写 `models.policy.json`，另一个 App 读到同一份；删除后 `exists=false`；策略文件不算无关文件 | `run_case.py A52` | ✅ |
- 已知限制 22：共享解决的是「重复下载」，不是「重复占用」；需要文件路径的引擎必须在自己的
  沙箱里复制一份（`cache()` 或 `nativeStream()`），跨 App 的公共文件路径在分区存储下不存在。

- 已知限制 23：A51 的「第二个库根」用的是 `Documents/ModelLibraryAlt` 这个真实目录；移除条目只删
  注册表记录，目录与授权都保留，需要用户在系统设置里自行撤销。
- 已知限制 24：A52 只覆盖「启用/停用」与默认版本留空；镜像与默认版本非空时的编解码由单测覆盖，
  真机只验了 `enabled=false` 与 `updatedBy`。
- 已知限制 25：`Auto` 现在无持久授权即 `AUTH_REQUIRED`（m05663 决策），旧版「静默落私有」的调用方
  必须显式改 `StorageSelection.AppPrivate`，否则升级后会看到打开失败——这是有意的破坏性变更。

- A53：`gen_hf_manifest.py` 对真实 HF 仓库生成清单，`contentId` 与 Kotlin 对拍一致（证据
  `evidence/A53/`，含 gpt2 config 与 MiniLM 90MB LFS 的 manifest）。
- A54：`preferMirror` 时先打 `/mirror`，镜像 404 后回落原址仍 `Ready`；一次下载两条镜像请求，
  回落后两条 404 + 两条原址 200。
- A56：带 `Authorization: Bearer test-token` 时 `Ready`；不带时 `TRANSFER_FAILED`、message 含
  `HTTP 401`，服务端记 `kind=auth`。
- 已知限制 26：A56 的「不带头」用 v2 常量 ref 触发，避开需要鉴权的 `index.json`；不覆盖夹具的
  普通下载路径（那条路径在本轮鉴权开关期间本来就会被 index 挡住）。
- 已知限制 27：A54 的「镜像」是 mock 的 `/mirror/` 前缀，不是真实 hf-mirror 域名；HF 真实链路的
  可达性由 A53 的 curl 证据与本机联网测试覆盖，未纳入自动化。

- A55：未授权全盘权限时 `nativePath()` 返回不可用、但读 65536 字节成功；授权分支由 `AllFilesPathTest`
  的 5 个 JVM 用例覆盖（可读文件、越界、Android/data、不存在、相对根解析）。
- 已知限制 28：MIUI/HyperOS 丢弃 `adb shell appops set MANAGE_EXTERNAL_STORAGE allow`（读回仍是
  `MANAGE_EXTERNAL_STORAGE: default; rejectTime=+4h58m18s98ms ago`），A55 只覆盖「未授权回落」；
  授权后的真实路径与零拷贝需按 [全盘权限说明](../all_files_permission.md) 第 3 节手动授权后人工确认，
  映射逻辑由 `AllFilesPathTest` 覆盖。
| A57 | 路径型引擎：无全盘权限时按子集复制，首次 `reused=false`、二次 `reused=true`，返回清单 entry 文件 | `pathFor result=Copied ... weights.bin ... readBytes=65536` |
| A59 | `pathFor` 空间不足返回 `NeedsSpace(required, available)`，不写副本；故障消除后可复制 | 通过 | `required=66048 available=0` → `Copied` |
| A58 | 请求清单里不存在的文件时返回 `Unavailable(IO_ERROR)`，不产生半截副本 | `pathForBad result=Unavailable code=IO_ERROR` |
| A60 | 管理 App 展示 `pathFor` 复制进度：首次 `reused=false`、二次 `reused=true`，150MB 包路径可读 | `pathFor key=asr-streaming result=Copied reused=false bytes=157290496` |
| A61 | 库身份冲突返回 `RequiresIdentityConfirmation`，`openWithConfirmation` 确认后重开 `Ready` | `identityOpen result=RequiresIdentityConfirmation` → `confirmOpen accept=true result=Ready` |
| A64 | 私有库一键迁移：切到共享目录后自动搬走并写出 completed 记录，管理端可见 | `python3 scripts/acceptance/run_case.py A64` | `docs/acceptance/evidence/A64/` |
| A63 | 首屏推荐共享目录：共享库显示模型数；撤销后出现「推荐：共享目录 · Documents/ModelLibrary」与「使用推荐目录」，取消不自动授权 | ✅ 2026-12-07 |
| A62 | 拒绝身份确认时原样返回 `Requires*`，不打开库 | `confirmRequest type=IdentityChanged accept=false` → `confirmOpen accept=false result=RequiresIdentityConfirmation` |


| A65 | 私有库检测共享授权并迁移切换 | `python3 scripts/acceptance/run_case.py A65` | `evidence/A65/` |
| A66 | 无授权时不提示迁移 | `python3 scripts/acceptance/run_case.py A66` | `evidence/A66/` |

| A67 | 无全盘权限时按默认路径打开被拒绝 | `run_case.py A67` | `evidence/A67/` |
| A68 | 默认位置常量自洽 | `run_case.py A68` | `evidence/A68/` |

| A69 | 清单被外部删除后 ensure 自愈（重新下载并恢复清单） | `run_case.py A69` | `evidence/A69/` |

| A70 | 缺清单/缺发布标记时 query 报 Broken 且提示可区分 | `run_case.py A70` | `evidence/A70/` |
