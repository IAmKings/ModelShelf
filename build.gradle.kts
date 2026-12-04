// ModelShelf 根构建脚本：插件版本统一由 gradle/libs.versions.toml 锁定，禁止动态版本。
// 注意：AGP 9.x 内置 Kotlin 支持，Android 模块不再显式应用 org.jetbrains.kotlin.android，
// 否则会与内置 Kotlin 冲突；仅纯 JVM 模块用 kotlin-jvm、Compose 模块用 kotlin-compose。
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// 版本号口径与 Sonlet 一致：versionCode = major*10000 + minor*100 + patch。
// 构建可用 -PmodelshelfVersionName=... -PmodelshelfVersionCode=... 覆盖（发布脚本注入）。
extra["defaultVersionName"] = "0.1.0-beta.16"
extra["defaultVersionCode"] = 100
