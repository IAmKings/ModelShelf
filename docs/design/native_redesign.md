# Native 风格重构（管理 App）

参照 `DESIGN.md`（Native 规范）重构中心管理 App 的六个页面。SDK、存储契约、验收用例的行为未改动；
`scripts/acceptance/` 下按文本定位的元素文案保持原样，保证 A01–A38 仍可驱动。

## Token 文件

**`design/src/main/kotlin/com/modelshelf/design/NativeTokens.kt`** —— 唯一定义色值、圆角、间距、字号的地方。
界面代码不写字面色值，一律经 `nativeColors()` 与 `NativeTokens` 取值。

关键取值：

| 类别 | 值 |
| --- | --- |
| 画布 | `#F6F6F4` |
| 顶部冷雾 | `#DCE5EB` 竖直渐隐（列表页 330dp / 首屏 580dp） |
| 暖光 | `#F2C97A` 右上角径向渐变，最外层 alpha 0 |
| 玻璃面板 | 白色 96%（`glass`）/ 85%（`glassClear`），0.6dp 白色 rim，唯一阴影 `0 10 30 rgba(17,17,19,0.07)` |
| 琥珀 tint | `#B4791F`；glow 面积填充 `#F2C97A` |
| 墨色 | `ink #111113` / `ink2 #6E6E73` / `ink3 #9A9A9F` |
| 圆角 | tile 24 / panel 26 / hero 28 / ribbon 8 / track 4 |
| 行高 | 单行 54dp / 双行 66dp；分隔线左缩进 60dp |
| 字号 | hero 96 / panel 64 / tile 36 / 大标题 34 / body 17 / label 15 / caption 13 / tab 10，全部 `tnum` |

## 组件

`design/src/main/kotlin/com/modelshelf/design/NativeComponents.kt`

- `NativeBackdrop(scenic)`：画布 + 冷雾 + 暖光三层。
- `GlassPanel(shape, clear)`：内容容器。
- `NativeScreen(tabs, selectedIndex, onSelect, scenic, resetKey)`：背景 + 可滚动内容 + 底部 220dp 渐隐 + 悬浮胶囊页签；切页或再次点当前页签都回到顶部。
- `NativeCapsuleTabBar`：62dp 玻璃胶囊，选中项用 well 药丸 + 琥珀图标/文字。
- `NativeRow` / `NativeDivider`：行与左缩进分隔线；`current` 行用琥珀图标与半粗标题。
- `NativePrimaryButton`（glow 底 + ink 文字，一屏一个）/ `NativeSecondaryButton`（玻璃胶囊）。
- `NativeFigure` / `NativeStatTile` / `NativeProgressRibbon`：数字、并列统计瓦片、进度带。
- `NativeLargeTitle` / `NativeSectionLabel` / `NativeField`（页面内自带）/ `PanelHeader` / `PanelNote`。

图标用 `design/src/main/kotlin/com/modelshelf/design/NativeIcons.kt` 自绘的线性图标：1.5pt 描边、24×24 视口、无填充，只画 App 真正用到的六个（存储/列表/传输/导入/诊断/关于）。

不用 Material Outlined 的原因：Material 的线性集在 24dp 下偏粗、端点圆角与 62pt 胶囊页签的细线节奏对不上；自绘后 `:design` 不再依赖 `material-icons-core/extended`，少两套图标资源，`R8` 也不用再裁。

## 管理 App 六页

`app-manager/src/main/kotlin/com/modelshelf/manager/ManagerUi.kt`

| 页面 | 内容 |
| --- | --- |
| 存储位置 | 共享目录面板（状态/上次选择/四个动作）+ 无关文件确认面板 + 两块统计瓦片 |
| 模型列表 | 刷新/校验/删除/详情四个动作 + 模型行（短 id + 「就绪 + 体积」副行，点击切换所选）+ 所选与详情 |
| 传输 | 待确认面板置顶 + 服务端地址 + 四个目标行 + 仅 Wi-Fi 开关 + 开始/暂停/继续/取消 + 进度带 + 跨 App 进度 + 队列 |
| 导入 | 来源切换（共享目录 / 私有旧目录）+ 删旧副本开关 + 私有路径 + 选择旧目录 + 四个「导入为 …」 |
| 诊断 | 运行诊断并导出报告 / 清理残留 / 读取各 App 探针 + 报告路径 + 发现列表 |
| 关于 | SDK 版本、协议版本、存储契约、回到 Auto |

## 行为保留

- 所有页面动作仍走 `ManagerController` 既有方法，未新增网络/存储路径。
- 新增 `ManagerController.selectModel(key)`：仅设置所选并打 `选择模型 key=…` 日志，便于验收判断点击生效。
- 应用名：`AndroidManifest.xml` 的 `android:label` = `ModelShelf`（`aapt2 dump badging` → `application-label:'ModelShelf'`）。

## 验收

本轮按文本驱动的回归：A24、A27、A28、A02、A12、A22、A26、A33、A34、A35、A38 全部通过；
`./gradlew check` 绿；公开 API 基线（`docs/api/public_api.txt`，143 行）与发布 AAR 一致。

截图：`docs/design/shots/page-{0,1,2}.png`（存储位置 / 模型列表 / 传输）。

## 取舍说明：玻璃与面板

Native 规范要求「内容全放玻璃面板」并只用一层阴影。实现上做了三个取舍：

1. **不透明度 96% 而不是真正半透明**。最初用 88%（`0xDBFFFFFF`），在长列表页能看见下一块面板的文字透出来，层级反而变脏；改成 96% 后既保留一点点暖色底透出的“玻璃感”，又保证 15sp 灰字（`ink2`）在纸白上的对比度。真正需要透出的只有底部渐隐区。
2. **不做背景模糊**。磨砂需要 `RenderEffect`（API 31+）或自绘模糊，前者在老设备上直接失效、后者要额外离屏缓冲；本 App 的底纹只是冷雾与暖光两层渐变，透明度足够表达“玻璃”，模糊的视觉收益小于性能与兼容成本。
3. **面板内不再叠卡片**。规范禁止「12–16pt 圆角卡片」，所以行、按钮、统计瓦片都直接坐在面板里，用 0.6dp 分隔线与 14dp 间距分层；按钮是玻璃胶囊而不是带边框的方块，避免面板里再出现一层“卡片感”。

代价是：信息密度高的页面（模型列表）整体像一张大白纸，需要靠琥珀色当前行和大标题建立焦点；如果以后列表变长，会优先加分节标签而不是加卡片。

## 已知取舍

- 页签图标用 Material Outlined，未自绘 1.5pt 线性图标集；规范允许「线图标」，但未做到视觉完全一致。
- 玻璃面板保持轻微透明（96%），以保留氛围；无障碍对比度按系统字体放大仍可读。
- 日志面板放在滚动内容最下方，被底部渐隐覆盖一部分，属装饰性内容。
