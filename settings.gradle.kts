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
        // Yandex MapKit
        maven { url = uri("https://artifactory.yandex.net/artifactory/yandex_mobile_sdk_maven/") }
    }
}
rootProject.name = "afinal"
include(":app")
