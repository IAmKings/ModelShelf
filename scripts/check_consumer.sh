#!/usr/bin/env bash
# 验证「外部消费方」能用发布坐标编译：发布 core/sdk 到 mavenLocal，再构建 samples/consumer。
#
# 用法：scripts/check_consumer.sh [版本]
# 退出码 0 表示消费方构建成功；非 0 表示坐标、元数据或兼容性有问题。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

VERSION="${1:-$(sed -n 's/.*SDK_VERSION: String = "\(.*\)"/\1/p' core/src/main/kotlin/com/modelshelf/core/SdkContract.kt)}"
if [[ -z "$VERSION" ]]; then
  echo "无法从 SdkContract.kt 读出 SDK 版本" >&2
  exit 1
fi
echo "== 消费方冒烟：${VERSION} =="

./gradlew --no-daemon -PmodelshelfVersionName="$VERSION" \
  :core:publishToMavenLocal :sdk:publishToMavenLocal

./gradlew --no-daemon -p samples/consumer \
  -PmodelshelfVersion="$VERSION" :app:assembleDebug

APK="samples/consumer/app/build/outputs/apk/debug/app-debug.apk"
if [[ ! -f "$APK" ]]; then
  echo "消费方 APK 不存在：${APK}" >&2
  exit 1
fi
SIZE="$(wc -c < "$APK" | tr -d ' ')"
echo "== 消费方构建成功：${APK}（${SIZE} 字节） =="
