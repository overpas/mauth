rootProject.name = "mauth"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":androidApp")
include(":desktopApp")
include(":shared")
include(":core:system")
include(":core:db")
include(":core:platform")
include(":core:otp")
include(":core:arch")
include(":core:strings")
include(":core:design")
include(":core:test")
include(":core:ui-test")
include(":feature:accounts")
include(":feature:accounts:tags")
include(":feature:accounts:ui-test")
include(":feature:otp")
include(":feature:otp:tags")
include(":feature:otp:ui-test")
include(":feature:main-menu")
include(":feature:main-menu:tags")
include(":feature:main-menu:ui-test")
include(":feature:add:manual")
include(":feature:add:manual:tags")
include(":feature:add:manual:ui-test")
include(":eval:runner")
include(":eval:sample:androidApp")
include(":eval:sample:shared")
include(":eval:sample:core:db")
include(":eval:sample:core:strings")
include(":eval:sample:feature:note-list")
include(":eval:sample:feature:note-list:tags")
include(":eval:sample:feature:note-list:ui-test")
include(":eval:sample:feature:add-note")
include(":eval:sample:feature:add-note:tags")
include(":eval:sample:feature:add-note:ui-test")
include(":eval:sample:feature:note-detail")
include(":eval:sample:feature:note-detail:tags")
include(":eval:sample:feature:note-detail:ui-test")
