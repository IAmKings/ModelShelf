
## A69 清单被删后的自愈 · 未通过

- ✅ 清单已发布 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/manifest.json
- ✅ 清单被删 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/manifest.json
- ✅ 重新下载而不是误判就绪 — 12-08 14:12:11.188 16684 16842 I FIXTURE : 夹具 A 14:12:11 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=859
- ❌ 清单已恢复 — -1

ready.json 存在但清单缺失时，queryReady 必须判否；修复前这里会 NPE 或误判 Ready。

## A69 清单被删后的自愈 · 通过

- ✅ 清单已发布 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/manifest.json
- ✅ 清单被删 — /storage/emulated/0/Documents/ModelLibrary/packages/21fcd133aaa417c18cc88b2528a48c97659f5d88f99dc99eedc65f341266526c/manifest.json
- ✅ 重新下载而不是误判就绪 — 12-08 14:15:39.041 17778 17932 I FIXTURE : 夹具 A 14:15:39 ensure key=smoke-tiny result=Ready bytes=66048 network=66048 resumedFrom=0 elapsedMs=2995
- ✅ 清单已恢复 — 485

ready.json 存在但清单缺失时，queryReady 必须判否；修复前这里会 NPE 或误判 Ready。
