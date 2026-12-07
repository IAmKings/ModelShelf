#!/usr/bin/env bash
# 把某个 tag 对应的 release 产物打包到 dist/<tag>/，并生成 SHA256SUMS。
#
# 用法：
#   scripts/package_release.sh v0.1.0-beta.6                 # 用本地 keystore.properties 签名
#   scripts/package_release.sh v0.1.0-beta.6 --with-fixtures # 连夹具一起打包（本地验收用）
#
# CI 走同一条路径：先生成一次性测试钥匙，再调用本脚本，保证「我打包的」和
# 「CI 打包的」是同一套逻辑，不存在两份容易走样的脚本。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TAG="${1:?用法: scripts/package_release.sh <tag> [--with-fixtures]}"
WITH_FIXTURES="${2:-}"
VERSION="${TAG#v}"
OUT="$ROOT/dist/$TAG"

VERSION_CODE="${MODELSHELF_VERSION_CODE:-$(python3 - "$VERSION" <<'PY'
import re, sys
tag = sys.argv[1]
base = re.split(r"[-+]", tag)[0]
parts = [int(p) for p in base.split(".")] + [0, 0, 0]
# versionCode 单调规则：base * 10 + 通道位。
# 通道位：beta=0、rc=1、正式版=2。这样 0.1.0 正式版(1002) > 0.1.0-beta(1000)，
# 且下一条 0.1.1-beta(1010) > 上一个正式版，升级链不会倒退。
if "-beta" in tag:
    channel = 0
elif "-rc" in tag:
    channel = 1
else:
    channel = 2
print((parts[0] * 10000 + parts[1] * 100 + parts[2]) * 10 + channel)
PY
)}"

echo "== 打包 ${TAG}（versionName=${VERSION} versionCode=${VERSION_CODE}） =="
cd "$ROOT"
TASKS=":core:jar :sdk:assembleRelease :app-manager:assembleRelease"
if [ "$WITH_FIXTURES" = "--with-fixtures" ]; then
  TASKS="$TASKS :fixtures:alpha:assembleRelease :fixtures:beta:assembleRelease :fixtures:gamma:assembleRelease"
fi
./gradlew --no-daemon \
  -PmodelshelfVersionName="$VERSION" \
  -PmodelshelfVersionCode="$VERSION_CODE" \
  $TASKS

rm -rf "$OUT"
mkdir -p "$OUT"

cp sdk/build/outputs/aar/sdk-release.aar "$OUT/modelshelf-sdk-$VERSION.aar"
CORE_JAR="core/build/libs/core-${VERSION}.jar"
if [[ ! -f "$CORE_JAR" ]]; then
  echo "::error:: 找不到 core jar：$CORE_JAR（先跑 :core:jar）" >&2
  exit 1
fi
cp "$CORE_JAR" "$OUT/modelshelf-core-$VERSION.jar"
cp app-manager/build/outputs/apk/release/app-manager-release.apk "$OUT/modelshelf-manager-$VERSION.apk"

if [[ "$WITH_FIXTURES" == "--with-fixtures" ]]; then
  for name in alpha beta gamma; do
    cp "fixtures/$name/build/outputs/apk/release/$name-release.apk" \
      "$OUT/modelshelf-fixture-$name-$VERSION.apk"
  done
fi

(
  cd "$OUT"
  if command -v shasum >/dev/null 2>&1; then
    shasum -a 256 modelshelf-* > SHA256SUMS
  else
    sha256sum modelshelf-* > SHA256SUMS
  fi
  echo
  echo "== 产物 =="
  ls -lh
  cat SHA256SUMS
)
