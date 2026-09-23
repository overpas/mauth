plugins {
    id("kmp-compose-lib")
    alias(libs.plugins.metro)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.add.manual"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.ui.tooling.preview)
        }
        commonMain.dependencies {
            implementation(projects.feature.add.manual.tags)
            implementation(projects.core.arch)
            implementation(projects.core.strings)
            implementation(projects.core.design)
            implementation(projects.core.otp)
            implementation(projects.core.db)

            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.decompose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.mvikotlin)
            implementation(libs.mvikotlin.main)
            implementation(libs.mvikotlin.extensions.coroutines)
        }
        commonTest.dependencies {
            implementation(projects.core.test)
            implementation(projects.core.uiTest)
            implementation(projects.feature.add.manual.uiTest)

            implementation(libs.ultron.compose)
        }
    }
}
