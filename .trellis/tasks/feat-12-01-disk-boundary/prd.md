# PRD：写明共享与磁盘占用边界，并修 Manager 目录不可读提示

## 背景

接入方反馈：用 SDK 下载并校验通过，但引擎要「文件路径」时仍要在自己沙箱里复制一份；
`content://` 只给访问权，不给跨 App 的文件系统路径权。此前文档写的是「多 App 共享，
设备上只存在一份」，掩盖了「需要路径的引擎各复制一份」。

同时出现现场问题：共享目录里已有模型，但 Manager 列表为空，怀疑是否缺
`MANAGE_EXTERNAL_STORAGE`。实际排查方向是持久授权丢失或绑定到了别的目录。

## 目标

1. 在 `docs/integration_guide.md` 与 `docs/api_contract_v0.1.0.md` 写明边界：共享实体 ≠ 单份占用；
   `content://`、`nativeFd/nativeStream/nativePath`、`cache()` 各自适用面；**不需要**
   `MANAGE_EXTERNAL_STORAGE`。
2. Manager 在「库未打开」「目录里没有模型」时给出可操作提示（重新选目录、不会重下），
   并在存储位置页显示本 App 持久授权数量。
3. 补验收：A49（共享实体 + 每 App 复制、卸载只删自己那份、重装零网络重新复制）、
   A50（Manager 撤销授权 → `AUTH_REQUIRED` 提示 → 重新绑定恢复列表）。

## 非目标

- 不引入 `MANAGE_EXTERNAL_STORAGE`，不承诺跨 App 公共文件路径。
- 不改 SDK 的存储布局与现有 API；`nativePath()` 在 SAF 上继续显式失败。

## 验收

- 文档两处边界段落可被接入方直接引用；FAQ 给出排查命令。
- Manager：无授权时状态含 `DIRECTORY_AUTH_REQUIRED` 与「不会重新下载」；显示 0 项授权；
  重新绑定后 `open status=AVAILABLE kind=SHARED_TREE`，列表非空。
- A49/A50 真机通过并留证据（当前设备离线，待补）。
