plugins {
    id("kmp-di")
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.work"
    }

    sourceSets {
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.work.testing)
            implementation(libs.robolectric)
        }
        androidMain.dependencies {
            implementation(libs.androidx.lifecycle.process)
            implementation(libs.androidx.work.runtime)
        }
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}
