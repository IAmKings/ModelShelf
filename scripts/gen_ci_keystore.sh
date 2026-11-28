#!/usr/bin/env bash
# 为 CI 生成一把**一次性的测试签名钥匙**，并写出 keystore.properties。
#
# 为什么需要：Release APK 必须有签名才能安装；CI 里没有、也不应该有生产签名。
# 这把钥匙只用于 GitHub Release 里的 demo APK，CN 里明确写着 CI，安装后
# 签名信息一看就知道不是正式包。每次构建都重新生成，不同构建之间签名不同，
# 因此不能用来覆盖安装正式包——这是刻意的。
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
