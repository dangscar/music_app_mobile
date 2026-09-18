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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MusicApp"
include(":app")
include(":data")
include(":domain")
include(":feature-home")
include(":feature-player")
include(":feature-auth")
include(":core")
include(":feature-search")
include(":feature-library")
include(":feature-premium")
include(":feature-profile")
include(":feature-settings")
include(":feature-listeninghistory")
