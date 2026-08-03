plugins {
    id("kmp-compose-lib")
    id("kmp-di")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.otp"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.ui.tooling.preview)
        }
        commonMain.dependencies {
            // api: OtpDependencies exposes dispatcher qualifiers from core:arch
            api(projects.core.arch)
            implementation(projects.core.platform)
            // api: OtpDependencies exposes OtpEntriesDb and OtpGenerator, and consumers
            // need the AppScope contributions from these modules on their classpath
            api(projects.core.db)
            api(projects.core.otp)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.decompose)
            implementation(libs.decompose.extensions.compose)
            implementation(libs.kotlinx.serialization.json)
            // api: OtpDependencies exposes StoreFactory
            api(libs.mvikotlin)
            implementation(libs.mvikotlin.main)
            implementation(libs.mvikotlin.extensions.coroutines)
        }
    }
}
