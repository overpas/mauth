plugins {
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.ui.test.lock"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.uiautomator)
            implementation(libs.compose.ui.test)
        }
    }
}
