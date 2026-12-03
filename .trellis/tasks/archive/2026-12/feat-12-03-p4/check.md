# 检查：全盘权限零拷贝

## 门禁

- `./gradlew check :core:jar :sdk:assembleRelease`：BUILD SUCCESSFUL。
- 公开 API 基线 1505 行，`verify_public_api.py` 复跑「完全一致」；旧两参/四参签名仍在。
- `AllFilesPathTest`：5 例（相对根、可读文件 canonical、越界、`Android/data`、不存在）全绿。

## 真机

| 用例 | 结果 | 证据 |
| --- | --- | --- |
| A55 | 通过 | 未授权：`allFiles path=unavailable read=65536/65536`，读不依赖真实路径 |

## 已知限制

- MIUI 拒绝 `adb shell appops set MANAGE_EXTERNAL_STORAGE allow`，读回仍是
  `default; rejectTime=…`；真机无法验证「真实路径」分支，改为 `AllFilesPathTest` 覆盖映射与边界。
- `cache()` 跳过复制的分支同样依赖真实路径可用，当前只在代码层面保证，未在真机触发。
