import java.util.Properties

// :fixtures:beta —— 验收夹具 B（与 A 不同的正式签名）。模拟「后续安装、命中已发布包」的业务 App。
// 额外支持真实小模型（sherpa-onnx sensevoice）推理冒烟；合成包上标注为合成数据。
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.isFile) f.inputStream().use { load(it) }
}
val signingPrefix = "fixtureBeta"
val releaseStore = keystoreProps.getProperty("$signingPrefix.storeFile")
    ?.takeIf { it.isNotBlank() }
    ?.let { rootProject.file(it) }
val hasReleaseSigning = releaseStore?.isFile == true

val appVersionName = providers.gradleProperty("modelshelfVersionName").orNull ?: "0.1.0-beta.13"
val appVersionCode = providers.gradleProperty("modelshelfVersionCode").orNull?.toInt() ?: 100

android {
    namespace = "com.modelshelf.fixture.beta"
    // CI 的 Android SDK 可能还没有 API 37 平台，允许用 -PmodelshelfCompileSdk=36 回落；
    // 本地默认始终是仓库声明的 37.1。
    compileSdk = (providers.gradleProperty("modelshelfCompileSdk").orNull ?: "37").toInt()
    compileSdkMinor = (providers.gradleProperty("modelshelfCompileSdkMinor").orNull ?: "1").toInt()

    defaultConfig {
        applicationId = "com.modelshelf.fixture.beta"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    if (!hasReleaseSigning) {
        logger.lifecycle("未配置 fixtureBeta 签名密钥，Release 构建将不签名")
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStore
                storePassword = keystoreProps.getProperty("$signingPrefix.storePassword")
                keyAlias = keystoreProps.getProperty("$signingPrefix.keyAlias")
                keyPassword = keystoreProps.getProperty("$signingPrefix.keyPassword")
            }
        }
    }

    // 验收要求三个 App 签名互不相同：debug 也走本地钥匙，
    // 否则默认 debug 证书会让「跨签名共存」变成同一签名的假证据（A20 实测）。
    if (hasReleaseSigning) {
        signingConfigs.getByName("debug").apply {
            storeFile = releaseStore
            storePassword = keystoreProps.getProperty("$signingPrefix.storePassword")
            keyAlias = keystoreProps.getProperty("$signingPrefix.keyAlias")
            keyPassword = keystoreProps.getProperty("$signingPrefix.keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":sdk"))
    implementation(project(":testing"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.kotlinx.coroutines.android)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.rules)
}
