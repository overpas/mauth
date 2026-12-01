plugins {
    id("kmp-compose-lib")
    alias(libs.plugins.metro)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.lock"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.design)
            implementation(projects.core.lock)
            implementation(projects.core.strings)
            implementation(projects.feature.lock.tags)

            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.decompose)
            implementation(libs.essenty.back.handler)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.mvikotlin)
            implementation(libs.mvikotlin.extensions.coroutines)
            implementation(libs.mvikotlin.main)
        }
        commonTest.dependencies {
            implementation(projects.core.test)
            implementation(projects.core.uiTest)
            implementation(projects.feature.lock.uiTest)

            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ultron.compose)
        }
    }
}
