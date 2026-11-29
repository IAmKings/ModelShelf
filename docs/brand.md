# 品牌标志

ModelShelf 的唯一品牌标志是「折叠 M + 中间一份模型文件 + 底层三个槽」的单色图形。
三个槽表示多个 App 各自取用同一份共享模型。

## 源文件（`icons/`）

| 文件 | 用途 |
| --- | --- |
| `icons/ModelShelf_Icon.svg` | 完整单色标志（矢量原稿） |
| `icons/ModelShelf_Icon_Small.svg` | 16–24 px 小尺寸版本，保留文件与叠层轮廓 |
| `icons/ModelShelf_Icon.png` | 1024 × 1024 透明 PNG |
| `icons/ModelShelf_Icon_Preview.png` | 浅底/深底/实际像素尺度的预览 |
| `icons/android/res/` | 五档 mipmap PNG、Adaptive Icon、Android 13 单色主题图标 |

Android 应用里的落地位置是 `app-manager/src/main/res/`（从 `icons/android/res` 整目录合并）：

- `mipmap-*/ic_modelshelf.png`：五档启动器图标；
- `mipmap-anydpi-v26/ic_modelshelf.xml`：自适应图标（背景 `#171717`，前景在 66 dp 安全区内）；
- `mipmap-anydpi-v33/ic_modelshelf.xml`：Android 13+ 主题图标（`ic_modelshelf_monochrome`）；
- `drawable/ic_modelshelf_mark.xml`：透明底标志，App 内使用（「关于」页品牌区）；
- `values/modelshelf_icon_colors.xml`：启动器背景色。

清单里 `android:icon` 与 `android:roundIcon` 都指向 `@mipmap/ic_modelshelf`。

## 颜色

| 用途 | 值 |
| --- | --- |
| 标志主色（浅底） | `#171717` |
| 启动器背景 | `#171717` |
| 启动器前景 | `#F9F9F7` |

界面里标志跟随文字色（`nativeColors().ink`），不额外上色；深色主题下自动变浅，因此不做「彩色图标」。

## 用法

- 启动器图标、App 内品牌区、README 头图使用同一份几何，**不要**再画第二版。
- 最小尺寸 16 px；小于 24 px 时改用 `ModelShelf_Icon_Small.svg`。
- 四周留白不小于图形高度的 1/4；不要加投影、描边、渐变或圆角底板。
- 不要把标志放进彩色方块里，也不要与「模型库」「ModelLibrary」等旧称做组合标。

## 验收

- `aapt2 dump badging app-manager-debug.apk` 中 `application-icon-*` 指向 `res/mipmap-anydpi-v33/ic_modelshelf.xml`；
- 真机「关于」页品牌区与启动器图标一致（截图 `docs/design/shots/about-brand.png`）。
