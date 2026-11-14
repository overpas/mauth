plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.accounts.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.camera)
            implementation(projects.core.design)
            implementation(projects.core.qrImage)
            implementation(projects.core.uiTest)
            implementation(projects.feature.accounts)
            implementation(projects.feature.accounts.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
