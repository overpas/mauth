plugins {
    id("kmp-lib")
    id("kmp-di")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.otp"
    }

    sourceSets {
        commonMain.dependencies {
            // api: consumers need the AppScope contributions from this module on their
            // classpath — TotpGenerator's `() -> Instant` is bound by SystemProviders
            api(projects.core.system)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.cryptography.core)
            implementation(libs.cryptography.provider.optimal)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.espresso.core)
        }
    }
}
