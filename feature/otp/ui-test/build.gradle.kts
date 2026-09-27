plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.otp.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.uiTest)
            implementation(projects.feature.otp)
            implementation(projects.feature.otp.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
