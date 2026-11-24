plugins {
    id("kmp-di")
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.storage"
    }

    sourceSets {
        iosMain.dependencies {
            implementation(libs.multiplatform.settings)
        }
    }
}
