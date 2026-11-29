// ModelShelf 根设置：插件与依赖版本统一由 gradle/libs.versions.toml 锁定。
// 仓库顺序照搬本机已验证组合（Sonlet / DreyRuntime）：Maven Central 对本机 IP 返回 403，
// 由 ~/.gradle/init.d/00-aliyun-mirror.init.gradle.kts 前置阿里云镜像，这里保持标准声明。
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // ReleaseKite 走 JitPack（tag 即版本号，形状 v0.1.0）；只此一个依赖来自这里。
        maven("https://jitpack.io") {
            content { includeGroupByRegex("com\\.github\\.IAmKings.*") }
        }
    }
}

rootProject.name = "ModelShelf"

include(":core")
include(":sdk")
include(":design")
include(":testing")
include(":app-manager")
include(":fixtures:alpha")
include(":fixtures:beta")
include(":fixtures:gamma")
