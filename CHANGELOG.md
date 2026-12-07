# 变更记录

## 0.1.0（2026-12-07）

首个正式版。公开 API 冻结，`versionCode` 定为 `1002`。

- 新增：`pathFor()` 按子集复制与进度、`cache()` 体积默认策略、多库注册表、共享模型策略、库身份冲突的结构化确认、`RequiresIdentityConfirmation`。
- 修正：超长暂存自愈；`verify()` 对损坏清单报 `IO_ERROR`；SAF 外部删除后的查询容错。
- 变更：`Auto` 无共享授权时不再静默落到私有目录，改为 `AUTH_REQUIRED`。
- 验收：59 条真机用例全绿，见 `docs/acceptance/README.md`。

# Changelog

本项目遵循 [Semantic Versioning](https://semver.org/lang/zh-CN/)。0.x 期间 API 只增不改，
破坏性变更只在主版本提升时发生。

## [0.1.0] - 2026-12-07

首个正式版本。相对 `0.1.0-beta.20` 无功能变更，补齐发布物料与一处错误分类。

### 新增

- 共享模型库 SDK（AAR）：SAF 目录授权、内容标识（RFC 8785 + SHA-256）、库锁/包锁、续传下载、
  多源切换、Bearer 鉴权、完整性校验、只读句柄（FD/流/路径）、本地兼容缓存、旧目录导入、
  库策略（镜像偏好/默认版本）、多库注册表、诊断探针、遥测（默认关闭）。
- 中心管理 App：六页 Native 风格界面、深浅色三态、应用内更新（ReleaseKite 0.2.0 + 显式镜像）、
  下载确认/暂停/队列/后台前台服务、模型详情与跨 App 进度、策略编辑、库根管理、诊断报告。
- 验收：A01–A20、A22–A62 共 61 条真机用例，证据在 `docs/acceptance/evidence/`。
- 接入就绪包：`samples/consumer` 独立消费方工程、接入指南、兼容矩阵、安全评审材料。
- CI：`check` + `consumer` 门禁；tag 触发 Release（自动打包 core/sdk/manager）。
- 许可：MIT + 第三方声明。

### 变更

- `versionCode` 规则改为 `base * 10 + 通道位`（beta=0 / rc=1 / 正式=2）。
  `0.1.0` 的 code 为 1002，高于所有 beta（100），升级链不再并列。
- `StorageSelection.Auto` 在没有持久授权时返回 `AUTH_REQUIRED`，不再静默落私有目录。
- `LibraryOpen` 新增 `RequiresForeignConfirmation` / `RequiresIdentityConfirmation`，
  并提供 `openWithConfirmation` 一站式处理。

### 修复

- `verify()` 对「清单存在但无法解析」误报 `MODEL_MISSING`，改为 `IO_ERROR`。
- SAF 目录被外部删除后查询抛 `IllegalArgumentException`，改为视为不存在。
- `Content-Range` 起点不符不再可重试（避免坏 206 被当成断点续传）。

### 已知限制

见 `docs/acceptance/README.md` 的 29 条与 `docs/compat_matrix.md`；其中影响接入的主要是：
`/proc/self/fd` 在 SAF 上不可重开（用 `nativeFd()`/`nativeStream()`）、全盘零拷贝需接入方自行申请
`MANAGE_EXTERNAL_STORAGE`、targetSdk 仍为 35。
