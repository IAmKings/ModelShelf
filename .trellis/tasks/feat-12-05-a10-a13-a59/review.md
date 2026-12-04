# 评审：故障注入

## 契约影响

无。`Faults` 在 `com.modelshelf.sdk.internal` 包内，公开 API 基线（1648 行）不变，
`verify_public_api.py` 复跑「与基线完全一致」。

## 行为影响

- 默认值均为 0/false，正常路径不受影响；只有夹具点按钮后才改变。
- 注入只影响「可用空间读数」与「删除收尾的第一步」，不改变任何业务分支。

## 测试有效性

- 每个用例先断言注入日志（`faults spaceShortfall=` / `faults deletionFailure=true`），
  再断言业务结果，避免「点了没生效」被误判成产品缺陷。
- A10 额外断言 `ready.json` 不存在；A13 额外断言 `delete.pending` 存在与包目录最终消失；
  A59 断言 `NeedsSpace` 的 `required/available` 两个字段。
