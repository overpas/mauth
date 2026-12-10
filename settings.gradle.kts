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
include(":androidApp:baseline-profile")
include(":androidApp:smoke-test")
include(":desktopApp")
include(":shared")
include(":core:google")
include(":core:network")
include(":core:serialization")
include(":core:sync")
include(":core:kotlinx")
include(":core:lock")
include(":core:system")
include(":core:storage")
include(":core:work")
include(":core:db")
include(":core:platform")
include(":core:qr-image")
include(":core:otp")
include(":core:arch")
include(":core:strings")
include(":core:camera")
include(":core:account-result")
include(":core:design")
include(":core:test")
include(":core:ui-test")
include(":core:ui-test:camera")
include(":core:ui-test:gallery")
include(":core:ui-test:lock")
include(":feature:accounts")
include(":feature:accounts:tags")
include(":feature:accounts:ui-test")
include(":feature:add:importing")
include(":feature:add:importing:tags")
include(":feature:add:importing:ui-test")
include(":feature:add:manual")
include(":feature:add:manual:tags")
include(":feature:add:manual:ui-test")
include(":feature:add:scan")
include(":feature:add:scan:tags")
include(":feature:add:scan:ui-test")
include(":feature:edit")
include(":feature:edit:tags")
include(":feature:edit:ui-test")
include(":feature:export")
include(":feature:export:tags")
include(":feature:export:ui-test")
include(":feature:lock")
include(":feature:lock:tags")
include(":feature:lock:ui-test")
include(":feature:sync")
include(":feature:sync:tags")
include(":feature:sync:ui-test")
