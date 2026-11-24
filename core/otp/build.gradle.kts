plugins {
    id("kmp-di")
    id("kmp-lib")
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.otp"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.kotlinx)
            implementation(projects.core.system)

            implementation(libs.cryptography.core)
            implementation(libs.cryptography.provider.optimal)
            implementation(libs.encoding.base32)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.protobuf)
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
