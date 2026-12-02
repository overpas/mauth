plugins {
    id("kmp-compose-lib")
    alias(libs.plugins.metro)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.accounts"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.accountResult)
            implementation(projects.core.arch)
            implementation(projects.core.camera)
            implementation(projects.core.db)
            implementation(projects.core.design)
            implementation(projects.core.lock)
            implementation(projects.core.otp)
            implementation(projects.core.platform)
            implementation(projects.core.qrImage)
            implementation(projects.core.strings)
            implementation(projects.feature.accounts.tags)

            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.decompose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.mvikotlin)
            implementation(libs.mvikotlin.extensions.coroutines)
            implementation(libs.mvikotlin.main)
        }
        commonTest.dependencies {
            implementation(projects.core.test)
            implementation(projects.core.uiTest)
            implementation(projects.feature.accounts.uiTest)

            implementation(libs.ultron.compose)
        }
    }
}
