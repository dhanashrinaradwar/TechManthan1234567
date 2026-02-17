pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // 👇 Kotlin DSL mein format aisa hota hai (uri use karna padta hai)
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "TechManthan"
include(":app")