# ModelShelf v0.1.4

> 覆盖安装即可；SDK 新增迁移评估与带进度迁移，旧 API 不变。

## 界面（Native）

- 首页重排：模型数量成为视觉主角（大号数字），删除底部「模型包 / 存储位置」统计块；
  状态、数量、目录各只出现在一处。
- 首页「查看模型列表」动作行可直接切到模型列表；「目录与授权」右上角新增 `!`，
  打开四层共享说明（一份实体 / 管理 App / 业务 App / 私有与缓存）。
- 模型列表：四个主命令改为 2×2 玻璃按钮（`ButtonGrid`），「准备路径」与策略仍为文字行；
  标题统一为「已安装的模型」。
- 关于与更新拆成两块；更新包下载线路默认折叠，展开显示真实线路与记录时机；
  移除关于页的「回到 Auto」。
- 预发布开关改为读真实通道；自动检查更新默认关闭（首启写一次，不覆盖用户后续选择）。

## SDK

- 新增迁移评估与带进度迁移契约：`ModelLibrary.migrationPlan()` / `migratePrivate(...)`，
  支持预估体积、逐包进度与取消；私有目录只在 SDK 持有者进程内迁移。
- `list()` 增加 1.2s 内存缓存（1 秒去抖由管理 App 负责），新增 `list count=… elapsedMs=… cached=` 日志；
  `ensure/import/delete/cleanup` 会主动失效缓存。

## 工程

- 命令样式规则写入 `docs/update_and_theme.md`：改状态/发任务用 `ButtonGrid`，导航/次级用 `ActionRow`。
- 验收脚本：`ui.py` 精确匹配优先；A63 概要断言改为按新首页文案。
- `:design` 新增 `NativeFigure` 使用与 `Check/Eye/Trash` 三个自绘图标。

## 产物

| 文件 | 字节 |
| --- | --- |
| `modelshelf-core-0.1.4.jar` | 235,095（`a6fca8ab…`） |
| `modelshelf-manager-0.1.4.apk` | 1,621,259（`4665a8bc…`） |
| `modelshelf-sdk-0.1.4.aar` | 232,926（`0cf16de9…`） |

`versionCode = 1042`、`versionName = 0.1.4`；签名 `cd1485c5…`。

## 验收

`check` 绿；公开 API 基线已更新（新增迁移/缓存/路径 API）；首页与模型列表在真机人工验收通过；
A63 文案断言随界面更新。
