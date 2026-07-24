import org.gradle.accessors.dm.LibrariesForLibs

plugins {
    id("kmp-lib")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

val libs = the<LibrariesForLibs>()

kotlin {
    android {
        androidResources {
            enable = true
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)
}
