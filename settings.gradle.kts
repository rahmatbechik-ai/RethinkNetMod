pluginManagement {
    repositories {
        // Mirrors first: useful on networks where Maven Central is blocked.
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Mirrors first: useful on networks where Maven Central is blocked.
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        google()
        mavenCentral()
        // Add local/Maven repos here for Xray-core / libv2ray AARs.
        maven("https://jitpack.io")
    }
}

rootProject.name = "RethinkNetMod"
include(":app")
