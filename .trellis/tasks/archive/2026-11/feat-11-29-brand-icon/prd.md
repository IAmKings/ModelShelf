# PRD：应用 ModelShelf 品牌图标

## 背景

`icons/` 已备齐 ModelShelf 标志（折叠 M + 模型文件 + 三个槽）、Android 五档 mipmap、
Adaptive Icon、Android 13 单色主题图标与透明底 VectorDrawable。管理 App 目前仍用系统默认图标。

## 目标

1. 把 `icons/android/res/` 合并进 `app-manager/src/main/res/`，清单 `android:icon`/`android:roundIcon`
   指向 `@mipmap/ic_modelshelf`，启动器图标与主题图标生效。
2. 「关于」页顶部用 `ic_modelshelf_mark` 建立品牌区（标志 + ModelShelf + 一句话说明），
   颜色跟随 Native 主题文字色。
3. 写 `docs/brand.md` 作为品牌单一事实来源（源文件、颜色、最小尺寸、禁忌、验收方式），
   README 与 AGENTS 指向它。

## 非目标

- 不改夹具应用图标（夹具是验收工具，不是品牌出口）。
- 不重画标志、不做彩色变体、不做启动页。
- 不改 `NativeTokens` 配色与主题三态。

## 验收

| 编号 | 判据 |
| --- | --- |
| B1 | `aapt2 dump badging` 的 `application-icon-*` 全部指向 `res/mipmap-anydpi-v33/ic_modelshelf.xml` |
| B2 | 真机「关于」页品牌区正确渲染标志与文案（截图 `docs/design/shots/about-brand.png`） |
| B3 | 深色主题下标志颜色随 `nativeColors().ink` 变化，无固定深色导致的不可见 |
| B4 | `docs/brand.md` 存在且 README/AGENTS 链接可达；`./gradlew check` 绿 |
