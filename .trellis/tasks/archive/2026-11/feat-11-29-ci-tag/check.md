# 检查

## 流水线实测

| 运行 | 触发 | 结论 |
| --- | --- | --- |
| 46163636835 | push main | 失败：Compose 2026.11 要求 compileSdk 37.1，CI 回落 36 |
| 46164048052 | push main | 取消（前一次提交被后续提交取代） |
| 46164071577 | push main | 绿：check / AAR + API 基线 / debug 冒烟 全通过 |
| 46164562878 | tag v0.1.0-beta.7 | 绿：打包 + 校验 + 发布 Release |
| 46167951700 | push main（文档） | 绿 |

## Release 资产

`gh release download v0.1.0-beta.7` 后 `shasum -a 256 -c SHA256SUMS`：

```
modelshelf-core-0.1.0-beta.7.jar: OK
modelshelf-manager-0.1.0-beta.7.apk: OK
modelshelf-sdk-0.1.0-beta.7.aar: OK
```

## 消费方编译验证

独立工程 `/tmp/ms-consumer`（AGP 9.5.2、compileSdk 37.1、JDK 21）引用 Release 里的
`modelshelf-sdk-0.1.0-beta.7.aar` + `modelshelf-core-0.1.0-beta.7.jar`，
调用 `ModelLibrarySdk.open` / `LibraryOpen` / `TransferPolicy`，`assembleDebug` 通过（1.6M APK）。

踩坑记录：AGP 9 内置 Kotlin 2.2.0 读不了 2.4.0 元数据；在根 `buildscript` 加
`classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")` 后通过，已写入 README。

## 已知限制

- CI 签名与本地测试钥匙不同，APK 不能互相覆盖安装。
- CI 不跑真机用例（A01–A38 仍靠本地真机证据）。
- 未发布夹具 APK。
