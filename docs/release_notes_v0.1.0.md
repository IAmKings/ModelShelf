> 已被 [0.1.1](release_notes_v0.1.1.md) 取代。

# ModelShelf v0.1.0

首个正式版本。SDK 的公开契约从这一版开始冻结；之后只做向后兼容的增量。

- `versionName`：`0.1.0`
- `versionCode`：`1002`（`0.1.0` 的 base 100 × 10 + 正式通道 2）
- 签名证书 SHA-256：`cd1485c5af451ba4708b928e597fcb2640542f2cb8b115eabd66b53275fe1fd4`

## 产物

| 文件 | 字节 | SHA-256 |
| --- | --- | --- |
| `modelshelf-core-0.1.0.jar` | 223,319 | `efeeab5970a3f189201e7cca36d13bde8578850b2a7e257356b83187ace46771` |
| `modelshelf-manager-0.1.0.apk` | 1,604,851 | `9d3cba0aaacf48142b63190451dc18d2a5d4becb8653e19b56d03719abd44dcc` |
| `modelshelf-sdk-0.1.0.aar` | 209,181 | `f6c80f9db75c3bcede054a1268164649ddb92e9cf866fab3a95913de6313a037` |

上表是 Release 上的实际产物；`dist/v0.1.0/` 已按 Release 同步并用 `SHA256SUMS` 校验。本地重跑打包会因时间戳与重签得到不同字节，属正常。

## 这一版包含什么

- SAF 共享目录 + 多 App 读同一份已发布实体；私有目录只在显式选择时使用（`Auto` 无授权直接报 `AUTH_REQUIRED`）。
- 续传、切源、鉴权头、镜像回落；`pathFor()` 的按子集复制与进度；`cache()` 的体积默认策略。
- ReleaseKite 应用内更新（0.2.0，显式使用默认下载镜像）与三态主题。
- 库身份冲突、无关文件确认、内容标识、`verify/delete/diagnose`、`cleanup`、`probes`、多库注册表与共享模型策略。
- 公开 API 基线 1700 行、`scripts/verify_public_api.py` 可自查。

## 验收

59 条真机用例（A01–A20、A22–A62，A21 从未定义、保留跳号）全部通过；`clean check` 262 tasks、108 个 JVM 单测 0 失败；API 基线与发布 AAR 一致；消费方示例独立工程可编译。

已知限制见 `docs/acceptance/README.md`：合成模型、release 包不能 `run-as`、MIUI 拒绝 shell 授予 `MANAGE_EXTERNAL_STORAGE`（A55 只验回落）、A54 用 mock 镜像、A20 只有四个测试签名等。

## 从内测升级

beta.14 起使用同一把项目签名，可直接覆盖安装；beta.13 及更早的包是一次性签名，必须先卸载：

```bash
adb uninstall com.modelshelf.manager
adb install modelshelf-manager-0.1.0.apk
```

卸载不会删除共享目录里的模型，重新绑定目录后无需重新下载。

## 依赖坐标

```kotlin
implementation("com.modelshelf:modelshelf-sdk:0.1.0")
```

消费方需要在根 `buildscript` 提升 Kotlin 2.4.21（AGP 9 内置版本读不了 SDK 的 2.4 元数据），其余要求见 `docs/compat_matrix.md`。
