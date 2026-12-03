> **已被 [v0.1.0-beta.15](release_notes_v0.1.0-beta.15.md) 取代。**

# v0.1.0-beta.14 发布说明

发布日期：2026-12-01

## 这次只改签名链路

- 新增项目专用 release 钥匙（`CN=ModelShelf Release`），本地与 CI 共用；
  certificate SHA-256 `CD:14:85:C5:…:1F:D4`。
- release workflow 改为从 GitHub Secrets 注入钥匙；缺少 Secrets 直接失败，
  不再用一次性的 `CN=ModelShelf CI Demo` 钥匙产出「装不上」的资产。
- `gen_ci_keystore.sh` 降级为本地/PR 临时用途。

## 升级方式（一次性）

beta.13 及更早的安装包用的是本地测试钥匙或 CI 一次性钥匙，**无法覆盖安装**：

```bash
adb uninstall com.modelshelf.manager
adb install modelshelf-manager-0.1.0-beta.14.apk
```

从 beta.14 起，后续版本可以在应用内直接更新（ReleaseKite 下载 → 签名一致 → 系统安装器）。

## 产物

| 文件 | 大小 |
| --- | --- |
| `modelshelf-core-0.1.0-beta.14.jar` | 208,957 |
| `modelshelf-manager-0.1.0-beta.14.apk` | 2,027,491 |
| `modelshelf-sdk-0.1.0-beta.14.aar` | 185,731 |
| `SHA256SUMS` | 见 Release |

签名（APK）：`CD:14:85:C5:AF:45:1B:A4:70:8B:92:8E:59:7F:CB:26:40:54:2F:2C:B8:B1:15:EA:BD:66:B5:32:75:FE:1F:D4`

## 验收

- 本地 release 构建与 Release 资产 `apksigner verify --print-certs` 一致。
- A39/A40（主题与更新检查）保持通过；A40 的安装阶段仍以「到达系统安装器」为通过标准。
- `./gradlew check` 绿；公开 API 未变。
