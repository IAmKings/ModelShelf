#!/usr/bin/env bash
# 生成验收用的四把测试钥匙（alpha / beta / gamma / manager），并写出 keystore.properties。
#
# 为什么需要三把：验收项要求「不同签名的 App 读同一份共享库」以及「管理 App 与业务 App
# 签名不同」，同一把钥匙会让应用身份抵消掉这部分证据。
#
# 这些钥匙只用于本地内测与验收，不入库（见 .gitignore 的 scripts/keys/、*.jks、
# keystore.properties）。生产签名请另行配置。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
KEY_DIR="$ROOT/scripts/keys"
PROPS="$ROOT/keystore.properties"
PASS="${MODELSHELF_TEST_STOREPASS:-modelshelftest}"
DAYS=10000

if ! command -v keytool >/dev/null 2>&1; then
  echo "找不到 keytool，请把 JDK 的 bin 加入 PATH" >&2
  exit 1
fi

mkdir -p "$KEY_DIR"

gen() {
  local name="$1" dname="$2"
  local store="$KEY_DIR/$name.jks"
  if [[ -f "$store" ]]; then
    echo "已存在，跳过：$store"
    return
  fi
  keytool -genkeypair \
    -keystore "$store" \
    -storetype PKCS12 \
    -alias "$name" \
    -keyalg RSA -keysize 2048 -validity "$DAYS" \
    -storepass "$PASS" -keypass "$PASS" \
    -dname "$dname" >/dev/null
  echo "已生成：$store"
}

gen manager "CN=ModelShelf Manager, OU=QA, O=ModelShelf, L=Shanghai, C=CN"
gen fixtureAlpha "CN=ModelShelf Fixture Alpha, OU=QA, O=ModelShelf, L=Shanghai, C=CN"
gen fixtureBeta "CN=ModelShelf Fixture Beta, OU=QA, O=ModelShelf, L=Shanghai, C=CN"
gen fixtureGamma "CN=ModelShelf Fixture Gamma, OU=QA, O=ModelShelf, L=Shanghai, C=CN"

cat > "$PROPS" <<EOF
# 本地内测签名配置，禁止提交（见 .gitignore）。
manager.storeFile=scripts/keys/manager.jks
manager.storePassword=$PASS
manager.keyAlias=manager
manager.keyPassword=$PASS

fixtureAlpha.storeFile=scripts/keys/fixtureAlpha.jks
fixtureAlpha.storePassword=$PASS
fixtureAlpha.keyAlias=fixtureAlpha
fixtureAlpha.keyPassword=$PASS

fixtureBeta.storeFile=scripts/keys/fixtureBeta.jks
fixtureBeta.storePassword=$PASS
fixtureBeta.keyAlias=fixtureBeta
fixtureBeta.keyPassword=$PASS

fixtureGamma.storeFile=scripts/keys/fixtureGamma.jks
fixtureGamma.storePassword=$PASS
fixtureGamma.keyAlias=fixtureGamma
fixtureGamma.keyPassword=$PASS
EOF

echo "已写出：$PROPS"
