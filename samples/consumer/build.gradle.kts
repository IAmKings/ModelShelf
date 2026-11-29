// 独立工程：不 include 到 ModelShelf 根构建，避免示例反过来依赖仓库里的模块。
buildscript {
    dependencies {
        // AGP 9 内置的 Kotlin 版本较旧，读不了 SDK 的 2.4 元数据；这里显式提升编译期 Kotlin。
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    }
}

plugins {
    id("com.android.application") version "9.5.2" apply false
}
