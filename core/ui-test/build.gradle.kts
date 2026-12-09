import com.android.build.api.dsl.KotlinMultiplatformAndroidDeviceTestCompilation

plugins {
    id("kmp-lib")
    alias(libs.plugins.compose.compiler)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.ui.test"
        compilations.withType<KotlinMultiplatformAndroidDeviceTestCompilation>().configureEach {
            instrumentationRunner = "com.atiurin.ultron.allure.UltronAllureTestRunner"
        }
    }

    sourceSets {
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.compose.ui.test.manifest)
            implementation(libs.androidx.test.runner)
            implementation(libs.junit)
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.robolectric.annotations)
            implementation(libs.ultron.allure)
        }
        commonMain.dependencies {
            implementation(libs.mvikotlin)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
        jvmMain.dependencies {
            implementation(libs.allure.java.commons)
        }
    }
}
