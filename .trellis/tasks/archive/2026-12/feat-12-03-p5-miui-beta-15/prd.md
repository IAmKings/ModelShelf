# PRD：补全 MIUI 说明并发布 beta.15

## 背景

P4（全盘权限零拷贝）的映射逻辑已完成并有 JVM 单测，但真机验收只覆盖了「未授权回落」分支——
测试机 MIUI 拒绝 `adb shell appops set MANAGE_EXTERNAL_STORAGE allow`。这条限制目前只有一句
「MIUI 拒绝」，接入方无法判断：是 SDK 的问题、手机的问题，还是自己少做了哪一步。

同时 beta.14 之后合入了 HF 清单生成器、镜像回落、鉴权头、全盘零拷贝，需要一次版本收口。

## 目标

1. 把 MIUI/`appops` 限制写清楚：现象、原因、可验证的手动步骤、对 SDK 行为的影响、未覆盖范围。
2. 发布 `v0.1.0-beta.15`：版本号、发布说明、README、PRD 完成情况同步，tag 触发 GitHub Release。

## 非目标

- 不改 SDK 行为、不加权限声明；`MANAGE_EXTERNAL_STORAGE` 仍由接入方自行声明与申请。
- 不做多品牌 ROM 兼容矩阵（本机只有 MIUI 一台）。

## 交付

| 项 | 内容 |
| --- | --- |
| `docs/all_files_permission.md` | 新增：权限归属、`appops` 失败现场与原因、手动验证步骤（Settings 与 Intent）、SDK 侧判定逻辑、未覆盖范围、Play 政策提醒 |
| `docs/acceptance/README.md` | 限制 28 改为指向上面文档，并补「A55 覆盖什么/没覆盖什么」 |
| `docs/integration_guide.md` §16 | 加一段接入方可执行的检查清单 |
| `docs/hf_mirror_and_all_files_plan.md` | P1–P5 状态标完成 |
| 发布 | 7 处版本号 `0.1.0-beta.15`、`docs/release_notes_v0.1.0-beta.15.md`、README/PRD 完成情况改名、beta.14 标「已被取代」 |

## 验收

- `./gradlew check` 绿；`verify_public_api.py` 与 1554 行基线一致。
- `dist/v0.1.0-beta.15/` 三件 + `SHA256SUMS`，`aapt2` 显示 `versionName=0.1.0-beta.15`。
- tag 推送后 release 工作流成功，资产无夹具；`dist` 与 Release 同步并 `shasum -c` 通过。
- 新文档里每条判断都有命令或日志支撑，不含「可能/大概」式结论。
