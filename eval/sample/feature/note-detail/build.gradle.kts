plugins {
    id("kmp-compose-lib")
    alias(libs.plugins.metro)
}

kotlin {

    android {
        namespace = "by.overpas.notes.feature.note.detail"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.db)
            implementation(projects.core.strings)
            implementation(projects.feature.noteDetail.tags)

            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.decompose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.mvikotlin)
            implementation(libs.mvikotlin.extensions.coroutines)
            implementation(libs.mvikotlin.main)
            implementation(mauth.core.arch)
        }
        commonTest.dependencies {
            implementation(projects.feature.noteDetail.uiTest)

            implementation(mauth.core.test)
            implementation(mauth.core.ui.test)

            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ultron.compose)
        }
    }
}
