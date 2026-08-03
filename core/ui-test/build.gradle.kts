plugins {
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.mvikotlin)
        }
        androidMain.dependencies {
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.robolectric.annotations)
        }
    }
}
