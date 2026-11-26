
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
