# 验收与检查（v0.1.0-beta.1）

真机：Redmi K60 Ultra（`6D8H6TXSDYXC85PZ`），Android 14 / SDK 34 / arm64-v8a。

## 一、工程检查

| 检查 | 命令 | 结果 |
| --- | --- | --- |
| 全量单测 + lint | `./gradlew check` | BUILD SUCCESSFUL（179 tasks） |
| SDK Release AAR | `./gradlew :sdk:assembleRelease` | 成功，113 KB |
| 三个 APK Release | `./gradlew :app-manager:assembleRelease :fixtures:alpha:assembleRelease :fixtures:beta:assembleRelease` | 成功，R8 未报错 |
| 签名 | `apksigner verify --print-certs` | 三份 APK 签名互不相同（Manager/Alpha/Beta） |
| 产物版本号 | `aapt2 dump badging` | 三份 APK 均为 `versionCode=100` / `versionName=0.1.0-beta.1`（修复了变量遮蔽导致的空版本号） |

## 二、A01–A20

20 个用例全部通过，`docs/acceptance/evidence/<编号>/result.json` 为机器可读断言，`README.md` 为结论与日志摘录。
索引与已知限制见 `docs/acceptance/README.md`。

汇总：`python3 - <<'PY'` 遍历 20 份 result.json，`all-pass: True`。

关键判据（挑与 PRD 最相关的）：

- **A02 零成本复用**：`ensure key=embedding-large result=Ready network=0 elapsedMs=86`，服务端 0 字节。
- **A16 单份实体**：共享目录 590.7 MiB、App 私有 0 KiB；FD 直读 1 MiB 且 `fdSeekable=try`。
- **A07 并发**：两 App 同时 ensure，服务端共送出 157,291,226 字节（≈1× 包体），只有一个 READY。
- **A08 续传**：`resumedFrom=9437184`，跨进程接管成功。
- **A09 故障**：坏 206 → `TRANSFER_FAILED`；哈希不符 → `HASH_MISMATCH`；两种都无 READY。
- **A12/A14 锁语义**：持句柄时删除 `Busy`；持锁进程被 force-stop 后 3.5 s 内另一进程删除成功。

## 三、已知限制（写入证据，不掩盖）

1. A13 删除期 I/O 错误：本机 SAF 无法注入，`CLEANUP_PENDING` 只由代码路径保证；
2. A15 不支持提供方 / 拔卡 / 同名目录未实测（只有系统外部存储一个提供方）；
3. A10 低磁盘未实测（可用 700 GB+）；
4. A20 只有 3 个签名，第 4 个业务签名随接入试点补齐；
5. Android 14 以下未实测。

## 四、发布产物

`dist/v0.1.0-beta.1/`：

```
788eb9d60d2b940cbc70b21eb66a17c72a1a627c2649c902c82b4a56b45a4c1f  modelshelf-sdk-0.1.0-beta.1.aar
2b5114fadd321b87173072b157192d6da50b4429431e7bdcd21794c49fd01dd9  modelshelf-fixture-alpha-0.1.0-beta.1.apk
12cda243094ef0c9eb589a7d9b5512420df251bd3ae05c4e29739601026f7b39  modelshelf-fixture-beta-0.1.0-beta.1.apk
2341abe8bfa946420b426eed8eda9ed783c4e1813f6632b1d2995e399e80406f  modelshelf-manager-0.1.0-beta.1.apk
```

发布说明：`docs/release_notes_v0.1.0-beta.1.md`（接入示例、产物表、复现步骤）。
Git tag：`v0.1.0-beta.1`。

## 结论

内测范围（SDK + 中心 App + 两个夹具）的验收项全部有真机证据；已知限制均已写明并在发布说明中对外声明。
可以发布。
