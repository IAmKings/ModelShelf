# 检查：Native 重构

## 构建与静态检查

- `./gradlew check`：BUILD SUCCESSFUL（单测 + lint，含新 `:design` 模块）。
- `python3 scripts/verify_public_api.py --aar sdk/build/outputs/aar/sdk-release.aar`：「公开 API 与基线完全一致」（143 行）。
- `aapt2 dump badging app-manager-debug.apk`：`application-label:'ModelShelf'`，`versionName='0.1.0-beta.7'`。

## 真机回归（按文本驱动的 37 条用例中与界面相关的部分）

| 用例 | 结果 | 关键证据 |
| --- | --- | --- |
| A02 | 通过 | 夹具 B 复用 `network=0` |
| A12 | 通过 | 持句柄删除先 `Busy` 后 `Deleted` |
| A22 | 通过 | 同进程双句柄 `handles result=PASS` |
| A24 | 通过 | `cleanup staging=2 deletions=1 skipped=0`，无关文件保留 |
| A25 | 通过 | 探针 `id=f24151d76df0e91b … w/s/l=true`，两次一致 |
| A26 | 通过 | 管理 App 读到三个 App 写的探针 |
| A27 | 通过 | `详情 smoke-tiny@1 … entry=weights.bin files=2` |
| A28 | 通过 | 未确认 0 请求；确认后 `network=66048` |
| A33 | 通过 | 首次写缓存、二次 `reused=true`、87 KiB |
| A34 | 通过 | 退后台服务继续，`bytes=461373440` |
| A35 | 通过 | `telemetry enabled=true count=1 clean=true` |
| A38 | 通过 | 小模型 `Disabled`，239MB `Ready` 且复用 |

## 过程中发现并修掉的问题

1. `管理 App` 被系统置为 disabled（`enabled=3`），`am start` 报 Activity 不存在；`pm enable --user 0` 后恢复，重装四包并重新授权。
2. A27 两次失败：先是「跨 App 进度」行文案与按钮同名导致点错，行改为「其它 App 的进度」；再是切页后滚动残留，`NativeScreen` 增加 `resetKey` 让再次点当前页签回到顶部。
3. A28 失败：`tap("取消")` 子串命中「取消下载」；`ui.py` 改为精确匹配优先。
4. A26 一直「跳过未实现」：`def a26` 缺 `@case` 装饰器，补上后注册成功（用例总数 37）。

## 已知限制

- 本轮未重跑 A01–A38 全量（设备状态与模型库已多次变更），只跑了与界面/管理 App 直接相关的 12 条；全量留待下次发版前统一跑。
- 深色主题未接入界面。
