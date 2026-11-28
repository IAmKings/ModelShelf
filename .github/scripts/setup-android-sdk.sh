#!/usr/bin/env bash
# 在 GitHub Actions runner 上准备 Android SDK：平台 37 可能尚未上架，
# 装不上就回落 36，并把对应的 Gradle 参数写进 $GITHUB_ENV。
set -euo pipefail

ANDROID_HOME_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
SDKMANAGER="$ANDROID_HOME_DIR/cmdline-tools/latest/bin/sdkmanager"
if [[ ! -x "$SDKMANAGER" ]]; then
  echo "找不到 sdkmanager（$SDKMANAGER）" >&2
  exit 1
fi

yes | "$SDKMANAGER" --licenses >/dev/null 2>&1 || true
"$SDKMANAGER" "platform-tools" "build-tools;36.0.0" >/dev/null

# API 37（Android 17）在 runner 上可能还没上架：先试，失败就回落 API 36。
if "$SDKMANAGER" "platforms;android-37" >/dev/null 2>&1; then
  echo "Android SDK：使用 API 37"
  echo "GRADLE_SDK_ARGS=" >> "$GITHUB_ENV"
else
  echo "Android SDK：API 37 不可用，回落 API 36"
  "$SDKMANAGER" "platforms;android-36" >/dev/null
  echo "GRADLE_SDK_ARGS=-PmodelshelfCompileSdk=36 -PmodelshelfCompileSdkMinor=0" >> "$GITHUB_ENV"
fi

# runner 的 JDK 由 setup-java 提供；仓库里写死的是 macOS 的 Android Studio JBR 路径。
sed -i '/org.gradle.java.home/d' gradle.properties
echo "已移除 gradle.properties 中的本机 JDK 路径"
