# 检查：默认共享位置与按路径打开

## 门禁

| 项 | 结果 |
| --- | --- |
| `./gradlew check` | 绿 |
| `:core:test` | 含 `DefaultLocationTest` 4 例（tree URI 编码、filePath 按卷、describe 不含绝对路径） |
| `verify_public_api.py` | 重冻 **1809 行**，再跑一致 |
| `:sdk:assembleRelease` | 成功 |

## 设备验收

| 用例 | 判据 | 结果 |
| --- | --- | --- |
| A67 | 无 `MANAGE_EXTERNAL_STORAGE`：`defaultPath result=Rejected status=UNSUPPORTED code=UNSUPPORTED_STORAGE message=按路径打开需要「所有文件访问权限」…` | 通过 |
| A68 | `tree=…tree/primary%3ADocuments%2FModelLibrary path=/storage/emulated/0/Documents/ModelLibrary relative=Documents/ModelLibrary` | 通过 |

A67 只验证了拒绝分支：本机 MIUI 拒绝 `appops set MANAGE_EXTERNAL_STORAGE allow`（见
`docs/all_files_permission.md`），授权后的真实路径分支由 `DefaultLocationTest` 与 P4 的单测覆盖。

## 明确不做

- 不申请 `MANAGE_EXTERNAL_STORAGE`；不创建 `Documents/ModelLibrary`（目录由系统 UI 或用户创建）。
- 不猜 SD 卡/工作资料：`volume` 必须显式传。
