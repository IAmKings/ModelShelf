#!/usr/bin/env bash
# 生成一把**一次性的测试钥匙**，只用于本地/PR 的临时构建。
#
# 注意：release workflow 不再调用本脚本。正式资产必须用项目稳定的
# `scripts/keys/release.jks`（经 GitHub Secrets 注入），否则版本之间无法覆盖安装，
# 应用内更新会报「签名不一致」。见 docs/release_signing.md。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
KEY_DIR="$ROOT/scripts/keys"
STORE="$KEY_DIR/ci-demo.jks"
PASS="${CI_STOREPASS:-modelshelf-ci}"
ALIAS="ci-demo"
PROPS="$ROOT/keystore.properties"

mkdir -p "$KEY_DIR"
rm -f "$STORE"

keytool -genkeypair \
  -keystore "$STORE" \
  -storetype PKCS12 \
  -alias "$ALIAS" \
  -keyalg RSA -keysize 2048 -validity 3650 \
  -storepass "$PASS" -keypass "$PASS" \
  -dname "CN=ModelShelf CI Demo, OU=Continuous Integration, O=ModelShelf, C=CN" >/dev/null

# 四个前缀指向同一把钥匙：CI 只发布 demo APK，不发布夹具，也不需要在 CI 里
# 复现「四个不同签名」的验收场景（那由本地测试钥匙负责）。
{
  for prefix in manager fixtureAlpha fixtureBeta fixtureGamma; do
    echo "$prefix.storeFile=scripts/keys/ci-demo.jks"
    echo "$prefix.storePassword=$PASS"
    echo "$prefix.keyAlias=$ALIAS"
    echo "$prefix.keyPassword=$PASS"
  done
} > "$PROPS"

echo "已生成 CI 测试签名：scripts/keys/ci-demo.jks → keystore.properties"
