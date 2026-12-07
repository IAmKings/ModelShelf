
## A67 默认路径打开的权限守卫 · 未通过

- ❌ 无权限时明确拒绝 — 超时
- ❌ 拒绝原因指向权限

全盘权限是逐 App 授权且 Play 有审查，SDK 只检测不申请；无权限时按默认路径打开会被拒绝。

## A67 默认路径打开的权限守卫 · 通过

- ✅ 无权限时明确拒绝 — 12-08 03:37:58.601 17578 17578 I FIXTURE : 夹具 A 03:37:58 defaultPath result=Rejected status=UNSUPPORTED code=UNSUPPORTED_STORAGE message=按路径打开需要「所有文件访问权限」；没有授权时请改用系统选择器（SAF）
- ✅ 拒绝原因指向权限 — 12-08 03:37:58.601 17578 17578 I FIXTURE : 夹具 A 03:37:58 defaultPath result=Rejected status=UNSUPPORTED code=UNSUPPORTED_STORAGE message=按路径打开需要「所有文件访问权限」；没有授权时请改用系统选择器（SAF）

全盘权限是逐 App 授权且 Play 有审查，SDK 只检测不申请；无权限时按默认路径打开会被拒绝。
