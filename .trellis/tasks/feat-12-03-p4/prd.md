# PRD：P4 全盘权限零拷贝读取

## 背景

接入方若有 `MANAGE_EXTERNAL_STORAGE`，可直接读共享目录里的实体，省掉 `cache()` 复制。
SDK 只探测、不申请权限。

## 目标

1. 探测：API 30+ `Environment.isExternalStorageManager()`；未授权时行为完全不变。
2. 路径映射：`treeUri` 的 docId（首版仅 `primary:`）→ `Environment.getExternalStorageDirectory()/Math.relative`；canonical 前缀校验（必须在共享存储根、排除 `Android/data`）+ `canRead()` 实测。
3. 打开：`openModel/openFile` 优先返回真实路径句柄（`nativePath()` 可用、`nativeStream()` 走文件流）；`cache()` 在真实路径可用时不再复制。
4. 回退顺序：真实路径 → `nativeFd()/nativeStream()` → `cache()`；`diagnose` 标注本次来源（PATH/FD/CACHE）。
5. 默认关闭：新增 `ModelLibrarySdk.open(..., allowAllFilesPath: Boolean = false)` 或 `StorageSelection` 开关；显式开启且已授权才生效。

## 非目标

- 不支持 SD 卡/OTG 的 volume 映射（二期）。
- 不替接入方申请权限、不在 SDK 清单声明 `MANAGE_EXTERNAL_STORAGE`。
- 不做「打开即全量哈希」，默认只校验 size+mtime 指纹。

## 验收

- **A55**：`appops set <pkg> MANAGE_EXTERNAL_STORAGE allow` 后开启开关，`nativePath` 返回 `/storage/emulated/0/...`，`cache` 目录为空也能读 1 MiB；撤销后回落 fd；两种路径读出的 sha256 一致。
- 回归：A41（路径不可重开时显式失败）、A49（cache 仍可用）。

## 风险

- Play 审核；docId 约定非标准；外部可改文件（用指纹 + 可选 verifyOnOpen 兜底）。
