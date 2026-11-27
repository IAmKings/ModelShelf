> 本版已被 `v0.1.0-beta.5` 取代，见 `docs/release_notes_v0.1.0-beta.5.md`。

# ModelShelf v0.1.0-beta.4 发布说明

发布日期：2026-11-27。取代 `v0.1.0-beta.3`。本版不带新依赖，工具链不变。

## 一、相对 beta.3 的变化

beta.4 把 `docs/prd_remaining_work.md` 里 W1 全部 8 项、W2 中 15 项里的 13 项做完了，
中心 App 从「能下载、能看列表」变成可交付给业务方审计的一版。

### 地基（W1）

| 项 | 变化 |
| --- | --- |
| 十一态任务模型 | 新增 `TaskState`（`QUEUED/DOWNLOADING/PAUSED/VERIFYING/READY/INCOMPATIBLE/ACCESS_LOST/MISSING/DELETING/BROKEN/FAILED`），诊断报告与导出 JSON 带任务态 |
| 引擎兼容校验 | `EngineCompatibility` + `openModel(ref, requirements)`：ABI 无交集或引擎名/版本不符返回 `ENGINE_INCOMPATIBLE`，清单未声明引擎时显式拒绝 |
| 库身份校验 | 重新授权同名路径时按 `libraryId` 比对，不一致默认报 `DIRECTORY_UNAVAILABLE`，需显式确认 |
| 无关文件引导 | 目录含无关内容且无库标记时返回 `LibraryOpen.RequiresConfirmation`，确认前不写任何库文件 |
| 已核验指纹 | `ready.json` 记 `verifiedAtMillis` + `filesFingerprint`（path/size/mtime 摘要），发布后被外部改动在 `query` 阶段就降级为 `Broken(HASH_MISMATCH)` |
| 峰值空间估算 | `SpacePlan` 按 `已暂存 + 包体 + 最大单文件` 判定，下载前就报 `INSUFFICIENT_SPACE`，不再等复制阶段失败 |
| 契约冻结 | `docs/api_contract_v0.1.0.md` + `scripts/verify_public_api.py`（javap 读 AAR，删改即失败）+ 基线 `docs/api/public_api.txt`（140 行） |

### 能力（W2）

| 项 | 变化 |
| --- | --- |
| 残留清理 | `ModelLibrary.cleanup()`：清 staging 与 `delete.pending` 的包，拿不到锁计入 `skipped`；管理 App「清理残留」 |
| 诊断探针 | `CapabilityProbe` 记录可写/可寻址/可加锁与 ABI/API 等级，写 `probes/<probeId>-<writerTag>.json`；管理 App「读取各 App 探针」 |
| 详情与跨 App 进度 | `ModelLibrary.details()` / `progresses()`；管理 App「查看详情」「跨 App 进度」（显示另一个 App 正在写的 staging） |
| 下载确认与仅 Wi-Fi | 管理 App 先确认再下载，确认前零请求；「仅 Wi-Fi 下载」开关落到 `TransferPolicy(allowMeteredNetwork=false)` |
| 队列 | `DownloadQueue` + 本地持久化；忙时入队，前一个结束后自动接续 |
| 后台传输 | 管理 App `TransferService`（`dataSync` 前台服务 + 进度通知 + 暂停/取消）；SDK 仍是纯挂起函数 |
| 运行中撤权 | 读权限被撤后 `query` 降级为 `Broken(ACCESS_LOST)`、`list` 为空、`diagnose` 给 `AUTH_REQUIRED + ACCESS_LOST`，进程不倒 |
| 私有源导入 | `LegacySource` 改为 sealed：`SharedTree` / `AppPrivate(relativePath)`，发布成功后按开关删旧副本（canonical 路径校验） |
| 第四签名夹具 | `fixtures:gamma`（`CN=ModelShelf Fixture Gamma`）；四签名共存由 A31 证明 |
| 匿名遥测 | `TelemetryPolicy`（默认关闭）+ JSONL 环形缓冲；事件只有任务 ID、操作、摘要前缀、字节、耗时、阶段、错误码，不含 URI/包名/模型名 |
| 兼容缓存骨架 | `CachePolicy`/`CachePlan`/`ModelCache`，默认关闭；是否值得开由真实模型的测量表决定 |

## 二、产物

`dist/v0.1.0-beta.4/`（`SHA256SUMS` 已用 `shasum -a 256 -c` 校验）：

| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `modelshelf-sdk-0.1.0-beta.4.aar` | 169 KB | `a43e59c8461500ea35af65cb3f91acac499e5eb7f0cb67555e14358494f07e80` |
| `modelshelf-manager-0.1.0-beta.4.apk` | 1.6 MB | `9f26508178a3c388c090d7cc5334f42e622867087bec82ffaa2a879d68e15340` |
| `modelshelf-fixture-alpha-0.1.0-beta.4.apk` | 1.4 MB | `140a2fd6d0d7a09da5928a4d0a0cd4206f29a26f416e79fc5cc201215caa959d` |
| `modelshelf-fixture-beta-0.1.0-beta.4.apk` | 1.4 MB | `de410c64edc605b065b4b163e148b08811f6774868a5c894365bc74189275d72` |
| `modelshelf-fixture-gamma-0.1.0-beta.4.apk` | 1.4 MB | `aafbed32cd3676fb39098b45dfd0da3685b6b6e885273a54027373e33b019cd4` |

版本：四份 APK `aapt2 dump badging` 均为 `versionCode='100' versionName='0.1.0-beta.4'`。

签名（`apksigner verify --print-certs`，四份互不相同）：

| 包 | DN | 证书 SHA-256 |
| --- | --- | --- |
| 管理 App | `CN=ModelShelf Manager, OU=QA, O=ModelShelf, L=Shanghai, C=CN` | `6d80e5e441d239285e841d0701cf358435565428ccbfc9423cc739939005a4f7` |
| 夹具 A | `CN=ModelShelf Fixture Alpha …` | `0dcab51cf5c3ad83f0f974fdc45a922269300acebdfc54c58e3df768b9372e5b` |
| 夹具 B | `CN=ModelShelf Fixture Beta …` | `7c56155a0cbafdd071cb0a5462c853d27ad02dc4e04192f37af80ec0b1ff8f0f` |
| 夹具 C | `CN=ModelShelf Fixture Gamma …` | `4cd947a521dc115e8e4358244748022b074b05d793e9ca83945ff79979820e2e` |

## 三、验证

- **全量回归**：`python3 scripts/acceptance/run_case.py --all` → **33/33 通过**（A01–A20、A22–A35；beta.4 debug 构建，真机 Xiaomi 23078PND5G / Android 14）。
- **release 包抽查**：`A02`（复用已发布 440MB，`network=0 elapsedMs=60`）、`A22`（同进程双句柄 `result=PASS`）、`A34`（前台服务退后台继续，`461373440` 字节完成）、`A35`（默认不落盘、事件 `clean=true`、样本 `ensure:21fcd133aaa4:OK:66048`）通过。A35 的「文件系统两项断言」在 release 上跳过（不可 `run-as`），以 logcat 证据为准。
- `./gradlew check` 绿；`python3 scripts/verify_public_api.py` 输出「公开 API 与基线完全一致」。
- 证据索引：`docs/acceptance/README.md`；逐条证据在 `docs/acceptance/evidence/<CASE>/result.json`。

## 四、已知限制（新增部分，完整列表见验收索引）

1. 后台传输是**前台服务边界**：没有 WorkManager 式断点重启、开机自恢复、厂商省电白名单适配；通知权限被拒时服务照常但通知不可见。
2. 遥测只有本地环形缓冲，没有上传器、加密与轮转；不并入诊断报告 JSON。
3. 兼容缓存默认关闭，阈值/保留时长等真实模型测量结果到位后再定。
4. 云盘/虚拟提供方作为**单文件导入源**未做（W2-10）；「只能用路径」的引擎那一半 A16 未做（W2-15，依赖兼容缓存测量）。
5. 四个真实业务 App 的包名、版本与签名仍待业务方给出；本期用 4 个不同签名的夹具替代验证共存。

## 五、复现

```bash
./gradlew :sdk:assembleRelease :app-manager:assembleRelease \
          :fixtures:alpha:assembleRelease :fixtures:beta:assembleRelease :fixtures:gamma:assembleRelease
adb install -r dist/v0.1.0-beta.4/modelshelf-manager-0.1.0-beta.4.apk
adb install -r dist/v0.1.0-beta.4/modelshelf-fixture-alpha-0.1.0-beta.4.apk
adb reverse tcp:8080 tcp:8080
python3 scripts/mock_server.py --models models --port 8080
python3 scripts/acceptance/run_case.py --all
```
