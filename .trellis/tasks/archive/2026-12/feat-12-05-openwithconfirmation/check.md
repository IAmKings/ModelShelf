# 检查：结构化身份确认

| 项 | 结果 |
| --- | --- |
| A61 | 通过：`identityOpen result=RequiresIdentityConfirmation stored=3c63cd1d current=bogus-id` → `confirmOpen accept=true result=Ready status=AVAILABLE` |
| A62 | 通过：`confirmOpen accept=false result=RequiresIdentityConfirmation`，无 Ready |
| `./gradlew check` | BUILD SUCCESSFUL |
| 公开 API | 1700 行，重冻后一致 |

证据：`docs/acceptance/evidence/A61/`、`A62/`。
