# 检查：Auto 不静默降级

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | EXIT=0（单测 + lint） |
| `python3 scripts/verify_public_api.py` | 公开 API 与基线完全一致 |
| A48 | ✅ `Auto rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED`，message 含 `takePersistableUriPermission`；`AppPrivate status=AVAILABLE kind=APP_PRIVATE`；恢复授权后 `SHARED_TREE` |
| A03 回归 | ✅ 取消选择器后库仍 `AVAILABLE`、0 条清单请求 |
| A04 回归 | ✅ 两个 App 授权隔离；note：首轮因 `adb reverse` 丢失导致 `index_unavailable`，恢复后通过（环境问题非产品） |
| A15 回归 | ✅ 撤权重授权状态可区分 |
| 夹具 | `Rejected` 日志补 `message=`，验收可断言提示可操作 |
| 文档 | `integration_guide` 的 Auto 说明、`api_contract` 行为变更小节、验收索引 A48 行 |

## 已知限制

- 卸载重装后持久授权由系统清除，`Auto` 会再次报 `AUTH_REQUIRED`；此时数据仍在共享目录，
  重新选同一目录即可零网络复用（A06 口径）。
