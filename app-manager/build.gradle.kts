import java.util.Properties

// :app-manager —— 中心管理 App（Compose）。验证与删除一律调用 :sdk 公共接口。
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// 签名来自 rootProject/keystore.properties（本地自建、不入库），缺失时产出 unsigned，绝不静默用 debug 证书。
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.isFile) f.inputStream().use { load(it) }
}
val signingPrefix = "manager"
val releaseStore = keystoreProps.getProperty("$signingPrefix.storeFile")
    ?.takeIf { it.isNotBlank() }
    ?.let { rootProject.file(it) }
val hasReleaseSigning = releaseStore?.isFile == true

val appVersionName = providers.gradleProperty("modelshelfVersionName").orNull ?: "0.1.2"
val appVersionCode = providers.gradleProperty("modelshelfVersionCode").orNull?.toInt() ?: 100

android {
    namespace = "com.modelshelf.manager"
    // CI 的 Android SDK 可能还没有 API 37 平台，允许用 -PmodelshelfCompileSdk=36 回落；
    // 本地默认始终是仓库声明的 37.1。
    compileSdk = (providers.gradleProperty("modelshelfCompileSdk").orNull ?: "37").toInt()
    compileSdkMinor = (providers.gradleProperty("modelshelfCompileSdkMinor").orNull ?: "1").toInt()

    defaultConfig {
        applicationId = "com.modelshelf.manager"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    if (!hasReleaseSigning) {
        logger.lifecycle("未配置 manager 签名密钥，Release 构建将不签名")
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
            isShrinkResources = true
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

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":sdk"))
    implementation(project(":design"))
    implementation(libs.releasekite.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

android {
    lint {
        lintConfig = file("lint.xml")
    }
}
