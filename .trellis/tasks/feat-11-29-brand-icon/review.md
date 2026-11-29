# Review：应用 ModelShelf 品牌图标

- 图标只从 `icons/` 单一来源合并，App 内不再另画；后续换标只改 `icons/` 再整目录复制。
- `android:roundIcon` 复用同一自适应图标：圆形启动器会按形状裁切，不需要单独的圆版。
- App 内标志用 `ColorFilter.tint(nativeColors().ink)`，与 Native 风格「单色、随文字」一致；
  没有把标志做成彩色或加底板。
- 启动器背景色 `#171717` 与前景 `#F9F9F7` 的对比度满足图标可读性，未改 `NativeTokens`。
- 未改夹具的图标与名称：夹具是验收工具，不是品牌出口。
