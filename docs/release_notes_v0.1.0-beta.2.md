> **本版本已被 v0.1.0-beta.3 取代**（传输退避与暂停/续传），产物保留在 `dist/v0.1.0-beta.2/` 仅供对照。

# ModelShelf v0.1.0-beta.2 内测发布说明

发布日期：2026-11-26　版本号：`versionName=0.1.0-beta.2`，`versionCode=100`
（`versionCode` 仍按 `major*10000 + minor*100 + patch` 计算，beta 序号不计入；本次是 beta.1 的修复重建）

## 相对 beta.1 的变化

**唯一的功能改动：共享读锁的进程内引用计数（PRD §5.1.3）。**

- 修复前：同一个 App 第二次 `openModel` 同一个包会抛 `OverlappingFileLockException`，
  被收敛成 `BUSY`——「同时用两个模型句柄」这种合法用法直接失败。
- 修复后：同进程的共享读锁复用同一把底层 `FileLock` 并引用计数，关闭任意一个句柄不影响其余，
  最后一个关闭才真正释放；排他锁仍单持有者，`delete` 继续返回 `Busy`。
- 覆盖版本号：SDK `SdkContract.SDK_VERSION` 同步为 `0.1.0-beta.2`，诊断报告里的 `sdkVersion` 随之变化。

**验证**（release 产物，真机 Android 14）：

| 用例 | 结论 |
| --- | --- |
| A22（新增） | 第二个句柄打开成功 → 关闭其一后另一个仍可用 → 全部关闭后可重开 |
| A12 回归 | 持句柄期间删除 `Busy`，释放后删除成功并可重下 |
| A07/A14 回归（debug 构建） | 单传输不变量与进程死亡释放锁均未回退 |
| `./gradlew check` | 绿 |

A22 是本次为锁改动新增的补充回归，不属于 PRD 原有 A01–A20；证据见 `docs/acceptance/evidence/A22/`。

## 产物

`dist/v0.1.0-beta.2/`（`SHA256SUMS` 同目录）：

| 文件 | 说明 | SHA-256 |
| --- | --- | --- |
| `modelshelf-sdk-0.1.0-beta.2.aar` | 接入方依赖的 SDK | `446c16b68cc3e76df6789ee56293426af60275fe25305b6162a54d67d4adcb5b` |
| `modelshelf-manager-0.1.0-beta.2.apk` | 中心管理 App | `123313bb948694a1f0565588975cd17767af4dfcaebf2362376cfcc055ce4704` |
| `modelshelf-fixture-alpha-0.1.0-beta.2.apk` | 夹具 A | `a4bc325dd6bc983cea7d760a9312c38127815214be8bfcd1bf7e570d3e6a4e04` |
| `modelshelf-fixture-beta-0.1.0-beta.2.apk` | 夹具 B | `54ae6b96317d1639c23d0b977ed575546bef9e06189f6eeaa4fff5f54d592f67` |

三份 APK 内嵌 `versionName=0.1.0-beta.2` / `versionCode=100`（`aapt2 dump badging` 可复核），
签名与 beta.1 相同（工厂钥匙未变）：

| APK | 证书 DN | 证书 SHA-256 |
| --- | --- | --- |
| manager | `CN=ModelShelf Manager` | `6d80e5e441d23928…` |
| fixture-alpha | `CN=ModelShelf Fixture Alpha` | `0dcab51cf5c3ad83…` |
| fixture-beta | `CN=ModelShelf Fixture Beta` | `7c56155a0cbafdd0…` |

## 复现

```bash
./gradlew :sdk:assembleRelease :app-manager:assembleRelease \
          :fixtures:alpha:assembleRelease :fixtures:beta:assembleRelease
python3 scripts/gen_models.py                    # 生成合成模型（1.5GB，可复现）
python3 scripts/mock_server.py --port 8080 --log docs/acceptance/evidence/logs/server.jsonl &
adb reverse tcp:8080 tcp:8080
adb install -r dist/v0.1.0-beta.2/modelshelf-manager-0.1.0-beta.2.apk
python3 scripts/acceptance/run_case.py A22 A12 A07 A14
```

## 已知限制

与 beta.1 相同，见 [内测邀请](invitation_v0.1.0-beta.16.md) 与 [验收索引](acceptance/README.md)：
模型是合成数据（不能跑真实推理）、Android 14 以下未实测、A10/A13/A15 的低磁盘与注入类场景降级记录、
A20 只有 3 个签名。
