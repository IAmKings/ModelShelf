# 安全评审材料包

给业务方安全/合规评审用的一页索引，逐项指向可验证的事实。

## 1. 身份与签名

- 管理 App `com.modelshelf.manager`：`versionCode=100`，签名 `SHA-256 6d80e5e4…a4f7`（beta.6–beta.8 一致）。
- 验收夹具 `com.modelshelf.fixture.{alpha,beta,gamma}`：各自独立签名（`0dcab51c…`、`7c56155a…`、`4cd947a5…`），
  用来证明「多个不同签名 App 读同一份共享内容」。
- CI 发布用一次性测试签名（`scripts/gen_ci_keystore.sh`），**不能**覆盖正式安装包；正式发版必须用与已装包一致的钥匙。

## 2. 数据落点与可见性

- 共享目录由用户通过系统选择器授权（`ACTION_OPEN_DOCUMENT_TREE` + 持久授权），SDK 不申请存储权限。
- 库布局：`sdk-library.json`、`locks/`、`packages/<packageDigest>/{manifest.json,payload/,ready.json}`、
  `staging/<packageDigest>/`。只有 `ready.json` 最后写入，未完成包不会被当成可用。
- 诊断与探针不写原始 URI：位置标识是 `sha256("modelshelf-root:"+uri)[:16]`；探针文件也不含路径原文。
- 遥测默认关闭、只落本地环形缓冲（`filesDir/modelshelf-telemetry/telemetry.jsonl`），字段不含 URI/包名/路径。

## 3. 完整性校验

- 内容标识：按路径排序的文件数组 → RFC 8785 规范化 → SHA-256；包摘要即目录名，改名/替换会被识别。
- 下载：强 ETag + Range/If-Range；206 的 `Content-Range` 起点不符直接失败（不可重试），防止把坏分片拼进包。
- 逐文件 SHA-256 校验后才提交；`verify()` 全量复核；发布后外部改动会通过 `filesFingerprint` 在查询阶段降级为 `HASH_MISMATCH`。
- 已核验指纹 `verifiedAtMillis`/`filesFingerprint` 存在 `ready.json`，便于审计。

## 4. 并发与异常

- 锁键 `libraryId + packageDigest`；共享读锁用可读通道、排他写锁用可写通道；进程死亡由内核释放（真机验证）。
- 同进程共享锁按引用计数复用；排他锁不共享（保证同一时刻只有一次写）。
- 删除期间持读者存在 → `BUSY`，不会强删；删除中断 → `CLEANUP_PENDING`，可重试。

## 5. 更新通道

- ReleaseKite 走 HTTPS + GitHub host 白名单；下载后 SHA-256 + 包名/versionCode/签名校验，再交系统安装器。
- 不做静默安装；CI 测试签名与正式签名不一致时，安装器拒绝覆盖是预期（A40 证据）。

## 6. 不做什么（明确边界）

- 不静默降级：拿不到共享目录就返回 `UNAVAILABLE`/`AUTH_REQUIRED`，不会偷偷写私有目录。
- 不绕过系统安装器；不申请存储权限；不上传模型或使用数据。
- 不在日志/诊断里输出 URI 原文、用户路径或包内容。

## 7. 可复核的证据

| 主题 | 位置 |
| --- | --- |
| 验收矩阵 A01–A40 | `docs/acceptance/README.md` 与 `docs/acceptance/evidence/` |
| 契约与 API 基线 | `docs/api_contract_v0.1.0.md`、`docs/api/public_api.txt` |
| 存储契约 | `docs/Android_Shared_Model_Library_PRD_v1.0.md` §4/§5 |
| 更新与主题 | `docs/update_and_theme.md` |
| 兼容矩阵 | `docs/compat_matrix.md` |
