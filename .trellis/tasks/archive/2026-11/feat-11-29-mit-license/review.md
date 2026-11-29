# Review：补齐 MIT 开源许可与第三方声明

- 许可选择：MIT 与仓库现状一致（无 copyleft 依赖传染；AndroidX/Kotlin/Coroutines/Compose 为 Apache-2.0，
  ReleaseKite 与 ONNX Runtime 为 MIT，均可与 MIT 项目共存）。
- 版权人按用户确认写 `IAmKings`，与 GitHub 仓库所有者一致，便于后续授权与追责。
- 模型分两类处理：合成模型可重建、不入库；真实引擎模型来自 Sonlet 资产，只在本机验收使用，
  入库或分发都会引入上游许可问题，因此在声明里明确「不随发布分发」。
- 第三方声明按「随产物分发 / 仅构建期」分开列，避免把 JUnit（EPL-1.0）等测试工具误说成运行时依赖。
