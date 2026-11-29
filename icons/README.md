# ModelShelf 图标

主标志是折叠 M，中央为一份模型文件，底层的三个槽代表多个 App 各自取用共享模型。

- `ModelShelf_Icon.svg` 为完整单色标志。
- `ModelShelf_Icon.png` 为 1024 × 1024 透明图。
- `ModelShelf_Icon_Small.svg` 建议用于 16–24 px。它保留模型文件和层叠轮廓。
- `ModelShelf_Icon_Preview.png` 展示浅底、深底和实际像素尺寸。
- `android/res/drawable/ic_modelshelf_mark.xml` 是透明底的深色 VectorDrawable，可用于 App 内部。
- `android/res` 提供五档 PNG、Adaptive Icon 和 Android 主题图标资源。将目录内容合并到应用模块的 `src/main/res`，在清单的 `application` 上将 `android:icon` 指向 `@mipmap/ic_modelshelf`。

完整标志色为 `#171717`。启动器使用深色背景和 `#F9F9F7` 前景。前景在 108 dp 画布中满足 66 dp 居中安全区。

已使用 Android SDK 36 的 AAPT2 编译并链接资源。预览图是基于资源几何生成的效果图。
