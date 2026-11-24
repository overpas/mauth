plugins {
    id("kmp-di")
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.storage"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.androidx.datastore.tink)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)

            implementation(libs.kotlinx.coroutines.core)
        }
        iosMain.dependencies {
            implementation(libs.multiplatform.settings)
        }
        jvmMain.dependencies {
            implementation(libs.java.keyring)
        }
    }
}
