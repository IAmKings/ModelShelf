# 已被 beta.20 取代（历史文档）

# ModelShelf v0.1.0-beta.19（内测）

发布日期：2026-12-05。相对 `v0.1.0-beta.18`，这一版给管理 App 补上 `pathFor` 的复制进度，
并带上 pathFor 与镜像鉴权（beta.17 的内容），没有 SDK 契约变化。

## 这一版改了什么

- **模型页新增「准备路径」**：为只认绝对路径的引擎准备文件。150MB 包首次复制会有
  「复制中 96.0 MiB / 150.0 MiB」与进度条，完成后显示「复制完成 150.0 MiB」；再点一次
  「已复用私有副本」。空间不足时直接说需要多少、可用多少，不会闷头失败。
- 结果文案覆盖 `共享路径可用（未复制）` / `复制完成` / `已复用私有副本` / `空间不足` / `不可用：<错误码>`。
- 上一版（beta.17/beta.18）的 `pathFor`、镜像回落、Bearer 鉴权头保持不变。

## 验证

| 用例 | 结果 |
| --- | --- |
| A60 | 首次 `Copied reused=false bytes=157290496`（838ms），再次 `reused=true`（135ms） |
| `./gradlew check` | 绿 |
| 公开 API 基线 | 1648 行一致，无契约变化 |

## 产物

| 文件 | 大小 |
| --- | --- |
| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `modelshelf-manager-0.1.0-beta.19.apk` | 2,027,491 | `81f8d96e8934fbbdcfaffa545925873f3f8eead0280eea9c877705bdd3d5e74d` |
| `modelshelf-sdk-0.1.0-beta.19.aar` | 196,913 | `3ae2c467226dc07a5ef602d26cc6c4d9b681e78dbb5d0c782408191e6b8c775f` |
| `modelshelf-core-0.1.0-beta.19.jar` | 223,327 | `05dd924986d7ad461adab9a790978c1a0b2cf182605abddac2eff6dab87154cd` |

`SHA256SUMS` 随资产发布，`shasum -a 256 -c` 三条通过；manager/core 因 CI 重签与本地不同，以 Release 为准。

## 已知限制

- 「准备路径」不复用共享实体：每个 App 各一份副本（三 App = 3×440MB），省空间仍靠 SAF 共享或全盘权限。
- 复制不可取消；中断留下半截缓存，由 `CachePolicy` 的 TTL/LRU 清理。
- 其余限制见 `docs/acceptance/README.md` 的「已知限制」。
