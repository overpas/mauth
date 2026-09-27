plugins {
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.ui.test"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.robolectric.annotations)
            implementation(libs.ultron.allure)
        }
        commonMain.dependencies {
            implementation(libs.mvikotlin)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
