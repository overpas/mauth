plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.notes.feature.note.list.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.uiTest)
            implementation(projects.eval.sample.feature.noteList)
            implementation(projects.eval.sample.feature.noteList.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
