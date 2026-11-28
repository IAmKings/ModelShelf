# ModelShelf v0.1.0-beta.6 内测发布说明

发布日期：2026-11-28　基于提交：本文件所在提交　tag：`v0.1.0-beta.6`

## 这一版改了什么

1. **兼容缓存默认策略按体积生效**：新增 `ModelLibrary.cache(ref)`，模型大于 64 MiB 且「可用空间 10% 装得下一个模型」时才复制；
   上限取 `min(2 × 模型字节, 可用空间 × 10%)`，TTL 7 天；否则返回 `CacheResult.Disabled`，一个字节都不写。
   依据是 `docs/engine_measurement_v0.1.0.md` 的真实引擎测量（239 MB 模型无法 fd 读进内存，小模型缓存收益可忽略）。
2. **显式策略不变**：`cache(ref, policy)` 行为与 beta.5 完全一致，接入方可以继续手写 `CachePolicy`。
3. **夹具布局修复**：新增按钮曾被插进带 `weight(1f)` 的 Row 内部，导致「缓存小包 / 遥测自检 / 引擎测 / 默认缓存判定」宽度归零、不可点击。

## 验收

| 用例 | 结果 |
| --- | --- |
| A38 默认策略 | `smoke-tiny result=Disabled`；`sensevoice result=Ready bytes=239233841 reused=false` → 再次 `reused=true`；缓存目录只有 `319459fd…` |
| A33 显式策略回归 | `reused=false` → `reused=true`，87 KiB |
| A36 路径引擎通路 | 复制一次 `copyMs=449`、复用 `copyMs=137`；两次读 1 MiB；共享库前后 `860750848` 字节 |

beta.6 debug 构建上跑完整回归 **36/36 通过**（A01–A20、A22–A38，日志 `/tmp/regress8.log`），证据在 `docs/acceptance/evidence/`。
release 包在真机上抽查：四份 APK 安装成功、`versionName=0.1.0-beta.6`、夹具 A `open … status=AVAILABLE kind=SHARED_TREE`、
点击「默认缓存判定」不崩溃（当时 mock 服务端未启动，日志为 `result=SKIPPED reason=no_index`，属预期）。

## 产物（`dist/v0.1.0-beta.6/`）

| 文件 | 是什么 | 大小 | SHA-256 |
| --- | --- | --- | --- |
| `modelshelf-sdk-0.1.0-beta.6.aar` | SDK（AAR） |  170 KB | `610e5d88ad87f63c43ec2951a0effb28d4affb2557ee09b992035d1deb962d85` |
| `modelshelf-manager-0.1.0-beta.6.apk` | 中心管理 App |  1.6 MB | `9d0ea5ddccbd30cbd225abc3498e591e8b44b6ff4e80902867294150a4352bee` |
| `modelshelf-fixture-alpha-0.1.0-beta.6.apk` | 夹具 A |  127.5 MB | `276b56d9f6a1673b355bbc0347e1723276eeb08e3f526f34651f95041fcf2eb6` |
| `modelshelf-fixture-beta-0.1.0-beta.6.apk` | 夹具 B |  127.5 MB | `a0f70b5f74c89dc017044af631b2aeb976003db25f502a889dbee0b7e8ed1b0b` |
| `modelshelf-fixture-gamma-0.1.0-beta.6.apk` | 夹具 C |  127.5 MB | `275376788cab77bd220cd6a0147085ca8f4b9c9c424e7ba6376a2e89bcf756f0` |

`versionCode=100`、`versionName=0.1.0-beta.6`（四份 APK 均经 `aapt2 dump badging` 核对）。
三把测试签名未变：Manager `6d80e5e4…`、Alpha `0dcab51c…`、Beta `7c56155a…`、Gamma `4cd947a5…`。

## 已知限制（新增）

- 缓存默认策略的 64 MiB 阈值与「10% 可用空间」来自单机型测量（Xiaomi 23078PND5G / Android 14）。
  第二台机型与业务真实模型的基线仍在 `docs/inputs_request_v0.1.0.md` 等待业务方输入。
- release 包不可 `run-as`，A33/A36/A38 的文件系统断言以 debug 构建证据为准，release 只验日志与版本。

## 复现

```bash
./scripts/gen_models.py --force          # 合成模型（约 1.5 GB）
python3 scripts/gen_real_models.py       # 真实模型（需 Sonlet 仓库在旁）
python3 scripts/mock_server.py --models models --port 8080 &
adb reverse tcp:8080 tcp:8080
adb install -r dist/v0.1.0-beta.6/modelshelf-fixture-alpha-0.1.0-beta.6.apk
python3 scripts/acceptance/run_case.py A38 A33 A36
```
