# 检查

| 项 | 结果 |
| --- | --- |
| A45 主源 404 | 通过：`multiSource result=Ready network=66048`，切源后成功 |
| A46 主源篡改 | 通过：`network=132096`（两源各下一遍），最终 READY、无 HASH_MISMATCH |
| A47 全失败 | 通过：`code=TRANSFER_FAILED`，message 含 `源 1/2`、`源 2/2` 与两条 404，无 READY |
| A48 contentId | 单元测试：加 `url`/`urls` 前后摘要一致 |
| 回归 | A43、A44、A09 通过 |
| 门禁 | `./gradlew check` 绿；API 基线一致 |
