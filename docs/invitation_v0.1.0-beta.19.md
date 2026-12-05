# ModelShelf 共享模型库 · v0.1.0-beta.19 内测邀请

你好，ModelShelf 的内测包更新到 beta.16 了。它要解决的仍然只有一件：**让 440 MB 级的 embedding 与 150 MB 级的语音模型在设备上只存在一份，多个不同签名的 App 读同一份内容**——第二个 App 复用不出网、不复制、约 90 ms 完成。

从 beta.6 到现在，SDK 契约没有破坏性变更（新增能力均为重载或默认方法），管理 App 增加了应用内更新、浅色/深色/跟随系统主题与新的品牌图标。验收矩阵扩到 **A01–A20 + A22–A56 共 55 条**，全部有真机证据。

---

## 一、先看这条：谁能直接升，谁必须卸载

| 你现在装的 | 怎么升 |
| --- | --- |
| `beta.14` / `beta.15` | 直接覆盖安装，授权、模型与设置都保留 |
| `beta.13` 或更早 | **必须先卸载**，因为那一批 CI 包用的是每次现生成的一次性签名，与本版签名不同，Android 会拒绝覆盖 |
| 从未装过 | 按第三节正常安装 |

旧版迁移只需两步，模型不会重下：

```bash
adb uninstall com.modelshelf.manager
adb install modelshelf-manager-0.1.0-beta.19.apk
```

重装后重新点一次「选择共享目录」授权即可。主题、库根记录、服务端地址、自动更新偏好会回到默认值；共享目录里的模型实体原样保留。`beta.14` 起所有版本共用同一把项目签名钥匙，以后不会再要求卸载。

## 二、你会拿到什么

发布资产只有三个文件加一份校验清单（夹具不再随 Release 分发，见下）：

| 文件 | 是什么 | 字节 | SHA-256（完整值见 `SHA256SUMS`） |
| --- | --- | --- | --- |
| `modelshelf-manager-0.1.0-beta.19.apk` | 中心管理 App：绑目录、模型列表与详情、下载/暂停/队列、清理残留、探针、诊断、应用内更新、主题 | 2,027,491 | `fe896865edba74a5…` |
| `modelshelf-sdk-0.1.0-beta.19.aar` | 接入用 SDK（契约面见 `docs/api_contract_v0.1.0.md`，公开 API 基线 1554 行） | 189,838 | `eb3342840db357ca…` |
| `modelshelf-core-0.1.0-beta.19.jar` | `:core` 的独立坐标，AAR 与 jar 一起用 | 213,207 | `bf8ecdb560f219f7…` |
| `SHA256SUMS` | 上面三项的校验清单 | 302 | — |

```bash
shasum -a 256 -c SHA256SUMS        # 三条都应是 OK
apksigner verify --print-certs modelshelf-manager-0.1.0-beta.19.apk
# 证书 SHA-256 应为 cd1485c5af451ba4708b928e597fcb2640542f2cb8b115eabd66b53275fe1fd4
```

三个验收夹具（独立签名，模拟业务 App）需要本地构建，不随 Release 发：

```bash
./gradlew :fixtures:alpha:assembleDebug :fixtures:beta:assembleDebug :fixtures:gamma:assembleDebug
# 产物在 fixtures/*/build/outputs/apk/debug/，各约 139 MB（含 ONNX Runtime，仅用于真实引擎测量）
```

## 三、安装

要求 Android 8.0（API 26）以上，**实测环境是 Android 14 / HyperOS**。建议用一台可以随意折腾的设备，完整试用会写入约 600 MB。

**方式一（工程师，能完整走通下载）**

```bash
adb install -r modelshelf-manager-0.1.0-beta.19.apk
adb install -r fixtures/alpha/build/outputs/apk/debug/alpha-debug.apk

# 本机起一个模型服务端（合成模型由 scripts/gen_models.py 生成，约 1.2 GB）
python3 scripts/gen_models.py --force
python3 scripts/mock_server.py --models models --port 8080 --log /tmp/server.jsonl &
adb reverse tcp:8080 tcp:8080
```

夹具的下载地址固定为 `http://127.0.0.1:8080`，依赖 `adb reverse`；管理 App 的「传输」页有可编辑的服务端地址，同一 Wi-Fi 下也可以填 `http://<那台机器的 IP>:8080`。

**方式二（非工程师，只能看界面与诊断）**

直接装管理 App。目录绑定、列表、校验、删除、诊断导出、主题切换都能用；不架服务端时下载走不通，这是预期行为。

## 四、五分钟试用路径

1. 启动后选目录：建议在 `Documents` 下新建 `ModelLibrary` 再选它，允许访问。顶部应显示 `AVAILABLE · SHARED_TREE · ModelLibrary`，该授权重启设备仍有效。
2. 「传输」页选 `embedding-large`，点「开始下载」→ 出现确认区 → 点「确认并下载」。440 MB 在测试机约 2 分 30 秒；中途点「暂停」，服务端应立即不再收到请求，点「继续」从断点续传。
3. 「模型列表」出现 `✓ 就绪` 后，打开夹具 A（自动打开同一库，日志 `status=AVAILABLE kind=SHARED_TREE`），点「读 440MB」，应输出 `readBytes=1048576`，是 FD 直读、无整包复制。
4. 打开夹具 B，点「下载 440MB」：应秒回且 `network=0`。这是整件事的核心证据。
5. **主题**：「关于」页「外观」切到深色，界面立即变深且状态栏跟随；切回「跟随系统」后用 `adb shell cmd uimode night yes` 验证系统切换立即跟随；杀进程重开保留选择。
6. **应用内更新**：「关于」页点「检查更新」，当前即最新时应显示「已是最新」；有新版时会弹更新面板，下载后进入系统安装器。
7. **更新通道**（可选）：把管理 App 设为旧版本再检查更新，可看到 `发现新版本 … 立即更新` 与下载进度；CI 包与本地包签名不同，安装器最终会拒绝，这是预期，不是 bug。
8. 「诊断」页点「运行诊断并导出报告」，再点「读取各 App 探针」：应看到夹具 A/B/C 与管理 App 自己的探针，同一目录 `probeId` 相同。

## 五、验收结论（55 条里挑最能说明问题的）

| 验收项 | 结论 |
| --- | --- |
| A02 第二个 App 复用零网络 | `network=0`，服务端 0 字节，86 ms |
| A16 单份实体 + FD 直读 | 共享目录 590.7 MiB、私有 0 KiB；1 MiB 读取成功 |
| A07 两 App 并发下载 | 服务端共送出 157,291,226 字节（≈1× 包体），只产出一个 READY |
| A08 续传 | 杀进程后另一 App 从 `resumedFrom=9437184` 接着下完 |
| A09 服务端故障 | 坏 206 → `TRANSFER_FAILED`；内容篡改 → `HASH_MISMATCH`；都不产 READY |
| A12/A14 锁语义 | 持句柄删除返回 `BUSY`；持锁进程被强杀后 3.5 秒内锁被内核释放 |
| A22 同进程双句柄 | 共享读锁按引用计数复用，`handles result=PASS` |
| A23 暂停与续传 | `Paused 18874368/461373440`，暂停 4 秒 0 请求，`resumedFrom=18874368` |
| A34 后台传输 | 退到后台仍完成 `461373440` 字节（前台服务） |
| A40 应用内更新 | 对真实 GitHub Release 发现新版本并下载到系统安装器 |
| A54/A56 镜像与鉴权 | `preferMirror` 先走镜像、404 回落原址；Bearer 成功、缺失 401 |
| A55 全盘权限零拷贝 | 未授权时回落到 FD/缓存，`read=65536/65536` |

## 六、已知限制（请先知道，别当 bug 报）

1. **删除过程中的 I/O 失败**（`CLEANUP_PENDING`）无法在本机 SAF 注入，只有代码路径，没有真机证据。
2. **不支持的存储提供方 / 拔卡 / 同名目录** 未实测，测试机只有系统外部存储一个提供方。
3. **磁盘不足**（`INSUFFICIENT_SPACE`）未实测。
4. **全盘权限零拷贝**在本机 HyperOS 上无法用 `appops` 授予（`MANAGE_EXTERNAL_STORAGE` 被 ROM 拒绝），只验了回落分支；真实路径映射由 5 个单测覆盖，建议在贵方目标 ROM 上复测。
5. **Android 14 以下**未实测，`minSdk 26` 只是编译约束。
6. 默认镜像只做**失败回落**，`hf-mirror.com` 当前会 308 跳回 huggingface.co，不能保证加速；HF 清单生成器已可用（`scripts/gen_hf_manifest.py`）。
7. 下载的合成模型是**确定性伪随机数据**，能验证存储、传输、校验、并发，但不能跑推理；真实引擎测量用的是 Sonlet 的 SenseVoice / Silero VAD 真模型（A37）。

限制在 `docs/acceptance/README.md` 里逐条写明了原因，没有藏。

## 七、遇到问题怎么反馈

```bash
adb logcat -d -s MANAGER:I FIXTURE:I > modelshelf.log

adb shell run-as com.modelshelf.manager ls files/diagnostics
adb shell run-as com.modelshelf.manager cat files/diagnostics/<报告文件名> > report.json
```

诊断报告只含不透明目录标识（`opaqueRootId`），不含真实路径与 URI 原文，可直接外发。release 包不可 `run-as`，这时用 logcat 与截图即可。

## 八、接入试点需要贵方提供

§9.1 五项里已有 **1 项**（缓存预算的本机基线，见 `docs/engine_measurement_v0.1.0.md`），仍缺 **4 项**：

1. 业务 App 包名、最低版本、签名 SHA-256、核心机型（计划 4 个）。
2. 真实模型清单：modelId、compatVersion、每个文件 path/size/SHA-256、entry、引擎名与版本、所需 ABI。
3. 生产下载端点：HTTPS 地址、是否支持 Range/强 ETag、是否需要鉴权（`ModelSource.headers` 已支持 Bearer；清单可用 `urls` 挂 HF 直链）。
4. 默认目录品牌名与网络默认策略（当前 `Documents/ModelLibrary`，移动网络与充电限制默认都放开）。

前两项到手即可开工联调；HF 仓库模型可用 `scripts/gen_hf_manifest.py` 直接生成清单。详见 `docs/inputs_request_v0.1.0.md`。

## 九、回执模板

```
设备型号 / Android 版本：
安装方式（覆盖 / 卸载重装）：管理 App / 夹具 A
目录绑定是否成功（显示 SHARED_TREE）：
下载 440MB 耗时：
夹具 B 复用是否 network=0：
主题三态是否正常（含重启保留、系统跟随）：
应用内更新检查结果（已是最新 / 发现新版本 / 失败原因）：
遇到的问题（附日志或诊断报告）：
```

---

产物与代码在同一仓库，tag `v0.1.0-beta.19`；验收证据在 `docs/acceptance/evidence/`，可复跑：
`python3 scripts/acceptance/run_case.py --all`。签名与迁移细节见 `docs/release_signing.md`。
