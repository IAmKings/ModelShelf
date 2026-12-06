# AGENTS.md — ModelShelf 工作约定

面向在本仓库工作的智能体与协作者。产品需求见 `docs/Android_Shared_Model_Library_PRD_v1.0.md`。

## 这是什么

Android 共享模型库：一个 Kotlin SDK（`:sdk`，AAR）+ 一个中心管理 App（`:app-manager`）。
业务 App 通过 SDK 把模型下载到**用户授权的 SAF 共享目录**，多个不同签名的 App 读同一份
已发布实体（`packages/<packageDigest>/`），因此 440MB 级 embedding 与 150MB 级语音模型
只需要在设备上存在一份。

## 模块

| 模块 | 类型 | 职责 |
| --- | --- | --- |
| `:core` | Kotlin/JVM | 内容标识（RFC 8785 规范化 + SHA-256）、状态与错误模型、协议常量 |
| `:design` | Android Library | Native 风格 Token 与基础组件；界面只从这里取色值/圆角/字号 |
| `:sdk` | Android Library | 目录授权与探测、共享/私有存储、续传下载、并发协调、完整性校验、只读加载、本地兼容缓存、旧文件导入、诊断 |
| `:app-manager` | Android App | 中心管理 App：存储位置配置、模型列表、下载/校验/删除、诊断报告 |
| `:fixtures:alpha` `:fixtures:beta` `:fixtures:gamma` | Android App | 三个**独立签名**的验收夹具，模拟真实业务 App |
| `:testing` | Android Library | 合成模型生成器与验收辅助，不进入发布依赖图 |

## 构建与验证

```bash
./gradlew :core:test                 # 纯 JVM 单测（内容标识、状态机）
./gradlew :sdk:assembleRelease       # AAR
./gradlew :app-manager:assembleRelease
./gradlew check                      # 全量：单测 + lint
./gradlew :sdk:connectedDebugAndroidTest   # 真机 instrumented（需设备在线）
```

工具链固定为 Gradle 9.9.2 / AGP 9.5.2 / Kotlin 2.4.21 / JDK 21（编译目标 Java 17），
版本一律走 `gradle/libs.versions.toml`，**禁止动态版本与未锁定依赖**。

## 硬约定

- **提交标题必须含中文**：`.githooks/commit-msg` 强制，克隆后执行
  `git config core.hooksPath .githooks`。
- **版本号**：`versionName = major.minor.patch[-通道]`；`versionCode = (major*10000 + minor*100 + patch) * 10 + 通道位`，通道位 beta=0 / rc=1 / 正式=2（`0.1.0` → 1002，`0.1.0-beta.20` → 100）。由 `scripts/package_release.sh` 计算。
- **签名**：从根目录 `keystore.properties` 读取（不入库）。缺失时产出**未签名**产物，
  绝不静默回落到 debug 证书；验收夹具使用与业务 App、管理 App 都不同的钥匙。
- **不做静默降级**：任何「本以为共享、其实私有」「本以为校验过、其实没校验」的路径，
  必须返回稳定错误码或在诊断报告里明确标注，不允许静默成功。

## 品牌

应用图标与 App 内标志都来自 `icons/`（源文件在仓库根，落地资源在
`app-manager/src/main/res/mipmap-*` 与 `drawable/ic_modelshelf_mark.xml`）。改图标只改 `icons/`
再整目录合并，不要在应用里另画一版；规则见 `docs/brand.md`。

## 代码约定

- 存储契约以 `docs/Android_Shared_Model_Library_PRD_v1.0.md` 为准，尤其是 §4 数据模型、
  §4.2 目录布局、§5 互斥与恢复；偏离必须在 `.trellis/tasks/*/design.md` 里写明理由。
- JSON 解析用 Android `org.json`；JVM 侧写入手写 RFC 8785 规范化输出，不引第三方序列化库。
- 网络用 `HttpURLConnection`，Range/If-Range 由它原生支持，不引 HTTP 客户端库。
- 无 DI 框架，手写装配；`:sdk` 对外只暴露 `ModelLibrarySdk` 与 `ModelLibrary` 两个契约面。
- 单测覆盖纯逻辑；凡涉及 SAF/FUSE/FileLock/进程生死的行为，一律用真机 instrumented 用例
  或 `scripts/acceptance/` 下的宿主驱动脚本取证据，**不以 JVM 模拟代替**。

## 验收证据

`docs/acceptance/` 保存 A01–A62 的证据索引，每条含：执行命令、结果摘要、日志摘录、
已知限制。没有证据的验收项不得标记通过。
