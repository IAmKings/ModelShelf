plugins {
    id("com.android.application")
}

val sdkVersion = providers.gradleProperty("modelshelfVersion").getOrElse("0.1.0-beta.20")

android {
    namespace = "com.modelshelf.sample"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.modelshelf.sample"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.0.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    // 只引用发布坐标，不引用 :sdk / :core 工程。
    implementation("com.modelshelf:modelshelf-sdk:$sdkVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
}
