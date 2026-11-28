// :sdk —— Android Library（AAR）：目录授权、共享/私有存储、下载恢复、并发协调、
// 完整性校验、只读加载、本地兼容缓存、旧文件导入、诊断。
plugins {
    alias(libs.plugins.android.library)
    `maven-publish`
}

// 与 :core 同一个版本口径：SDK 的 AAR 和它依赖的 core 必须同版本发布。
val libraryVersion = providers.gradleProperty("modelshelfVersionName").orNull
    ?: (rootProject.extra["defaultVersionName"] as String)
group = "com.modelshelf"
version = libraryVersion

android {
    namespace = "com.modelshelf.sdk"
    // CI 的 Android SDK 可能还没有 API 37 平台，允许用 -PmodelshelfCompileSdk=36 回落；
    // 本地默认始终是仓库声明的 37.1。
    compileSdk = (providers.gradleProperty("modelshelfCompileSdk").orNull ?: "37").toInt()
    compileSdkMinor = (providers.gradleProperty("modelshelfCompileSdkMinor").orNull ?: "1").toInt()

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        // 单元测试只覆盖纯逻辑，Android 相关路径一律用 instrumented 用例证明
        unitTests.isIncludeAndroidResources = false
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

// AGP 的 singleVariant 发布组件在评估后才可用，因此放到 afterEvaluate 里接线。
afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                artifactId = "modelshelf-sdk"
                pom {
                    name.set("ModelShelf SDK")
                    description.set("共享模型库 SDK：SAF 目录、续传下载、并发协调、只读加载与诊断")
                }
            }
        }
        repositories {
            maven {
                name = "localBuild"
                url = uri(rootProject.layout.buildDirectory.dir("maven"))
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":core"))
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.rules)
}
