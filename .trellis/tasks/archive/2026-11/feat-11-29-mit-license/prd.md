# PRD：补齐 MIT 开源许可与第三方声明

## 背景

仓库公开但缺 LICENSE，GitHub 也无法识别许可；同时 APK/AAR 里带着 AndroidX、Compose、Kotlin、
ReleaseKite、ONNX Runtime 等第三方组件，再分发时仅有 MIT 不够完整。

## 目标

1. 加 `LICENSE`：MIT，`Copyright (c) 2026 IAmKings`（用户确认）。
2. 加 `THIRD_PARTY_NOTICES.md`：按「运行时 / 构建测试 / 资产与模型 / 分发注意」分组，
   注明版本基线与许可，明确 APK 内 `META-INF` 许可文件需保留。
3. README 增加「许可」段并链接上述两份文件。

## 非目标

- 不改任何源码、构建配置与发布流程。
- 不做应用内「开源许可」页面（可作为后续任务）。
- 不改变依赖及其版本。

## 验收

| 编号 | 判据 |
| --- | --- |
| P1 | `LICENSE` 为完整 MIT 文本，版权行为 `Copyright (c) 2026 IAmKings` |
| P2 | `THIRD_PARTY_NOTICES.md` 覆盖运行时依赖、构建测试工具、图标与模型四类，且与 `gradle/libs.versions.toml` 的版本一致 |
| P3 | README 有「许可」段，链接可达 |
| P4 | `./gradlew check` 绿（文档改动不影响构建） |
