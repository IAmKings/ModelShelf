# 设计：锁引用计数与同进程重入

## 变更点

1. `LockHandle` 由 `class` 改为 `interface`（`path` / `isShared` / `isHeld` / `close()`），
   原实现改名 `FileLockHandle`，一次 `tryLock` 对应一个实例。
2. 新增 `SharedLockRegistry`（进程级 `object`）：
   - 键 = `store.opaqueRootId + "|" + locks/<digest>.lock`，不同库根互不干扰；
   - 进程内第一次取共享锁时执行真实 `tryLock`，之后仅 `refs += 1` 并返回 `SharedLease`；
   - `SharedLease.close()` 幂等，`refs` 减到 0 时移除登记并释放底层 `FileLockHandle`；
   - 底层锁意外失效（`isHeld == false`）时丢弃旧登记、重新争取一次，避免死锁在坏状态上。
3. `LockFiles.tryShared(digest)` 改走 `SharedLockRegistry.acquire(lockFile.sharedKey()) { lockFile.tryShared() }`；
   `sharedOrBusy` 复用同一路径。

## 为什么排他锁不进注册表

`ensure`/`delete` 的互斥目的是「单写者」。若排他锁也按引用计数复用，
同进程两次 `ensure` 会同时通过锁检查并同时写 `staging/<digest>/payload`，
直接破坏 A07「只有一份真实传输」的结论。因此排他锁保持 `tryLock` 原语义：
同进程或跨进程已持有 → 返回 `null` → 调用方按契约收敛为 `BUSY`。

## 生命周期

- `openModel` 成功 → `Handle` 持有 `SharedLease`；`Handle.close()` 关 PFD 并释放租约。
- 关闭顺序无关：任意句柄关闭只减计数，不触碰底层锁。
- 进程死亡仍由内核释放底层锁（A14 结论不变，因为底层锁始终只有一个）。

## 测试

- 单测 `SharedLockRegistryTest`：复用一次打开、最后一个引用释放、重复 close 幂等、不同键独立、
  取锁失败不留登记、底层失效后重建。
- 真机 `A22` 覆盖端到端；`A07/A12/A14` 回归跨进程语义。
