# 评审：应用名统一为 ModelShelf 并按 Native 风格重构界面

## 结论

通过。界面层整体替换，SDK/存储契约/协议未改；验收脚本依赖的文案保持原样，37 条用例仍可驱动。

## 改动面

- 新增 `:design` 模块：`NativeTokens.kt`（唯一 token 源）、`NativeComponents.kt`（背景/玻璃面板/行/数字/按钮/进度带/胶囊页签/页面骨架）。
- `ManagerUi.kt` 整份重写为 Native 六页；`ManagerController` 只新增 `selectModel(key)`（设置所选 + 日志）。
- `AndroidManifest.xml` 的 `android:label` 改为 `ModelShelf`；`AGENTS.md` 模块表补 `:design` 与夹具 C。
- `ui.py` 点击策略改为精确匹配优先、子串兜底；`run_case.py` 补 A26 的 `@case` 注册。

## 契约与合规

- 页面动作全部复用既有 controller 方法，没有新增网络/存储路径。
- 没有引入未锁定依赖：`material-icons-core`/`extended` 走 Compose BOM，版本由 `libs.versions.toml` 锁定。
- 无颜色写死在页面代码里，全部来自 `NativeTokens`。
- 公开 API 基线 143 行，与发布 AAR 一致。

## 有意的取舍

- 图标用 Material Outlined，未自绘线性图标集；规范允许线图标，视觉未逐像素对齐。
- 玻璃保持 96% 不透明度以保留氛围；不做磨砂模糊（性能与依赖成本）。

## 未做

- 深色主题切换入口（`NativeTokens.Dark` 已备，界面暂固定 Light）。
- 平板/横屏断点布局。
