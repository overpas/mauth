plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.notes.feature.note.detail.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.noteDetail)
            implementation(projects.feature.noteDetail.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
