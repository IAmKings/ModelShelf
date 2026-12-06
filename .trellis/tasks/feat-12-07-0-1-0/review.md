# 审查结论（review）

## 变更范围

- `sdk/.../SafeModelLibrary.kt`：`verify()` 对「清单存在但无法解析」改报 `IO_ERROR`（AUD-01）。
- `app-manager/build.gradle.kts`：release 开启 `isShrinkResources = true`。
- `scripts/package_release.sh`：夹具构建改为 `--with-fixtures` 才执行；versionCode 改为 `base*10 + 通道位`。
- 文档：`docs/audit_v0.1.0.md`、`docs/release_checklist_v0.1.0.md`、`CHANGELOG.md`、`docs/ci_and_release.md`、`AGENTS.md`。

## 契约影响

- 无公开 API 变化（`verify` 的返回类型与错误码集合不变，仅错误码选择更准确）。
- `verify_public_api.py` 与基线完全一致（1700 行）。
- versionCode 规则变化只影响发布脚本，不影响运行时。

## 风险与取舍

- AUD-02（`Thread.sleep`）与 AUD-03（targetSdk 35）保留，理由见审计报告；前者写进契约，后者写进兼容矩阵。
- `package_release.sh` 的 versionCode 变更是一次性跳变：0.1.0 = 1002，之后 beta 从 1010 起，升序成立。
