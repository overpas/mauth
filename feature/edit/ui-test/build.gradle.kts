plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.edit.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.uiTest)
            implementation(projects.feature.edit)
            implementation(projects.feature.edit.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
