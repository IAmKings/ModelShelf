
## A70 缺清单/缺发布标记的查询语义 · 通过

- ✅ 正常状态是 Ready
- ✅ 缺清单报 Broken — 12-08 14:36:31.970 20900 20900 I FIXTURE : 夹具 A 14:36:31 queryState key=smoke-tiny state=Broken code=MODEL_MISSING message=发布标记存在但清单缺失：目录可能被外部删除或篡改
- ✅ 错误码是 MODEL_MISSING — 12-08 14:36:31.970 20900 20900 I FIXTURE : 夹具 A 14:36:31 queryState key=smoke-tiny state=Broken code=MODEL_MISSING message=发布标记存在但清单缺失：目录可能被外部删除或篡改
- ✅ 提示指向清单缺失 — 12-08 14:36:31.970 20900 20900 I FIXTURE : 夹具 A 14:36:31 queryState key=smoke-tiny state=Broken code=MODEL_MISSING message=发布标记存在但清单缺失：目录可能被外部删除或篡改
- ✅ 缺发布标记报 Broken — 12-08 14:36:47.811 20900 20900 I FIXTURE : 夹具 A 14:36:47 queryState key=smoke-tiny state=Broken code=MODEL_MISSING message=清单存在但发布标记缺失：上次提交未完成
- ✅ 提示指向发布标记缺失 — 12-08 14:36:47.811 20900 20900 I FIXTURE : 夹具 A 14:36:47 queryState key=smoke-tiny state=Broken code=MODEL_MISSING message=清单存在但发布标记缺失：上次提交未完成
- ✅ 自愈后重新 Ready — 12-08 14:36:54.604 20900 21038 I FIXTURE : 夹具 A 14:36:54 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2504

Broken 的 message 要告诉用户缺的是清单还是发布标记；两者后续都能被 ensure 修好。
