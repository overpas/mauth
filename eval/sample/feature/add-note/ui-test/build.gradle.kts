plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.notes.feature.add.note.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.eval.sample.feature.addNote)
            implementation(projects.eval.sample.feature.addNote.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
