# 0.1.2 代码质量审查（为 0.1.3 准备）

审查对象：`main` @ `aabba50`（`v0.1.2`）。审查日期：2026-12-08。

## 一、门禁基线

| 项 | 结果 |
| --- | --- |
| `./gradlew clean check :core:jar :sdk:assembleRelease` | BUILD SUCCESSFUL（287 tasks） |
| 单测 | 随 `check` 全绿，0 失败 |
| 公开 API | `verify_public_api.py --core-jar core-0.1.2.jar` → 与基线完全一致（1809 行） |
| 消费方 | `check_consumer.sh 0.1.2` → APK 3,296,692 字节 |
| lint | error 0；warning 集中在 `UseKtx`、`AutoboxingStateCreation`、图标圆角等风格项 |

结论：**可以在此之上开 0.1.3**；没有阻断级结构问题。

## 二、发现与处置

| 编号 | 级别 | 位置 | 问题 | 处置 |
| --- | --- | --- | --- | --- |
| AUD13-01 | P1 | `sdk/.../store/PrivatePathStore.kt:62,64` | `createFile()` 两次 `stat(path)!!`：文件被外部删除或并发改名时抛 NPE，穿透为未捕获异常 | **已修**：`statOrFail()` 抛 `IO_ERROR("文件刚创建就消失了：…")` |
| AUD13-02 | P1 | `sdk/.../TransferEngine.kt:515` | `queryReady()` 对 `JsonDocuments.read(...)!!`：清单被删时 NPE 被 `runCatching` 吞成 `false`，错误语义不可见 | **已修**：显式判空返回 `false` |
| AUD13-03 | P1 | 5 处文档 | 链接指向已删除的旧文档：beta.7/beta.8 completion → beta.15、`inputs_request` → beta.3、beta.2 notes → invitation beta.16、README → `prd_completion_v0.1.0.md` | **已修**：统一指向 `prd_completion_v0.1.0-beta.20.md` / `invitation_v0.1.0-beta.20.md` |
| AUD13-04 | P2 | `TransferEngine.kt:75,403` | `suspend ensure` 内 `Thread.sleep`（锁轮询 300ms、退避切片 100ms），阻塞协程线程 | 接受：公开契约要求调用方 `Dispatchers.IO`；0.2 再改 `delay`，需引入作用域，收益小于风险 |
| AUD13-05 | P2 | sdk/app-manager | `catch (Exception)` 与 `runCatching` 共 131 处 | 抽查均为「失败→稳定错误码/诊断」，未发现静默成功；0.1.3 只对新增代码要求写注释说明降级 |
| AUD13-06 | P3 | 测试代码 | `!!` 多处（`SharedLockRegistryTest` 等） | 记录：只影响可读性，不改 |
| AUD13-07 | P2 | 全模块 | lint warning：`UseKtx`、`AutoboxingStateCreation`、`LockedOrientationActivity`（夹具）等 | 0.1.3 清 `UseKtx` 与装箱；夹具项保持 |
| AUD13-08 | P3 | `samples/consumer` | 依赖根 `buildscript` 提升 Kotlin 2.4.21 才可编译（AGP 9 内置版本读不了元数据） | 已写进 `compat_matrix`；0.1.3 观察 AGP 更新后是否可移除 |

| AUD13-09 | P0 | `sdk/.../TransferEngine.kt:462` | `commit()` 见到 `ready.json` 就早退，清单被删时会把「下载完但未发布」误当成功，且留下 staging。A69 回归首次运行即暴露 | **已修**：只有「ready + 清单且 contentId 一致」才早退，否则删 ready 当半成品重建；A69 通过 |

## 三、0.1.3 建议顺序

1. **数据正确性**：审计修复后补一条回归（清单在 `queryReady` 与 `read` 之间被删，`ensure` 应重新下载而非误判已就绪）。
2. **文档一致性**：链接检查脚本化（`scripts/check_doc_links.py`），进 CI。
3. **风格清理**：`UseKtx`、装箱告警；不碰业务逻辑。
4. **体验项**：pathFor 复制进度已接管理 App；后续可加取消。
5. **继续等外部输入**：§9.1 五项里仍缺 4 项，阶段 3/4 不启动。

| AUD13-10 | P1 | `SafeModelLibrary.queryRaw` | 缺清单/缺发布标记都报 `HASH_MISMATCH`，接入方无法区分「被删」与「内容不符」 | **已修**：细分 `MODEL_MISSING` + 两种 message；A70 通过（Ready → 缺清单 Broken → 自愈 → 缺 ready Broken → 自愈） |

| AUD13-11 | P3 | `app-manager` lint | `UseKtx`/`AutoboxingStateCreation` 已清零；`MonochromeLauncherIcon` 已补；`mipmap-anydpi-v26` 合并进 `anydpi`（minSdk 26）；`IconLauncherShape` 与 `OldTargetApi` 在 `app-manager/lint.xml` 里按理由忽略；`DataExtractionRules` 剩 1 条（`allowBackup=false` 时的冗余提示），保留告警不抑制 | 已处理/记录 |

## 四、已知边界

- 本机 MIUI 不允许 shell 授予 `MANAGE_EXTERNAL_STORAGE`，全盘路径分支由单测覆盖。
- 合成模型与真实模型的性能结论只在 `docs/engine_measurement_v0.1.0.md` 的机型上成立。
