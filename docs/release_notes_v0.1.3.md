# ModelShelf v0.1.3

> 覆盖安装即可；契约无新增或删除，只有一处错误码语义细化。

## 修复

- **假发布（P0）**：`commit()` 见到 `ready.json` 就早退，清单被外部删除时 `ensure` 会下载完却
  不重建清单，却仍返回 `Ready`。现在只有「ready + 清单且 `contentId` 一致」才算已发布，
  否则当半成品重建。回归 A69。
- **写路径空指针**：`PrivatePathStore.createFile` 两处 `stat()!!` 改为显式抛
  `IO_ERROR("文件刚创建就消失了：…")`；`TransferEngine.queryReady` 的 `read(...)!!` 改为判空。
- 5 个文档里指向已删除旧文件的相对链接。

## 行为细化

- `query` 对「包目录存在但缺清单/缺发布标记」不再一律 `HASH_MISMATCH`，改为
  `MODEL_MISSING`，message 区分「清单缺失」与「发布标记缺失」。两者都能被 `ensure` 重下修复。
  回归 A70。

## 工程

- `scripts/check_doc_links.py` 接入 CI（119 个 markdown，负向用例退出码 1）。
- lint：`UseKtx`、`AutoboxingStateCreation`、`MonochromeLauncherIcon`、`ObsoleteSdkInt` 清零；
  `IconLauncherShape`/`OldTargetApi` 在 `lint.xml` 按理由忽略；`DataExtractionRules` 保留一条提示。

## 产物

| 文件 | 字节 |
| --- | --- |
| `modelshelf-core-0.1.3.jar` | 233,005（`bc679605…`） |
| `modelshelf-manager-0.1.3.apk` | 1,621,259（`382856d7…`） |
| `modelshelf-sdk-0.1.3.aar` | 222,130（`3a3a4dd6…`） |

`versionCode = 1032`、`versionName = 0.1.3`；签名 `cd1485c5…`。

## 验收

A69（清单被删自愈）、A70（缺清单/缺发布标记的查询语义）通过；`check` 绿；
公开 API 与基线一致；消费方示例可编译。
