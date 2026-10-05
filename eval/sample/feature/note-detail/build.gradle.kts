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
            implementation(projects.core.arch)
            implementation(projects.core.design)
            implementation(projects.eval.sample.core.db)
            implementation(projects.eval.sample.core.strings)
            implementation(projects.eval.sample.feature.noteDetail.tags)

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
        }
        commonTest.dependencies {
            implementation(projects.core.test)
            implementation(projects.core.uiTest)
            implementation(projects.eval.sample.feature.noteDetail.uiTest)

            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ultron.compose)
        }
    }
}
