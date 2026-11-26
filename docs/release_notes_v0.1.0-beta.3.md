# ModelShelf v0.1.0-beta.3 内测发布说明

发布日期：2026-11-26　版本号：`versionName=0.1.0-beta.3`，`versionCode=100`
（`versionCode` 仍按 `major*10000 + minor*100 + patch` 计算，beta 序号不计入；本次是 beta.2 的功能增补）

## 相对 beta.2 的变化

**两件事：失败退避与暂停/续传（PRD §5.2）。**

1. **指数退避**：`RetryPolicy(initialDelayMillis=1000, multiplier=2.0, maxDelayMillis=30000, maxAttempts=5)`，
   曲线 1s→2s→4s→8s→16s→30s 封顶；`TransferPolicy.retry` 可覆盖。不可重试的错误（空间不足、哈希不符、
   内容标识不符等）不进入退避。
2. **暂停/续传**：`TransferControl.pause()/resume()`，暂停落在 128 KiB 缓冲区边界，先落检查点再返回
   `EnsureResult.Paused(ref, bytesWritten, totalBytes)`；下次 `ensure` 从断点续传。**暂停状态只在进程内**，
   进程被杀后靠检查点恢复（A08 覆盖）。
3. **顺带修的缺陷**：服务器返回 `Content-Range` 起点不符时，之前会按可重试错误退避，重试过程中检查点被重置，
   最终用全量 200 把「服务器违约」悄悄掩盖；现在显式 `retryable=false`，直接 `TRANSFER_FAILED`。

夹具与管理 App 的传输页都加了「暂停 / 继续」。继续的语义是**重新发起 `ensure`**，控制位本身不会唤醒已返回的调用。

## 验证（release 产物，真机 Android 14 / arm64-v8a）

| 用例 | 结论 | 关键事实 |
| --- | --- | --- |
| A23（新增：暂停与续传） | 通过 | `Paused 18874368/461373440`；暂停 4 秒服务端 0 字节；`resumedFrom=18874368`，只补送 442 MB |
| A07 并发单传输 | 通过 | 服务端共送出 157,291,226 字节（≈1×），单一 READY |
| A08 跨进程续传 | 通过 | `resumedFrom=9437184` |
| A09 四种服务端故障 | 通过 | 坏 206 → `TRANSFER_FAILED`；哈希不符 → `HASH_MISMATCH` |
| A12 持句柄删除 | 通过 | 先 `Busy`，句柄释放后 `Deleted` |
| A14 进程死亡释放锁 | 通过 | force-stop 后 3.5–4.7 秒另一进程拿到锁 |
| A02 / A22（release 冒烟） | 通过 | 复用 `network=0 elapsedMs=95`；同进程双句柄 PASS |

`./gradlew check` 绿（单测 + lint）。验收证据见 `docs/acceptance/evidence/A23`，总表见 `docs/acceptance/README.md`。

## 产物

`dist/v0.1.0-beta.3/`：

| 文件 | 用途 | 大小 | SHA-256 |
| --- | --- | --- | --- |
| `modelshelf-sdk-0.1.0-beta.3.aar` | 接入用 SDK | 121 KB | `7d49df163c4fd9f3072f07cdd79c3a375cc7bb997f9f8996677b29bbbf393b93` |
| `modelshelf-manager-0.1.0-beta.3.apk` | 中心管理 App | 1.6 MB | `4da6769321129fe3da70e912bf07d6016c0de3aa4a7751888643602b63bfaa94` |
| `modelshelf-fixture-alpha-0.1.0-beta.3.apk` | 夹具 A | 1.4 MB | `9af0bd085898ba59f28956c2e64399a4aeb40689f41c42000e035ad58daf355e` |
| `modelshelf-fixture-beta-0.1.0-beta.3.apk` | 夹具 B（另一签名） | 1.4 MB | `08c0994fba91c91857325b622155652172fcf10f2509874d6a5a60ebfce1d5da` |

签名（与 beta.2 相同，可就地覆盖安装）：

- Manager：`CN=ModelShelf Manager`，`SHA-256 6d80e5e441d239285e841d0701cf358435565428ccbfc9423cc739939005a4f7`
- Fixture Alpha：`CN=ModelShelf Fixture Alpha`，`SHA-256 0dcab51cf5c3ad83f0f974fdc45a922269300acebdfc54c58e3df768b9372e5b`
- Fixture Beta：`CN=ModelShelf Fixture Beta`，`SHA-256 7c56155a0cbafdd071cb0a5462c853d27ad02dc4e04192f37af80ec0b1ff8f0f`

## 复现

```bash
cd dist/v0.1.0-beta.3 && shasum -a 256 -c SHA256SUMS
adb install -r modelshelf-manager-0.1.0-beta.3.apk
adb install -r modelshelf-fixture-alpha-0.1.0-beta.3.apk
adb install -r modelshelf-fixture-beta-0.1.0-beta.3.apk
python3 scripts/mock_server.py --models models --port 8080
adb reverse tcp:8080 tcp:8080
python3 scripts/acceptance/run_case.py A23 A07 A08 A09 A12 A14
```

## 已知限制（相对 beta.2 不变，新增一条）

1. A13 删除期 I/O 错误无法在真机注入；A15 非系统提供方/拔卡/同名目录未实测；A10 低磁盘未触发；
   A20 只有 3 个签名；Android 14 以下未实测。
2. 模型仍是合成数据（可下载、可校验、可 FD 直读，但不能跑推理）。
3. **新增**：暂停只在进程内；App 被杀后不会自动续传，需要重新 `ensure`；后台传输仍未实现。

## 取代关系

本文取代 `docs/release_notes_v0.1.0-beta.2.md`；beta.2 的产物与哈希保留在 `dist/v0.1.0-beta.2/` 供对照。
