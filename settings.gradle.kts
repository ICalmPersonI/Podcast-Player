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

include(":app:typography")
project(":app:typography").projectDir = file("app/typography")

include(":app:navigation")
project(":app:navigation").projectDir = file("app/navigation")

include(":app:discover-screen")
project(":app:discover-screen").projectDir = file("app/discover-screen")

include(":app:feed-view-screen")
project(":app:feed-view-screen").projectDir = file("app/feed-view-screen")

include(":app:library-screen")
project(":app:library-screen").projectDir = file("app/library-screen")

include(":app:player")
project(":app:player").projectDir = file("app/player")


include(":podcast-index:api")
include(":podcast-index:impl")
include(":podcast-index:di")
project(":podcast-index:api").projectDir = file("podcast-index/api")
project(":podcast-index:impl").projectDir = file("podcast-index/impl")
project(":podcast-index:di").projectDir = file("podcast-index/di")


include(":local-persistence:api")
include(":local-persistence:impl")
include(":local-persistence:di")
project(":local-persistence:api").projectDir = file("local-persistence/api")
project(":local-persistence:impl").projectDir = file("local-persistence/impl")
project(":local-persistence:di").projectDir = file("local-persistence/di")
include(":local-persistence:impl")
