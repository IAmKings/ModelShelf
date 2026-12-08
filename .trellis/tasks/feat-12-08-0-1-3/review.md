# 评审：0.1.3

## 范围

1. A69：清单被外部删除后 `ensure` 自愈，并修复 `commit()` 早退导致的假发布。
2. A70：`query` 对缺清单/缺发布标记返回可区分的 `Broken(MODEL_MISSING)`。
3. 文档相对链接检查进 CI。
4. lint 风格告警清理。

## 关键改动

| 文件 | 改动 | 风险 |
| --- | --- | --- |
| `TransferEngine.commit` | 早退条件加「清单可解析且 contentId 一致」；否则删 ready 重建 | 中：改的是发布判据，所以配 A69 + 回归 spawn/删除用例 |
| `SafeModelLibrary.queryRaw` | 缺件时报 `MODEL_MISSING` 并区分清单/发布标记 | 低：只影响 Broken 的错误码与文案 |
| `PrivatePathStore.createFile` | `statOrFail()` 抛 `IO_ERROR` | 低 |
| `scripts/check_doc_links.py` + CI | 新增门禁 | 无 |
| `app-manager` lint 修复 | KTX、装箱、单色图标、v26 合并、lint.xml | 无 |

## 有意不做

- `Thread.sleep` 改 `delay`、131 处错误收敛：留 0.2。
- `DataExtractionRules` 的 1 条提示：`allowBackup=false` 下冗余，保留可见提醒。
