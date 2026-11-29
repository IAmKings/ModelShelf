> 已被 beta.10 取代，见 [release_notes_v0.1.0-beta.10.md](release_notes_v0.1.0-beta.10.md)。

# ModelShelf v0.1.0-beta.9

内测版。这一版改界面边缘与品牌，不涉及 SDK 契约（`modelshelf-sdk` 版本号随包升到 beta.9，
公开 API 与 beta.8 完全一致）。

## 本版变化

- **状态栏延伸到边缘**：管理 App 改为 edge-to-edge，顶部冷雾渐变一直铺到屏幕边缘；
  系统栏透明、图标明暗随主题切换；滚动时正文在状态栏下方被裁切，不会再和时钟叠在一起。
- **深色模式顶部色带**：修掉 `scenic` 渐变里写死的暖白色，深色下不再出现一条横向亮带。
- **品牌图标**：启动器图标、Android 13 单色主题图标、「关于」页品牌区统一为 `icons/` 里的
  折叠 M 标志，规则见 [brand.md](brand.md)。

## 产物

| 文件 | SHA-256 |
| --- | --- |
| `modelshelf-sdk-0.1.0-beta.9.aar`（170 KB） | `f3c6db38f808b469ae8adf5430e4ad44fbe24f84210d54883f3387baf32d4f13` |
| `modelshelf-core-0.1.0-beta.9.jar`（189 KB） | `4ba515741dabbef91b865094688c54b6f47ccbf994aec8d2a8cc2a3c0efab3ce` |
| `modelshelf-manager-0.1.0-beta.9.apk`（2.0 MB） | `0f4075f1bfbd31ce621f51f9c9c493f83211dffd61988456443c7d0f88ca6690` |

哈希取自 GitHub Release 的 `SHA256SUMS`（CI 重建产物；本地 `dist/` 已同步成同一份文件，SDK AAR 可复现）。

`aapt2` 校验：`versionCode=100`、`versionName=0.1.0-beta.9`、`application-label='ModelShelf'`。
签名证书 `SHA-256: 6d80e5e4…a4f7`（与 beta.7/beta.8 同一把测试钥匙）。
产物不含验收夹具（`release.yml` 有守卫，`package_release.sh` 只有显式 `--with-fixtures` 才打）。

## 升级

覆盖安装即可，持久授权与已下载模型不受影响；主题选择保留上次设置。

```bash
adb install -r modelshelf-manager-0.1.0-beta.9.apk
```

## 已知限制

- 状态栏适配在小米 23078PND5G（Android 14）实测；其他 ROM 的挖孔/胶囊位置未走查。
- release 包不可 `run-as`，涉及私有目录文件断言的用例（A33/A36/A38）仍以 debug 证据为准。
- SDK 行为无变化；A01–A40 的既有结论沿用。
