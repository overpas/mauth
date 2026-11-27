plugins {
    id("kmp-compose-lib")
    id("kmp-di")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.lock"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.biometric)
            implementation(libs.androidx.biometric.compose)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.storage)
            implementation(projects.core.strings)

            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.runtime)
            implementation(libs.compose.runtime.saveable)
            implementation(libs.decompose)
            implementation(libs.essenty.lifecycle)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.mvikotlin)
            implementation(libs.mvikotlin.extensions.coroutines)
            implementation(libs.mvikotlin.main)
        }
        commonTest.dependencies {
            implementation(projects.core.test)
            implementation(projects.core.uiTest)

            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ultron.compose)
        }
    }
}
