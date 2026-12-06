# 0.1.0 代码质量审查报告

审查对象：`main` @ `2a8bb29` + 本地未提交修复（`isShrinkResources`、AUD-01）。
审查任务：`.trellis/tasks/feat-12-07-0-1-0`。

## 1. 门禁基线

| 项 | 命令 | 结果 |
| --- | --- | --- |
| 全量构建 | `./gradlew clean check` | 通过（262 tasks） |
| 单测 | 同上 | 108 个用例，0 失败 |
| Release 产物 | `:core:jar :sdk:assembleRelease` | 通过 |
| 公开 API | `python3 scripts/verify_public_api.py` | 与基线完全一致（1700 行） |
| 消费方 | `./scripts/check_consumer.sh 0.1.0-beta.20` | 通过（1,675,021 字节） |
| 发布演练 | `./scripts/package_release.sh v0.1.0-rc.3` | 通过；versionCode=1001、签名 `cd1485c5…` |
| lint | `./gradlew check` | 0 error；warning 分布见 §3 |

## 2. 静态扫描

| 检查 | 结论 |
| --- | --- |
| `TODO/FIXME/XXX/HACK` | 代码与脚本中 0 条 |
| `catch (Throwable)` | 0 处 |
| 硬编码口令/令牌 | 0 处（验收常量 `test-token` 仅夹具） |
| 日志泄露 URI/路径 | 未发现；绑定目录只记录不透明 ID |
| 明文 HTTP | 仅三个夹具（mock 服务端）；manager 只放行 `127.0.0.1`/`localhost` |
| FD/流关闭 | `openFileDescriptor`/`openInputStream` 均在 `use` 或 `Handle.close()` 内；`close()` 幂等 |
| 外部存储删除容错 | `SafPathStore.queryOrNull` 把 `Missing file for …` 当作不存在（beta.17 已修） |

## 3. lint 警告（0 error）

- `app-manager` 19 条：`NotShrinkingResources`（**已修**：`isShrinkResources = true`）、`OldTargetApi`（targetSdk 35，见 AUD-03）、`DataExtractionRules`/`IconLauncherShape`/`MonochromeLauncherIcon`（提示级）、其余 `UseKtx`/装箱状态。
- `sdk` 2 条：`UsableSpace` 咨询——已用峰值估算 + 8 MiB 余量，保留。
- `testing` 6 条：夹具内部（`SetTextI18n`、`UseTomlInstead`），不进发布产物。
- 三个夹具各 4 条：同上。

## 4. 发现项

| 编号 | 级别 | 内容 | 处置 |
| --- | --- | --- | --- |
| AUD-01 | P2 | `verify()` 对「清单存在但无法解析」报 `MODEL_MISSING("清单缺失")`，把破坏说成缺失 | **已修**：清单文件存在时改报 `IO_ERROR("清单存在但无法读取或解析，目录可能已被破坏")` |
| AUD-02 | P2 | `TransferEngine` 的锁轮询与退避分片用 `Thread.sleep`，在 `suspend ensure` 中阻塞线程 | 接受：SDK 契约要求调用方在 IO 调度器调用；改 `delay` 需引入 scope，风险大于收益，写入 `api_contract` |
| AUD-03 | P2 | `targetSdk = 35`（compileSdk 37.1） | 接受：升级 targetSdk 需重跑全部 55 个用例；0.1.x 保持 35，0.2 再升，记录在 `compat_matrix` |
| AUD-04 | P3 | `SafPathStore.rename` 先删目标再改名，rename 失败会短暂丢目标 | 接受：只用于 `writeAtomic` 的替换路径，失败由调用方重写；写入注释 |
| AUD-05 | P3 | 夹具 `ProbeActivity` 在三个夹具里 `exported=true` | 接受：仅验收夹具，不进 Release 资产 |

## 5. 结论

- **无阻断项**：无数据错误、无锁泄漏、无凭证泄露、无公开 API 破坏、发布可复现。
- AUD-01 已在本次修复；AUD-02/AUD-03 为明确的已知取舍，已写入契约与兼容矩阵。
- 发布演练通过，正式版 versionCode 规则改为 `base*10 + 通道位`（详见 `docs/ci_and_release.md`）。
