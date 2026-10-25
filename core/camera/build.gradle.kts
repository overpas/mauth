plugins {
    id("kmp-compose-lib")
    id("kmp-di")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.camera"
    }

    sourceSets {
        getByName("androidHostTest").dependencies {
            implementation(libs.zxing.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.core)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.view)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.zxing.core)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.design)
            implementation(projects.core.platform)
            implementation(projects.core.strings)

            implementation(libs.compose.components.resources)
            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.mvikotlin)
            implementation(libs.mvikotlin.extensions.coroutines)
            implementation(libs.mvikotlin.main)
        }
        commonTest.dependencies {
            implementation(projects.core.test)

            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
