plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.add.manual.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.otp)
            implementation(projects.core.uiTest)
            implementation(projects.feature.add.manual)
            implementation(projects.feature.add.manual.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
