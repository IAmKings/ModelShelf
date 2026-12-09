# PRD：修正预发布开关状态，并让两个更新开关默认关闭

## 问题

1. 「接收预发布版本（Beta）」无论点几次都显示「开」，看起来无法切换。
2. 「自动检查更新」默认开，首次安装即静默请求 GitHub；Beta 行也不该默认开。

## 根因

- Beta 行的 `trailing` 读的是 `state.betaChannelEnabled`（**配置能力**，本仓库恒 `true`），
  不是当前通道；`onClick` 虽调用 `setChannel`，界面读数不变，于是表现为「无法切换」。
- 自动检查的默认值在 ReleaseKite 的 `SharedPrefsUpdateStore` 里是 `true`，配置项没有开关。

## 目标

1. Beta 行读真实通道：`channel == BETA` 显示「开」，否则「关」；点击在 STABLE/BETA 间切换，打日志。
2. 首次启动把自动检查置为关，只写一次（`modelshelf-update/auto-check-defaulted`），不覆盖用户后续选择。
3. `betaChannelEnabled=false` 时整行隐藏。

## 验收

- 清数据后首次进入：自动检查「关」、预发布「关」。
- 点预发布 → 「开」且日志 `预发布通道 target=BETA`；重启后保持；再点回「关」。
- 点自动检查 → 「开」，重启后保持。
- `./gradlew check` 绿；A40 仍通过（用例本来就是手动点「检查更新」）。
