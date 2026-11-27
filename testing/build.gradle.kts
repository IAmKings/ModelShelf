// :testing —— 测试支撑库：确定性合成模型生成器、跨 App 场景的壳命令封装。
// 仅供 fixtures 与 androidTest 使用，不进入发布依赖图。
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.modelshelf.testing"
    compileSdk = 37
    compileSdkMinor = 1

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
