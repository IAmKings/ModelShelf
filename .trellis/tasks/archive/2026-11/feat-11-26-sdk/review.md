# 检查：锁引用计数

## 改了什么

| 文件 | 改动 |
| --- | --- |
| `sdk/src/main/kotlin/com/modelshelf/sdk/internal/LockFile.kt` | `LockHandle` 改为接口；原类改 `FileLockHandle`；新增 `SharedLockRegistry` 与 `SharedLease`；`LockFile.sharedKey()` |
| `sdk/src/main/kotlin/com/modelshelf/sdk/internal/SafeModelLibrary.kt` | `LockFiles.tryShared` 走引用计数注册表 |
| `sdk/src/test/kotlin/com/modelshelf/sdk/internal/SharedLockRegistryTest.kt` | 6 个单测 |
| `testing/.../FixtureActivity.kt` | 新增「双句柄」按钮与 `twoHandles()` 探针 |
| `scripts/acceptance/run_case.py` | 新增 `A22` |

## 验证

- `./gradlew check`：182 tasks，绿。
- `A22`：`handles step=open_second result=OK` → `close_first result=OK` → `handles result=PASS`。
- `A12`：`delete … result=Busy` → 释放后 `result=Deleted` → 可重下。
- `A14`：跨进程 Busy → force-stop → 3.5s 删除成功。
- `A07`：服务端共送出 157,291,226 字节（≈1×），单一 READY，staging 为空。

## 有意保留的边界

- 排他锁不做进程内共享（见 design.md）：写者必须唯一。
- 进程内登记表不按 Activity 生命周期清理：租约由句柄关闭驱动，句柄泄漏等于锁泄漏，这是有意的
  「谁开谁关」语义，与 PRD §5.1.3 一致。
