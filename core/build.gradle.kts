// :core —— 纯 Kotlin/JVM：内容标识（RFC 8785 规范化 + SHA-256）、状态模型、协议常量。
// 不依赖 Android，保证可在 JVM 单测里穷举边界条件。
plugins {
    alias(libs.plugins.kotlin.jvm)
    `maven-publish`
}

// 版本号与 App 一致：由 -PmodelshelfVersionName 注入（发版流水线按 tag 传），
// 本地构建回落到根项目声明的默认版本。
val libraryVersion = providers.gradleProperty("modelshelfVersionName").orNull
    ?: (rootProject.extra["defaultVersionName"] as String)
group = "com.modelshelf"
version = libraryVersion

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.withType<Test>().configureEach {
    useJUnit()
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

publishing {
    publications {
        create<MavenPublication>("release") {
            from(components["java"])
            artifactId = "modelshelf-core"
            pom {
                name.set("ModelShelf Core")
                description.set("共享模型库的内容标识、状态模型与协议常量（纯 Kotlin/JVM）")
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
