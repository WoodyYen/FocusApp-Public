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

rootProject.name = "FocusApp"
include(":app")
include(":core:data")
include(":core:model")
include(":core:common")
include(":core:ui")
include(":core:accessibility")
include(":core:database")
include(":core:datastore")
include(":core:network")
include(":feature:schedule")
include(":feature:focus")
include(":feature:auth")
include(":feature:group")
include(":feature:rewards")
include(":feature:app_management")
include(":feature:dashboard")
include(":feature:settings")
include(":core:ai")
