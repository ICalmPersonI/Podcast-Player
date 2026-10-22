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
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "Podcast Player"

include(":app")

include(":app:di")
project(":app:di").projectDir = file("app/di")

include(":app:typography")
project(":app:typography").projectDir = file("app/typography")

include(":app:discover-screen")
project(":app:discover-screen").projectDir = file("app/discover-screen")

include(":app:library-screen")
project(":app:library-screen").projectDir = file("app/library-screen")



include(":local-repository:api")
include(":local-repository:impl")
project(":local-repository:api").projectDir = file("local-repository/api")
project(":local-repository:impl").projectDir = file("local-repository/impl")

include(":remote-repository:api")
include(":remote-repository:impl")
project(":remote-repository:api").projectDir = file("remote-repository/api")
project(":remote-repository:impl").projectDir = file("remote-repository/impl")
