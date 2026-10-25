plugins {
    id("kmp-lib")
}

val isCameraProbeEnabled = providers.gradleProperty("e2e.cameraProbe").isPresent

kotlin {

    android {
        namespace = "by.overpas.mauth.core.ui.test.camera"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.test.runner)
            implementation(libs.junit)
        }
        getByName("androidDeviceTest") {
            if (isCameraProbeEnabled) {
                kotlin.srcDir("src/androidDeviceTest/probe/kotlin")
                dependencies {
                    implementation(libs.androidx.camera.camera2)
                    implementation(libs.androidx.camera.core)
                    implementation(libs.androidx.camera.lifecycle)
                    implementation(libs.androidx.lifecycle.runtime)
                    implementation(libs.zxing.core)

                    implementation(libs.androidx.test.rules)
                    implementation(libs.androidx.test.runner)
                    implementation(libs.junit)
                }
            }
        }
    }
}
