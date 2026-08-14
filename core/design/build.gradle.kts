plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.design"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
        }
    }
}
