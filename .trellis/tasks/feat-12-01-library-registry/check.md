# 检查：多库注册表与共享模型策略

## 已完成

- `:core`：`ModelPolicy`/`ModelRule`、`LibraryLayout.POLICY_JSON`，`rootEntries` 增加该文件；
  `ContractModelTest` 的根条目断言同步。
- `:sdk`：`ModelLibrary.policy()`/`savePolicy()` 默认实现；`SafeModelLibrary` 读策略（版本过高抛
  `SCHEMA_UNSUPPORTED`）、库锁内原子写并填 `updatedAtMillis`/`updatedBy`；`PolicyCodec` 编解码。
- `:app-manager`：
  - `ManagerController`：`libraries` 注册表（prefs `modelshelf-libraries/roots`，上限未限制但按
    `lastUsedAt` 倒序）、`registerLibrary/switchLibrary/forgetLibrary/renameLibrary`、
    `policyEnabled/policyVersion/policyMirrors`、`loadPolicy/savePolicy/togglePolicyEnabled`。
  - `ManagerUi`：存储位置页「已知库根」面板（切换/移除/清空）、模型列表页「共享模型策略」面板
    （启用切换、默认版本、镜像、读取/保存）。
- `:testing`：夹具「读取策略」按钮，日志 `policy model=… exists=… enabled=… updatedBy=…`。
- 验收脚本：A51（两库切换/移除）、A52（策略写入与跨 App 读取），`--list` 可见、py_compile 通过。
- 文档：`integration_guide` §13、`api_contract`「beta.13 增量」。
- `./gradlew check :core:jar :sdk:assembleRelease` 绿；API 基线 1535 行（`--update` 后一致）。

## 待补

- A51/A52 真机执行与证据（设备离线，不得标记通过）。
- A49/A50 仍待设备。
