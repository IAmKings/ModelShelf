# Check：应用 ModelShelf 品牌图标

| 项 | 结果 |
| --- | --- |
| 资源合并 | `icons/android/res/` 整目录复制到 `app-manager/src/main/res/`：五档 `mipmap-*dpi/ic_modelshelf.png`、`mipmap-anydpi-v26`、`mipmap-anydpi-v33`、`drawable/ic_modelshelf_{foreground,mark,monochrome}.xml`、`values/modelshelf_icon_colors.xml` |
| 清单 | `android:icon` 与 `android:roundIcon` 都指向 `@mipmap/ic_modelshelf`；`android:label` 仍为 `ModelShelf` |
| APK 校验 | `aapt2 dump badging app-manager-debug.apk` 的 `application-icon-*` 全指向 `res/mipmap-anydpi-v33/ic_modelshelf.xml` |
| App 内品牌区 | 「关于」页顶部渲染 `ic_modelshelf_mark`（34dp，跟随 `nativeColors().ink`）+「ModelShelf / 一份模型，多个应用共用」；真机截图 `docs/design/shots/about-brand.png` |
| 深色适配 | 标志为单色 VectorDrawable + tint，深色主题下随文字色变浅；主题三态未改动 |
| 文档 | `docs/brand.md`（源文件、颜色、用法、验收）；README 与 AGENTS「品牌」段指向它 |
| 门禁 | `./gradlew check` EXIT=0 |
