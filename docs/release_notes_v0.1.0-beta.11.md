# ModelShelf v0.1.0-beta.11

> 取代 `v0.1.0-beta.10`。只改清单与传输，不动存储布局、锁协议与已发布包的 `packageDigest`。

## 变化

- **清单文件支持有序多源**：`files[]` 可写 `urls: [...]`（`url` 仍可用，`urls` 优先）。
  4xx 立即切源；5xx/429 退避后切源；`Content-Length` 与 `size` 不符切源；下载完摘要不符切源；
  全失败时 `TRANSFER_FAILED` 的 message 逐源列出原因。
- **进度带源信息**：`TransferProgress.sourceIndex/sourceCount`（默认 1/1），切源不会把进度归零。
- **不变**：`contentId()` 仍只取 `path/size/sha256`，加 `urls` 不会让已装包被判新包（A45 的证据里
  `packageDigest` 与 beta.10 相同）。
- 管理 App 版本号、`SdkContract.SDK_VERSION`、示例工程默认坐标同步到 `0.1.0-beta.11`。

## 产物（本地构建；CI 重签后 manager 哈希会不同）

| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `modelshelf-core-0.1.0-beta.11.jar` | 204260 | `061b783980bea1a8f3cc6a8ed42799873f8e0d90fe95e63ce647ea2d8444a057` |
| `modelshelf-manager-0.1.0-beta.11.apk` | 2011107 | `945d45921199cf09d50c8d319e8c95c07fdeb16b8588ba53f33260fb9df30757` |
| `modelshelf-sdk-0.1.0-beta.11.aar` | 181310 | `ec78a6d0a364b862e7872b81ccf34468cfda852ba298945154f0a2c7d068059f` |

签名：Manager `CN=ModelShelf Manager` / `6d80e5e4…a4f7`（本地正式钥匙）。

## 验证

- `./gradlew check` 绿，公开 API 基线 1497 行一致（含 `ModelFile.urls`、`TransferProgress.sourceIndex`）。
- A45/A46/A47 通过；A43/A44/A09 回归通过。
- 已知限制：长度只按 `Content-Length` 预判；切源从头下载，不跨源复用分片。

## 复现

```bash
python3 scripts/gen_models.py --force
python3 scripts/mock_server.py --models models --port 8080 \
  --log docs/acceptance/evidence/logs/server.jsonl &
adb reverse tcp:8080 tcp:8080
./scripts/package_release.sh v0.1.0-beta.11
```
