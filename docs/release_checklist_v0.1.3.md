# 0.1.3 发版前门禁

- [ ] `./gradlew clean check` 绿，单测 0 失败
- [ ] `verify_public_api.py --core-jar core/build/libs/core-<版本>.jar` 与基线一致
- [ ] `check_consumer.sh <版本>` 绿
- [ ] 文档链接检查通过（0.1.3 起进 CI）
- [ ] `docs/audit_v0.1.3.md` 的 P1 项全部关闭
- [ ] 版本号 7 处一致；`package_release.sh v<版本>` 后核对 jar 内 `SDK_VERSION`
- [ ] `dist/<tag>/` 以 Release 资产为准，`shasum -c` 通过
- [ ] journal 与发布说明已更新，`main` 与 tag 已推送
