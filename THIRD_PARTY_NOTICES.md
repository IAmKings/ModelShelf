# 第三方许可声明

ModelShelf 本体以 [MIT](LICENSE) 许可发布，`Copyright (c) 2026 IAmKings`。
本文件汇总随仓库、AAR 或 APK 一起分发的第三方组件及其许可。详细条款以上游项目为准。

## 运行时依赖（随 `modelshelf-sdk` AAR / 管理 App APK 分发）

| 组件 | 版本基线 | 许可 |
| --- | --- | --- |
| AndroidX Core / Annotation / Lifecycle / Activity | 见 `gradle/libs.versions.toml` | Apache-2.0 |
| Jetpack Compose（UI、Material3、Tooling） | Compose BOM 2026.11.01 | Apache-2.0 |
| Kotlin 标准库 | 2.4.21 | Apache-2.0 |
| kotlinx-coroutines（core / android） | 1.11.0 | Apache-2.0 |
| ReleaseKite（`releasekite-compose`） | v0.1.0 | MIT |
| ONNX Runtime Android（仅 `:testing` 与验收夹具） | 1.29.0 | MIT |
| Android 平台 `org.json` | 随系统 | Apache-2.0 |

APK/AAR 里各构件自带的上游 `LICENSE` / `NOTICE` 文件予以保留；本表是便于阅读的汇总，不替代上游条款。

## 构建与测试（不随产物分发）

| 组件 | 许可 |
| --- | --- |
| Gradle 与 Gradle Wrapper | Apache-2.0 |
| Android Gradle Plugin | Apache-2.0 |
| JUnit 4 | EPL-1.0 |
| AndroidX Test / Espresso / Compose UI Test | Apache-2.0 |

## 资产与模型

- `icons/` 下的标志、PNG/SVG 与应用内图标由本项目提供，随 MIT 许可一并授权。
- `models/` 下的 440 MB / 150 MB 合成模型由 `scripts/gen_models.py` 生成，属测试夹具，
  **不入库、不随发布资产分发**。
- 真实引擎验收用的 `sensevoice` 与 `silero-vad` 模型仅在本机从 Sonlet 资产复制，
  **不入库、不随发布分发**；如需在别处分发，请遵循上游各自的许可。

## 分发注意

1. 再分发 APK/AAR 时保留本文件与 [LICENSE](LICENSE)。
2. Apache-2.0 组件要求保留其版权与 NOTICE；不要移除 APK 内 `META-INF` 下的许可文件。
3. 若把本 SDK 嵌入闭源产品，MIT 允许，但需在文档中保留版权声明与许可全文。
