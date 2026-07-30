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
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.compose.ui.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.robolectric)
            implementation(libs.androidx.compose.ui.test.manifest)
        }
        jvmTest.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.espresso.core)
        }
        val nonAndroidHostTest by creating {
            dependsOn(commonTest.get())
            iosTest.get().dependsOn(this)
            iosSimulatorArm64Test.get().dependsOn(this)
            iosArm64Test.get().dependsOn(this)
            androidDeviceTest.get().dependsOn(this)
            jvmTest.get().dependsOn(this)
        }
    }
}
