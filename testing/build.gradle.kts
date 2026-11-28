// :testing —— 测试支撑库：确定性合成模型生成器、跨 App 场景的壳命令封装。
// 仅供 fixtures 与 androidTest 使用，不进入发布依赖图。
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.modelshelf.testing"
    // CI 的 Android SDK 可能还没有 API 37 平台，允许用 -PmodelshelfCompileSdk=36 回落；
    // 本地默认始终是仓库声明的 37.1。
    compileSdk = (providers.gradleProperty("modelshelfCompileSdk").orNull ?: "37").toInt()
    compileSdkMinor = (providers.gradleProperty("modelshelfCompileSdkMinor").orNull ?: "1").toInt()

    defaultConfig {
        minSdk = 26
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // 仅验收夹具使用的真实推理引擎，用于 §9.1 第五项的冷/热测量；不进入 SDK 与中心 App。
    // 真实引擎测量只在夹具里做（不进 SDK / 管理 App）。代价是夹具 release 包约 127MB：
    // 夹具不随发布资产分发，也不进用户设备的生产路径。
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.29.0")
    api(project(":core"))
    api(project(":sdk"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
}
