pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // 本地先用 publishToMavenLocal 发布的坐标；CI 每次先发布再构建本工程。
        mavenLocal()
    }
}

rootProject.name = "modelshelf-consumer"
include(":app")
