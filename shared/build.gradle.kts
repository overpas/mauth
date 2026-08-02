plugins {
    id("kmp-compose-lib")
    id("kmp-di")
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    android {
        namespace = "by.overpas.mauth.shared"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.ui.tooling.preview)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.platform)
            implementation(projects.core.db)
            implementation(projects.feature.otp)
            implementation(projects.feature.mainMenu)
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
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.compose.ui.test)
            implementation(libs.mvikotlin.main)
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
