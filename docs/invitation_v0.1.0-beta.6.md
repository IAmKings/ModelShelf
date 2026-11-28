# ModelShelf 共享模型库 · v0.1.0-beta.6 内测邀请

你好，ModelShelf 的第一版内测包可以装了。它的目标只有一件：**让 440 MB 级的 embedding 和 150 MB 级的语音模型在设备上只存在一份，多个不同签名的 App 读同一份内容**——第二个 App 复用时不出网、不复制、耗时约 90 ms。

这一版是内测：SDK 对外接口已经收口，中心管理 App 可用，验收矩阵 A01–A20 全部在真机上跑通。真实业务 App 的接入还没开始，需要贵方提供下面第八节的输入（前四项是开工必需）。

> **beta.5 只动一处：路径型引擎的兼容缓存**。`cache()` 返回私有路径，命中做 contentId + TTL + 文件大小三重校验；默认关闭。全量回归 **34/34 通过**（新增 A36）。若你手上已有 beta.4，可直接覆盖安装，目录授权、已下载模型与签名都保留。

---

## 一、你会拿到什么

`dist/v0.1.0-beta.6/`，五个文件加一份校验清单。beta.6 只改了两处：兼容缓存按体积默认开启（>64 MiB 且空间够），以及夹具按钮布局修复；接入方不传 `CachePolicy` 时行为与 beta.5 相同。

| 文件 | 是什么 | 大小 | SHA-256（完整值见同目录 `SHA256SUMS`） |
| --- | --- | --- | --- |
| `modelshelf-manager-0.1.0-beta.6.apk` | 中心管理 App：绑目录、列表与详情、下载/暂停/队列/确认、清理残留、探针、诊断导出 |  1.6 MB | `9d0ea5ddccbd30cb…` |
| `modelshelf-sdk-0.1.0-beta.6.aar` | 接入用的 SDK（契约面已冻结，见 `docs/api_contract_v0.1.0.md`） |  170 KB | `610e5d88ad87f63c…` |
| `modelshelf-fixture-alpha-0.1.0-beta.6.apk` | 夹具 A（模拟业务 App） |  127.5 MB | `276b56d9f6a1673b…` |
| `modelshelf-fixture-beta-0.1.0-beta.6.apk` | 夹具 B（模拟另一个业务 App，签名与 A 不同） |  127.5 MB | `a0f70b5f74c89dc0…` |
| `modelshelf-fixture-gamma-0.1.0-beta.6.apk` | 夹具 C（第四个签名，验证多 App 共存） |  127.5 MB | `275376788cab77bd…` |

三份 APK 分别用 `CN=ModelShelf Manager`、`CN=ModelShelf Fixture Alpha`、`CN=ModelShelf Fixture Beta` 三张证书签名，可以自己复核：

```bash
apksigner verify --print-certs modelshelf-manager-0.1.0-beta.6.apk
```

> 版本号：四份 APK 都是 `versionName=0.1.0-beta.6`、`versionCode=100`（`0*10000 + 1*100 + 0`，与本仓库的版本约定一致）。

## 二、这一版包含什么、不包含什么

**包含**：共享目录授权与探测、跨进程文件锁、断点续传、失败指数退避、暂停/继续、故障恢复、内容完整性校验、只读加载（FD 直读）、旧目录导入、诊断报告、六页管理界面、两个独立签名的验收夹具。

**不包含**：真实业务 App 的接入与联调、生产 HTTPS 端点、真实模型清单（现在是按体积合成的等价包，只用于验证存储与传输链路）、Android 14 以下版本的实测。

## 三、安装

要求：Android 8.0（API 26）以上，**实测环境是 Android 14**。建议准备一台可以随意折腾的设备，因为试用过程中会写入约 600 MB 文件。

**方式一（工程师，推荐，能完整走通下载）**

```bash
adb install -r modelshelf-manager-0.1.0-beta.6.apk
adb install -r modelshelf-fixture-alpha-0.1.0-beta.6.apk
adb install -r modelshelf-fixture-beta-0.1.0-beta.6.apk
adb install -r modelshelf-fixture-gamma-0.1.0-beta.6.apk

# 本机起一个模型服务端（模型由 scripts/gen_models.py 生成，约 1.5 GB）
python3 scripts/mock_server.py --models models --port 8080 --log /tmp/server.jsonl &
adb reverse tcp:8080 tcp:8080
```

两个夹具的下载地址固定为 `http://127.0.0.1:8080`，必须靠 `adb reverse` 打通；管理 App 的「传输」页有可编辑的服务端地址，若同一 Wi-Fi 下有人起了服务端，也可以直接填 `http://<那台机器的 IP>:8080`。

**方式二（非工程师，只能看界面与诊断）**

直接把三个 APK 拷到设备上点开安装。管理 App 可以完成目录绑定、列表查看、校验、删除、诊断导出的全部**本地**操作；不架服务端时下载走不通，这是预期行为，不是故障。

## 四、五分钟试用路径

装好管理 App 后：

1. 首次启动会引导选目录。建议在 `Documents` 下新建 `ModelLibrary` 再选它；系统会问「是否允许访问」，点允许。
2. 回到「存储位置」页，应显示 `AVAILABLE · SHARED_TREE · ModelLibrary`。这一步拿到的授权是持久授权，重启设备仍然有效。
3. 进「传输」页，选 `embedding-large`，点开始下载。440 MB 在测试机上约 2 分 30 秒。
   下载到一半可以点「暂停」：界面会显示已写入的字节，此时服务端不再收到请求；点「继续」会从断点续传，不会从头开始。
4. 下载完成后「模型列表」页应出现 `✓ 就绪 439 MiB`。
5. 打开夹具 A，它启动时会自动打开同一个库，日志与界面应显示 `status=AVAILABLE kind=SHARED_TREE`。
6. 在夹具 A 上点「读 440MB」：应输出 `readBytes=1048576 digest1M=… fdSeekable=try`——这是**直接读文件描述符**，没有整包复制。
7. 打开夹具 B，点「下载 440MB」：应当**秒回**，`network=0`。这就是这一版想证明的事：第二个 App 没有重新下载。
8. 回夹具 A 点「持句柄20秒」，这 20 秒内在管理 App 上点「删 440MB」：应被拒绝并显示 `BUSY`。句柄释放后再删，应当成功。

12. 管理 App「传输」页：点「开始下载」后先出现确认区，确认前服务端 0 请求；勾「仅 Wi-Fi 下载」会拒绝移动网络。再点「暂停」「继续」验证断点续传。
13. 管理 App「诊断」页：点「运行诊断并导出报告」，再点「读取各 App 探针」——应当同时看到夹具 A、B、C 与管理 App 自己的探针（同一目录 probeId 相同）。
14. 夹具 A 点「路径引擎读150MB」：应打印 `pathCache … reused=false` 与 `pathRead … readBytes=1048576`，再点一次变 `reused=true`；共享目录大小不变（beta.5 新增）。
15. 夹具 A 点「双句柄」：同一进程同时打开两个模型句柄，应打印 `handles result=PASS`；这是 beta.2 修掉的合法用法。

想更进一步验证隔离性：在夹具 B 上点「撤销授权」，然后点「显式共享库」——它应当报 `AUTH_REQUIRED`，而夹具 A 依然能正常读。这说明授权是按 App 隔离的，一个 App 撤销不影响另一个。

## 五、验收结论

A01–A20 共 20 条，全部在真机（Redmi K60 Ultra / Android 14）上跑通，每条都有 `result.json` 与原始日志摘录。挑几条最能说明问题的：

| 验收项 | 结论 |
| --- | --- |
| A02 第二个 App 复用零网络 | `network=0`，服务端 0 字节，耗时 86 ms |
| A16 单份实体 + FD 直读 | 共享目录 590.7 MiB、App 私有目录 0 KiB；1 MiB 读取 `fdSeekable=try` |
| A07 两 App 并发下载 | 两个 App 同时 ensure，服务端共送出 157,291,226 字节（≈1× 包体），只产出一个 READY |
| A08 续传 | 传输中杀掉进程，另一个 App 从 `resumedFrom=9437184` 接着下完 |
| A09 服务端故障 | 坏 206 → `TRANSFER_FAILED`；内容被篡改 → `HASH_MISMATCH`；两种都不会产出 READY |
| A12/A14 锁语义 | 持句柄时删除返回 `BUSY`；持锁进程被强杀后 3.5 秒内锁被内核释放 |

## 六、已知限制（请先知道，别当 bug 报）

1. **删除过程中磁盘 I/O 失败**（`CLEANUP_PENDING`）这条分支在本机 SAF 上无法注入，只有代码路径保证，没有真机证据。
2. **不支持的存储提供方 / 拔卡 / 同名目录** 三种状态未实测——测试机只有系统外部存储一个提供方。
3. **磁盘不足**（`INSUFFICIENT_SPACE`）未实测，测试机可用空间 700 GB 以上。
4. 本期只有 **3 个不同签名**（管理 App + 两个夹具）；PRD 里第 4 个业务签名随接入试点补齐。
5. **Android 14 以下**未实测；`minSdk 26` 只是编译约束。
6. 下载进来的模型是**合成数据**（按体积生成的确定性伪随机内容），能验证存储、传输、校验、并发，但不能拿来跑推理。

这些限制在 `docs/acceptance/README.md` 里逐条写明了原因，没有藏。

## 七、遇到问题怎么反馈

```bash
# 抓一次完整日志（把 <包名> 换成 com.modelshelf.manager 或 com.modelshelf.fixture.alpha）
adb logcat -d -s MANAGER:I FIXTURE:I > modelshelf.log
```

在管理 App 的「诊断」页点一次「运行诊断」，报告会写到 App 私有目录 `files/diagnostics/report-<时间戳>.json`，抓出来一起发：

```bash
adb shell run-as com.modelshelf.manager ls files/diagnostics
adb shell run-as com.modelshelf.manager cat files/diagnostics/<报告文件名> > report.json
```

报告里只有不透明目录标识（`opaqueRootId`），不含真实路径与 URI 原文，可以直接外发。

## 八、接入试点需要贵方提供

1. **业务 App 包名与最低支持版本**（计划接入 4 个）。
2. **真实模型清单**：模型标识、版本、每个文件的路径/大小/SHA-256、entry 文件、引擎名称与版本、所需 ABI。
3. **模型下载端点**：生产环境 HTTPS 地址；若需要鉴权，说明鉴权方式（当前 `ModelSource` 已预留 manifest 地址与 digest 两个字段）。
4. **默认目录品牌名**：现在是 `Documents/ModelLibrary`，如需改成 `Documents/<贵方品牌>`，这是一处常量。
5. **网络默认策略**：移动网络下是否允许下载、是否要求充电时下载（默认都允许，可配）。

拿到前四项即可开工，会做一次真实的端到端接入联调，并把 A01–A20 在真实模型上重跑一遍；
兼容缓存预算（§9.1 第五项）在真实模型接入后按 `docs/inputs_request_v0.1.0.md` 的测量表确定。

## 九、回执模板

方便我们统计，试用后回一行即可：

```
设备型号 / Android 版本：
安装是否成功：管理 App / 夹具 A / 夹具 B / 夹具 C
目录绑定是否成功（显示 SHARED_TREE）：
下载 440MB 耗时：
夹具 B 复用是否 network=0：
遇到的问题（附日志或诊断报告）：
```

---

产物与代码在同一仓库，tag `v0.1.0-beta.6`；所有验收证据在 `docs/acceptance/evidence/`，可复跑：`python3 scripts/acceptance/run_case.py --all`。
