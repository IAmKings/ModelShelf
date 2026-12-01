# 检查

## 真机证据（2026-12-01，设备 6D8H6TXSDYXC85PZ）

| 用例 | 结果 |
| --- | --- |
| A49 | ✅ 共享实体 `network=0`；按路径复制 87 KiB；卸载后共享 `ready.json` 仍在；重装后 `network=0`、`reused=false` |
| A50 | ✅ 撤权后 `AUTH_REQUIRED grants=0`；页面出现「不会重新下载」「0 项」；重新绑定后 5 个模型仍在 |
| A51 | ✅ `libraries count=2`；Alt 列表 0 项、主库 5 项；移除 Alt 后 `remaining=1`，目录保留 |
| A52 | ✅ 策略写入 `enabled=false`、`updatedBy=com.modelshelf.manager`；夹具读到 `enabled=false`；删除后 `exists=false` |

## 回归与门禁

- `./gradlew check` 绿；`python3 scripts/verify_public_api.py` 与基线一致（1535 行）。
- A51/A52 用例修复两处脚本问题：`page_xml()` 误用 `sh` 导致 dump 到宿主机；A52 需先切回主库并等
  列表加载后再选模型。
