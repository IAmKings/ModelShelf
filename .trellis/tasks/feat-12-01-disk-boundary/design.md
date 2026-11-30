# 设计：边界文档 + Manager 可观测性

## 1. 文档

- `integration_guide.md` 新增 §11「磁盘与权限模型」：三行结论表、三种取数方式、
  `cache()` 与手工流式复制代码、期望磁盘模型、权限模型。
- `integration_guide.md` 新增 §12「排障：Manager 看不到模型」：`dumpsys package … UriPermissions`、
  `logcat -s MANAGER`、`ls packages/*/ready.json`、opaqueRoot 对照（84aa6d149c333945）。
- `api_contract` 新增「能力边界」：共享实体、fd 与 path 的差异、持久授权归调用方。
- PRD 口径在下一版文档里跟改；本次不把「只占一份」写进任何承诺。

## 2. Manager

- `ManagerController`：新增 `openErrorCode`/`openErrorHint`/`grantCount`；
  `Rejected` 按错误码映射可操作提示（AUTH_REQUIRED → 重新选目录且不会重下）；
  `refreshModels()` 空列表时写明「库未打开：<code>」或「当前目录没有模型包」，
  并在授权数为 0 时提示重新绑定。
- `ManagerUi` 存储位置页新增「本 App 持久授权 N 项」行。
- 日志补 `grants=N`，验收脚本可断言。

## 3. 验收

- A49：下载小包 → `du packages` → `缓存小包` → 沙箱 `du files/model-cache` ≥ 60KB →
  共享 `du` 不变 → 卸载 App → 共享 `ready.json` 仍在 → 重装 + 授权 → `ensure network=0` →
  `cache reused=false`。
- A50：撤销授权 → `open rejected status=AUTH_REQUIRED code=DIRECTORY_AUTH_REQUIRED grants=0` →
  页面含「不会重新下载」「0 项」→ 重新绑定 → 列表非空。
- 设备离线：用例已落盘，证据待补；不得标记通过。

## 取舍

- 不做 `copyTo()` SDK API：`cache()` 已覆盖「复制 + LRU + TTL + 空间上限」，
  手工流式复制示例放文档，避免新增契约面。
- 不尝试探测「目录绑错」：SDK 看不到别的 tree；只能提示用户核对当前 opaqueRoot。
