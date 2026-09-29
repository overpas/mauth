rootProject.name = "sample"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("../../build-logic")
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
    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
        create("mauth") {
            library("core-arch", "by.overpas.mauth", "core-arch").withoutVersion()
            library("core-platform", "by.overpas.mauth", "core-platform").withoutVersion()
            library("core-test", "by.overpas.mauth", "core-test").withoutVersion()
            library("core-ui-test", "by.overpas.mauth", "core-ui-test").withoutVersion()
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":androidApp")
include(":shared")
include(":core:db")
include(":core:strings")
include(":feature:note-list")
include(":feature:note-list:tags")
include(":feature:note-list:ui-test")
include(":feature:add-note")
include(":feature:add-note:tags")
include(":feature:add-note:ui-test")
include(":feature:note-detail")
include(":feature:note-detail:tags")
include(":feature:note-detail:ui-test")

includeBuild("../..") {
    dependencySubstitution {
        substitute(module("by.overpas.mauth:core-arch")).using(project(":core:arch"))
        substitute(module("by.overpas.mauth:core-platform")).using(project(":core:platform"))
        substitute(module("by.overpas.mauth:core-test")).using(project(":core:test"))
        substitute(module("by.overpas.mauth:core-ui-test")).using(project(":core:ui-test"))
        substitute(module("by.overpas.mauth:detekt-rules")).using(project(":detekt-rules"))
    }
}
