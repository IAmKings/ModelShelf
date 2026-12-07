
## A26 跨 App 探针 · 未通过

- ❌ 夹具 A 写下探针 — 超时
- ❌ 夹具 B 写下探针 — 超时
- ❌ 目录里至少两份探针
- ✅ 管理 App 读到探针 — 11-26 17:00:37.590 22839 24656 I MANAGER : 17:00:37 probes count=1 writers=com.modelshelf.manager ids=f24151d76df0e91b
- ❌ 读到至少两份 — 11-26 17:00:37.590 22839 24656 I MANAGER : 17:00:37 probes count=1 writers=com.modelshelf.manager ids=f24151d76df0e91b
- ❌ 两个夹具都出现过 — 11-26 17:00:37.590 22839 24656 I MANAGER : 17:00:37 probes count=1 writers=com.modelshelf.manager ids=f24151d76df0e91b

能力探针按写入者分别落盘，管理 App 无需持有业务会话即可读取并复测。

## A26 跨 App 探针 · 通过

- ✅ 夹具 A 写下探针 — 11-26 17:01:11.647 23966 24983 I FIXTURE : 夹具 A 17:01:11 diagnose status=AVAILABLE kind=SHARED_TREE available=828436807680 packages=3 findings=0
- ✅ 夹具 B 写下探针 — 11-26 17:01:17.831 24324 25129 I FIXTURE : 夹具 B 17:01:17 diagnose status=AVAILABLE kind=SHARED_TREE available=828403216384 packages=3 findings=0
- ✅ 目录里至少两份探针 — f24151d76df0e91b-03035022.json / f24151d76df0e91b-a0f3baca.json / f24151d76df0e91b-ce6a498b.json
- ✅ 管理 App 读到探针 — 11-26 17:01:25.289 24716 25294 I MANAGER : 17:01:25 probes count=3 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b
- ✅ 读到至少两份 — 11-26 17:01:25.289 24716 25294 I MANAGER : 17:01:25 probes count=3 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b
- ✅ 两个夹具都出现过 — 11-26 17:01:25.289 24716 25294 I MANAGER : 17:01:25 probes count=3 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b

能力探针按写入者分别落盘，管理 App 无需持有业务会话即可读取并复测。

## A26 跨 App 探针 · 通过

- ✅ 夹具 A 写下探针 — 11-29 03:16:09.378 14471 16629 I FIXTURE : 夹具 A 03:16:09 diagnose status=AVAILABLE kind=SHARED_TREE available=827323064320 packages=5 findings=1
- ✅ 夹具 B 写下探针 — 11-29 03:16:15.343 15365 16794 I FIXTURE : 夹具 B 03:16:15 diagnose status=AVAILABLE kind=SHARED_TREE available=827323064320 packages=5 findings=0
- ✅ 目录里至少两份探针 — 2993b48fe162937e-ce6a498b.json / 993cfcf7221893f9-ce6a498b.json / f24151d76df0e91b-03035022.json / f24151d76df0e91b-a0f3baca.json / f24151d76df0e91b-ce6a498b.json
- ✅ 管理 App 读到探针 — 11-29 03:16:24.438 16472 17010 I MANAGER : 03:16:24 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9
- ✅ 读到至少两份 — 11-29 03:16:24.438 16472 17010 I MANAGER : 03:16:24 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9
- ✅ 两个夹具都出现过 — 11-29 03:16:24.438 16472 17010 I MANAGER : 03:16:24 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9

能力探针按写入者分别落盘，管理 App 无需持有业务会话即可读取并复测。

## A26 跨 App 探针 · 通过

- ✅ 夹具 A 写下探针 — 12-07 14:38:09.647 31818  2644 I FIXTURE : 夹具 A 14:38:09 diagnose status=AVAILABLE kind=SHARED_TREE available=826873602048 packages=5 findings=0
- ✅ 夹具 B 写下探针 — 12-07 14:38:21.497  1639  3231 I FIXTURE : 夹具 B 14:38:21 diagnose status=AVAILABLE kind=SHARED_TREE available=826873311232 packages=5 findings=0
- ✅ 目录里至少两份探针 — 2993b48fe162937e-ce6a498b.json / 993cfcf7221893f9-ce6a498b.json / f24151d76df0e91b-03035022.json / f24151d76df0e91b-a0f3baca.json / f24151d76df0e91b-ce6a498b.json
- ✅ 管理 App 读到探针 — 12-07 14:38:32.739  2289  3565 I MANAGER : 14:38:32 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9
- ✅ 读到至少两份 — 12-07 14:38:32.739  2289  3565 I MANAGER : 14:38:32 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9
- ✅ 两个夹具都出现过 — 12-07 14:38:32.739  2289  3565 I MANAGER : 14:38:32 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9

能力探针按写入者分别落盘，管理 App 无需持有业务会话即可读取并复测。

## A26 跨 App 探针 · 通过

- ✅ 夹具 A 写下探针 — 12-07 16:58:12.618  3200  5578 I FIXTURE : 夹具 A 16:58:12 diagnose status=AVAILABLE kind=SHARED_TREE available=826872471552 packages=5 findings=0
- ✅ 夹具 B 写下探针 — 12-07 16:58:24.177  5041  5789 I FIXTURE : 夹具 B 16:58:24 diagnose status=AVAILABLE kind=SHARED_TREE available=826872270848 packages=5 findings=0
- ✅ 目录里至少两份探针 — 2993b48fe162937e-ce6a498b.json / 993cfcf7221893f9-ce6a498b.json / f24151d76df0e91b-03035022.json / f24151d76df0e91b-a0f3baca.json / f24151d76df0e91b-ce6a498b.json
- ✅ 管理 App 读到探针 — 12-07 16:58:35.925  5306  5966 I MANAGER : 16:58:35 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9
- ✅ 读到至少两份 — 12-07 16:58:35.925  5306  5966 I MANAGER : 16:58:35 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9
- ✅ 两个夹具都出现过 — 12-07 16:58:35.925  5306  5966 I MANAGER : 16:58:35 probes count=5 writers=com.modelshelf.manager,com.modelshelf.fixture.beta,com.modelshelf.fixture.alpha ids=f24151d76df0e91b,2993b48fe162937e,993cfcf7221893f9

能力探针按写入者分别落盘，管理 App 无需持有业务会话即可读取并复测。
