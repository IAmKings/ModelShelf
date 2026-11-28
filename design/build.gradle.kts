// :design —— Native 风格的单一 Token 与基础组件来源。
// 只放界面层共用的东西：管理 App 与夹具控制台都从这里取色值/圆角/字号，避免各处写死。
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.modelshelf.design"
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
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.core)
    api(libs.androidx.compose.material.icons.extended)
}
