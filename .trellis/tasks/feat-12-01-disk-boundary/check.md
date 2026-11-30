# 检查：边界文档与 Manager 提示

## 已完成

- `docs/integration_guide.md` §11/§12 写入边界与排障命令。
- `docs/api_contract_v0.1.0.md` 写入「能力边界」。
- `ManagerController`：`openErrorCode`/`openErrorHint`/`grantCount`，Rejected 按码给提示，
  空列表区分「库未打开」与「目录没有模型」。
- `ManagerUi`：存储位置页显示「本 App 持久授权」。
- `scripts/acceptance/run_case.py`：新增 A49、A50（`--list` 可见），语法检查通过。
- `./gradlew :app-manager:assembleDebug :fixtures:alpha:assembleDebug` 通过。

## 待补

- A49/A50 真机执行与 `docs/acceptance/evidence/A49|A50`（设备离线，不得标记通过）。
- 跑 `./gradlew check` 与公开 API 基线（本轮未新增 API）。
