
## A66 无共享授权不提示迁移 · 未通过

- ❌ 撤销共享授权 — 超时
- ✅ 切到私有库 — 12-08 02:56:43.058 25514 25696 I MANAGER : 02:56:43 open status=AVAILABLE kind=APP_PRIVATE opaque=cf805251fc50d213
- ✅ 没有可升级位置 — 12-08 02:56:43.060 25514 25696 I MANAGER : 02:56:43 upgrade available=none

没有持久授权时 pendingSharedUpgrade() 返回 null，提示不出现。

## A66 无共享授权不提示迁移 · 未通过

- ❌ 撤销共享授权 — 超时
- ✅ 切到私有库 — 12-08 03:07:54.312 30918 31074 I MANAGER : 03:07:54 open status=AVAILABLE kind=APP_PRIVATE opaque=cf805251fc50d213
- ✅ 没有可升级位置 — 12-08 03:07:54.314 30918 31074 I MANAGER : 03:07:54 upgrade available=none

没有持久授权时 pendingSharedUpgrade() 返回 null，提示不出现。

## A66 无共享授权不提示迁移 · 通过

- ✅ 撤销共享授权 — 12-08 03:21:32.682  5009  7892 I MANAGER : 03:21:32 已撤销 1 项持久授权（夹具的授权不受影响）
- ✅ 切到私有库 — 12-08 03:21:36.876  5009  7892 I MANAGER : 03:21:36 open status=AVAILABLE kind=APP_PRIVATE opaque=cf805251fc50d213
- ✅ 没有可升级位置 — 12-08 03:21:36.878  5009  7892 I MANAGER : 03:21:36 upgrade available=none

没有持久授权时 pendingSharedUpgrade() 返回 null，提示不出现。
