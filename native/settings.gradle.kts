// What's Next, the native Android app (2026-12-12, the owner: "Kotlin, APK, regular, like the groceries app").
// It replaces the web-app APK (../android) with the same package id and signing key, so it installs over it.
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "whats-next"
include(":app")
