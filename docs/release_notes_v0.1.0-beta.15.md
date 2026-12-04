# ModelShelf v0.1.0-beta.15

> **已被 `v0.1.0-beta.16` 取代**：更新依赖升级到 ReleaseKite 0.2.0，详见 `docs/release_notes_v0.1.0-beta.16.md`。

日期：2026-12-03

## 新增

- **HF 清单生成器** `scripts/gen_hf_manifest.py`：从 HuggingFace 仓库直接生成 ModelShelf 清单，
  LFS 文件用 `lfs.oid` 作 SHA-256、不下载；`urls` 自动带 HF 原址 + hf-mirror 备用。
- **镜像回落**：`models.policy.json` 的 `mirrors` 在失败（404/5xx/超时/长度或摘要不符）时接管，
  `preferMirror` 可以把它提到原址之前；默认只做回落。
- **鉴权头**：`ModelSource(headers=…)` 支持 `Authorization: Bearer`，用于 HF 私有仓库或 CDN。
- **全盘权限零拷贝**（默认关闭）：接入方声明并拿到 `MANAGE_EXTERNAL_STORAGE` 后，
  `open(..., allowAllFilesPath = true)` 让 `nativePath()` 直接给真实路径、`cache()` 不再复制。

## 修复

- SAF 目录被外部删除后，提供方查询会抛 `IllegalArgumentException: Missing file for …`；
  `SafPathStore` 现在把它当作「不存在」，`ensure` 能正常重建而不是崩溃。

## 兼容性

- 公开 API 1554 行基线（新增 57 行，旧签名保留）；旧两参/四参 `open` 未变。
- 接入方要求不变：JDK 21、compileSdk 37.1、Kotlin 2.4.21。

## 验证

| 项 | 结果 |
| --- | --- |
| A53 HF 清单 | MiniLM `7ebc9ed4…` / gpt2 `ff56039d…`，与 Kotlin `contentId` 对拍一致 |
| A54 镜像回落 | 先撞 `/mirror` 两条 200；改成 `/missing` 后两条 404 + 原址 200 → `Ready` |
| A56 鉴权头 | Bearer → `Ready`；无头 → `HTTP 401`、`TRANSFER_FAILED` |
| A55 全盘回落 | `path=unavailable read=65536/65536`；真实路径分支受 MIUI 限制，见下 |
| `./gradlew check` | 绿 |

## 已知限制

- **MIUI 无法用 adb 授予全盘权限**：`appops set … allow` 被 HyperOS 丢弃（读回
  `MANAGE_EXTERNAL_STORAGE: default; rejectTime=…`）。真实路径分支需按
  [全盘权限说明](all_files_permission.md) 手动在设置里授权后人工确认；映射逻辑有单测。
- hf-mirror 当前对 HF 是 308 跳回上游，不是缓存副本；`urls` 里的备用源只是「可配置位」，不等于加速。
- 非 LFS 小文件生成清单时需要联网算 sha256（`--offline` 会拒绝）。

## 产物

| 文件 | SHA-256 |
| --- | --- |
| `modelshelf-core-0.1.0-beta.15.jar` | `fbd88103cd6d7140d49c2fa4ebee0f487b44b68e09e26059b77dbbbd35efc5d7` |
| `modelshelf-manager-0.1.0-beta.15.apk` | `c6f3b56965bf3c05c68d9f8dd0eea93a2c89d9e2e52436bd66956fa8b0fe9caa` |
| `modelshelf-sdk-0.1.0-beta.15.aar` | `d0d7d8b4fec6fcf12b29075dc3c0b4e2fe3c64ebf6bff6acd971c8bf470b8725` |

注：CI 重建会重新签名管理 App，Release 上的 manager 哈希与上表不同；以 Release 页为准。
