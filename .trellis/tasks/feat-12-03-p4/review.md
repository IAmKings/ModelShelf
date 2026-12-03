# 评审：全盘权限零拷贝

## 契约

- 保留旧 `open(context, selection)` 与 `open(context, selection, confirmForeign, confirmIdentity)`
  两个签名，新增五参重载；公开 API 基线 1497 → 1505（新增 2 行，无删改）。
- `allowAllFilesPath` 默认 `false`；未授权时行为与 beta.14 完全一致。
- `nativePath()` 的语义从「/proc/self/fd 探测」扩展为「有真实路径就返回它」，
  失败仍然是显式 `IO_ERROR` 并提示改用 `nativeFd()`，没有「给个坏路径」。
- `cache()` 在真实路径可用时返回 `Ready(path=包目录, reused=true)`，`file()` 语义不变。

## 边界

- 只映射 `primary:` 树；SD 卡/OTG 返回 null（回落到原路径）。
- `AllFilesPath.resolve` 用 canonical 前缀与 `Android/data` 双重拒绝，避免路径穿越与受保护目录。
- `canRead()` 实测才算可用；不信任文档 ID 的隐含语义。
- 不申请权限、不声明 `MANAGE_EXTERNAL_STORAGE`；Play 审核风险写进文档由接入方决策。

## 有意不做

- 不做「打开即全量哈希」：真实路径可被外部改写，默认只靠 size+mtime 指纹；需要强校验时调 `verify`。
- 不做 SD 卡映射：卷 ID 与分区布局差异太大，本机也无卡可测。
