
## A65 私有库检测共享授权 · 未通过

- ✅ 切到私有库 — 12-08 03:08:39.347 31027 31813 I MANAGER : 03:08:39 open status=AVAILABLE kind=APP_PRIVATE opaque=cf805251fc50d213
- ✅ 检测到可升级的共享位置 — 12-08 03:08:39.350 31027 31813 I MANAGER : 03:08:39 upgrade available=e97ede9619f1db6e name=ModelLibrary
- ❌ 私有库里有模型 — 超时
- ✅ 迁移成功并切到共享库 — 12-08 03:14:40.425 31027 31812 I MANAGER : 03:14:40 upgrade migrated imported=0 skipped=0 failed=0 bytes=0
- ✅ 迁移记录可见 — 12-08 03:14:40.463 31027 31812 I MANAGER : 03:14:40 migrations count=1 com.modelshelf.fixture.alpha:smoke-tiny:completed

私有库不主动切换；检测到共享授权才提示，用户选择后才迁移并复用共享实体。

## A65 私有库检测共享授权 · 未通过

- ✅ 切到私有库 — 12-08 03:15:55.071  4875  5041 I MANAGER : 03:15:55 open status=AVAILABLE kind=APP_PRIVATE opaque=cf805251fc50d213
- ✅ 检测到可升级的共享位置 — 12-08 03:15:55.074  4875  5041 I MANAGER : 03:15:55 upgrade available=e97ede9619f1db6e name=ModelLibrary
- ❌ 私有库里有模型 — 超时
- ✅ 迁移成功并切到共享库 — 12-08 03:21:20.733  4875  5055 I MANAGER : 03:21:20 upgrade migrated imported=0 skipped=0 failed=0 bytes=0
- ✅ 迁移记录可见 — 12-08 03:21:20.782  4875  5055 I MANAGER : 03:21:20 migrations count=1 com.modelshelf.fixture.alpha:smoke-tiny:completed

私有库不主动切换；检测到共享授权才提示，用户选择后才迁移并复用共享实体。

## A65 私有库检测共享授权 · 通过

- ✅ 切到私有库 — 12-08 03:23:24.964  9411  9623 I MANAGER : 03:23:24 open status=AVAILABLE kind=APP_PRIVATE opaque=cf805251fc50d213
- ✅ 检测到可升级的共享位置 — 12-08 03:23:24.967  9411  9623 I MANAGER : 03:23:24 upgrade available=e97ede9619f1db6e name=ModelLibrary
- ✅ 私有库里有模型 — manifest.json
payload
ready.json
- ✅ 迁移成功并切到共享库 — 12-08 03:24:27.013  9411  9623 I MANAGER : 03:24:27 upgrade migrated imported=0 skipped=1 failed=0 bytes=0
- ✅ 迁移记录可见 — 12-08 03:24:27.093  9411  9630 I MANAGER : 03:24:27 migrations count=2 com.modelshelf.manager:smoke-tiny:completed;com.modelshelf.fixture.alpha:smoke-tiny:completed

私有库不主动切换；检测到共享授权才提示，用户选择后才迁移并复用共享实体。
