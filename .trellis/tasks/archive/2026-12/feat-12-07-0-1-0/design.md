# 设计：0.1.0 发布前审查怎么跑

## 总原则

审查不是「读一遍」，而是**用可复现的命令与证据说话**。每一层都留命令 + 输出摘要，结论写进
`docs/audit_v0.1.0.md`；不能复现的发现一律记为「待验证」，不算通过。

## 四个阶段

### 阶段 1：门禁基线（只跑，不改）

```bash
./gradlew clean check                       # 构建 + 单测 + lint
python3 scripts/verify_public_api.py        # 公开 API 与基线
./scripts/check_consumer.sh 0.1.0-beta.20   # 独立消费方编译
./gradlew :sdk:assembleRelease :app-manager:assembleRelease
```

记录：任务数、用例数、lint error/warning 计数、基线行数、产物大小与 SHA-256。

### 阶段 2：静态扫描 + 逐模块阅读

扫描（全部可 grep）：

| 检查 | 方法 |
| --- | --- |
| 吞异常 | `catch (.*Throwable`、`runCatching {` 后无分支、`?: return` 静默兜底 |
| 资源 | `openFileDescriptor|openInputStream|openOutputStream` 是否都在 `use`/`close` 内 |
| 锁顺序 | `tryExclusive|tryShared` 调用点核对「库锁→包锁、读共享、写独占」 |
| 线程 | `CoroutineScope(`、`Executors`、`Thread(` 是否可取消/有上限 |
| 日志泄露 | `Log\.` 里是否出现 `content://`、绝对路径、token、SHA 全文 |
| 密钥 | 仓库内 `password|token|secret|Bearer ` 字面量；`keystore.properties` 是否被 ignore |
| 遗留标记 | `TODO|FIXME|XXX|HACK`，逐条判断转 issue 或删除 |

模块阅读顺序（按风险）：`sdk/internal/{SafPathStore,LockFile,TransferEngine,SafeModelLibrary,ModelCache,LegacyImporter}` → `core/*` → `app-manager/{ManagerController,TransferService}` → 测试与脚本。

判定标准（阻断项）：

- 可能导致**数据错误**（坏包被判 Ready、摘要校验被跳过）；
- 可能导致**死锁/锁泄漏**（锁顺序反、异常路径不释放）；
- 可能导致**隐私/凭证泄露**（日志、异常消息、备份）；
- **公开 API 破坏**或文档与行为矛盾到会让接入方写错代码；
- 发布流程不可复现（签名、版本号、产物缺失）。

其余记为 P1/P2 backlog，附文件与行号。

### 阶段 3：安全与发布演练

- `AndroidManifest.xml` 合并结果：`aapt2 dump xmltree` 看 exported、provider、permission；
- `apksigner verify`（v1/v2/v3）、`keytool -printcert`；
- 发布演练：`scripts/package_release.sh v0.1.0-rc.0`（不推 tag）→ 校验 `versionCode=10000`、`versionName=0.1.0`、SUMS 可校验；
- 备份/日志：`adb backup` 不含密钥；日志脱敏抽检 3 条路径。

### 阶段 4：修复与复验

阻断项按「先写失败用例 → 修 → 复跑相关验收」处理；每条修复补一行回归证据。非阻断项写入
`docs/audit_v0.1.0.md` 的 Backlog 表（编号 `AUD-01…`，含文件:行号与影响面）。

## 证据落盘

```
docs/audit_v0.1.0.md          # 结论、已修、已知限制、backlog
docs/release_checklist_v0.1.0.md
docs/acceptance/evidence/audit-<phase>/…
```

## 风险与回滚

- 审查期间不改版本号、不打 tag；所有修复在 `main` 上单独提交，任一提交可 revert。
- 若发现需要改公开 API 的阻断项，停在 `0.1.0-rc` 而不发正式版，改完重新走一遍门禁。
