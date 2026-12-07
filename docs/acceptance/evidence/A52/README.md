
## A52 策略写入与跨 App 读取 · 未通过

- ✅ 夹具已绑定共享库 — 12-01 18:10:38.205  5085  8114 I FIXTURE : 夹具 A 18:10:38 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 初始策略状态可读 — 12-01 18:10:42.121  5085  8114 I FIXTURE : 夹具 A 18:10:42 policy model=smoke-tiny exists=false
- ❌ 策略保存成功 — 超时
- ❌ 策略文件在库根 — 文件不存在
- ❌ 策略内容含停用标记
- ❌ 策略记录了写入者
- ✅ 策略文件没被当成无关文件 — 出现无关文件提示
- ❌ 另一个 App 读到同一份策略 — 超时
- ✅ 删除后返回不存在 — 12-01 18:13:08.589  7280  9201 I FIXTURE : 夹具 A 18:13:08 policy model=smoke-tiny exists=false

策略由中心 App 写入、所有 App 读同一份；SDK 不据此拦截下载。

## A52 策略写入与跨 App 读取 · 未通过

- ✅ 夹具已绑定共享库 — 12-01 18:16:05.305  8167 10354 I FIXTURE : 夹具 A 18:16:05 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 初始策略状态可读 — 12-01 18:16:09.246  8167 10354 I FIXTURE : 夹具 A 18:16:09 policy model=smoke-tiny exists=false
- ❌ 选中 smoke-tiny — 超时
- ❌ 策略保存成功 — 超时
- ❌ 策略文件在库根 — 文件不存在
- ❌ 策略内容含停用标记
- ❌ 策略记录了写入者
- ✅ 策略文件没被当成无关文件 — 出现无关文件提示
- ❌ 另一个 App 读到同一份策略 — 超时
- ✅ 删除后返回不存在 — 12-01 18:19:26.256  9273 11751 I FIXTURE : 夹具 A 18:19:26 policy model=smoke-tiny exists=false

策略由中心 App 写入、所有 App 读同一份；SDK 不据此拦截下载。

## A52 策略写入与跨 App 读取 · 通过

- ✅ 夹具已绑定共享库 — 12-01 18:21:53.184 10410 12731 I FIXTURE : 夹具 A 18:21:53 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 初始策略状态可读 — 12-01 18:21:57.176 10410 12731 I FIXTURE : 夹具 A 18:21:57 policy model=smoke-tiny exists=false
- ✅ 选中 smoke-tiny — 12-01 18:22:25.299 10592 10592 I MANAGER : 18:22:25 选择模型 key=smoke-tiny
- ✅ 策略保存成功 — 12-01 18:22:47.093 10592 13061 I MANAGER : 18:22:47 policy saved model=smoke-tiny ok=true enabled=false defaultVersion=default mirrors=0
- ✅ 策略文件在库根 — yes
- ✅ 策略内容含停用标记 — {"schemaVersion":1,"updatedAtMillis":1796120566874,"updatedBy":"com.modelshelf.manager","models":{"smoke-tiny":{"enabled":false,"mirrors":[]}}}
- ✅ 策略记录了写入者 — {"schemaVersion":1,"updatedAtMillis":1796120566874,"updatedBy":"com.modelshelf.manager","models":{"smoke-tiny":{"enabled":false,"mirrors":[]}}}
- ✅ 策略文件没被当成无关文件 — 出现无关文件提示
- ✅ 另一个 App 读到同一份策略 — 12-01 18:22:58.135 11805 14516 I FIXTURE : 夹具 A 18:22:58 policy model=smoke-tiny exists=true enabled=false defaultVersion=none mirrors= updatedBy=com.modelshelf.manager
- ✅ 删除后返回不存在 — 12-01 18:23:01.656 11805 14516 I FIXTURE : 夹具 A 18:23:01 policy model=smoke-tiny exists=false

策略由中心 App 写入、所有 App 读同一份；SDK 不据此拦截下载。

## A52 策略写入与跨 App 读取 · 通过

- ✅ 夹具已绑定共享库 — 12-07 14:59:58.031 22338 25024 I FIXTURE : 夹具 A 14:59:58 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 初始策略状态可读 — 12-07 15:00:06.898 22338 25024 I FIXTURE : 夹具 A 15:00:06 policy model=smoke-tiny exists=false
- ✅ 选中 smoke-tiny — 12-07 15:00:26.215 22797 22797 I MANAGER : 15:00:26 选择模型 key=smoke-tiny
- ✅ 策略保存成功 — 12-07 15:00:49.085 22797 25237 I MANAGER : 15:00:49 policy saved model=smoke-tiny ok=true enabled=false defaultVersion=default mirrors=0
- ✅ 策略文件在库根 — yes
- ✅ 策略内容含停用标记 — {"schemaVersion":1,"updatedAtMillis":1796626848911,"updatedBy":"com.modelshelf.manager","models":{"smoke-tiny":{"enabled":false,"mirrors":[],"preferMirror":false}}}
- ✅ 策略记录了写入者 — {"schemaVersion":1,"updatedAtMillis":1796626848911,"updatedBy":"com.modelshelf.manager","models":{"smoke-tiny":{"enabled":false,"mirrors":[],"preferMirror":false}}}
- ✅ 策略文件没被当成无关文件 — 出现无关文件提示
- ✅ 另一个 App 读到同一份策略 — 12-07 15:01:06.930 24037 26040 I FIXTURE : 夹具 A 15:01:06 policy model=smoke-tiny exists=true enabled=false defaultVersion=none mirrors= updatedBy=com.modelshelf.manager
- ✅ 删除后返回不存在 — 12-07 15:01:15.654 24037 26040 I FIXTURE : 夹具 A 15:01:15 policy model=smoke-tiny exists=false

策略由中心 App 写入、所有 App 读同一份；SDK 不据此拦截下载。

## A52 策略写入与跨 App 读取 · 通过

- ✅ 夹具已绑定共享库 — 12-07 17:17:39.224 23421 25896 I FIXTURE : 夹具 A 17:17:39 open selection=Auto status=AVAILABLE kind=SHARED_TREE opaqueRoot=84aa6d149c333945 display=ModelLibrary
- ✅ 初始策略状态可读 — 12-07 17:17:48.344 23421 25896 I FIXTURE : 夹具 A 17:17:48 policy model=smoke-tiny exists=false
- ✅ 选中 smoke-tiny — 12-07 17:18:07.852 23940 23940 I MANAGER : 17:18:07 选择模型 key=smoke-tiny
- ✅ 策略保存成功 — 12-07 17:18:30.717 23940 26086 I MANAGER : 17:18:30 policy saved model=smoke-tiny ok=true enabled=false defaultVersion=default mirrors=0
- ✅ 策略文件在库根 — yes
- ✅ 策略内容含停用标记 — {"schemaVersion":1,"updatedAtMillis":1796635110548,"updatedBy":"com.modelshelf.manager","models":{"smoke-tiny":{"enabled":false,"mirrors":[],"preferMirror":false}}}
- ✅ 策略记录了写入者 — {"schemaVersion":1,"updatedAtMillis":1796635110548,"updatedBy":"com.modelshelf.manager","models":{"smoke-tiny":{"enabled":false,"mirrors":[],"preferMirror":false}}}
- ✅ 策略文件没被当成无关文件 — 出现无关文件提示
- ✅ 另一个 App 读到同一份策略 — 12-07 17:18:48.535 24785 26791 I FIXTURE : 夹具 A 17:18:48 policy model=smoke-tiny exists=true enabled=false defaultVersion=none mirrors= updatedBy=com.modelshelf.manager
- ✅ 删除后返回不存在 — 12-07 17:18:57.275 24785 26791 I FIXTURE : 夹具 A 17:18:57 policy model=smoke-tiny exists=false

策略由中心 App 写入、所有 App 读同一份；SDK 不据此拦截下载。
