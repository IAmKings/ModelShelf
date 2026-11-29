# Check：补齐 MIT 开源许可与第三方声明

| 项 | 结果 |
| --- | --- |
| P1 LICENSE | 完整 MIT 条款，首行 `Copyright (c) 2026 IAmKings` |
| P2 第三方声明 | 覆盖 AndroidX/Compose/Kotlin/coroutines（Apache-2.0）、ReleaseKite（MIT）、ONNX Runtime（MIT）、Gradle/AGP（Apache-2.0）、JUnit（EPL-1.0）、图标（自有）与模型（不入库）；版本引用 `gradle/libs.versions.toml` |
| P3 README | 新增「许可」段，链接 `LICENSE` 与 `THIRD_PARTY_NOTICES.md` |
| P4 门禁 | `./gradlew check` EXIT=0；本次仅文档改动 |
