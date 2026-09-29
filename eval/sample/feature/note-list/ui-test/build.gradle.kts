plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.notes.feature.note.list.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.noteList)
            implementation(projects.feature.noteList.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(mauth.core.ui.test)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
