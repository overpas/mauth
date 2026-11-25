plugins {
    id("kmp-di")
    id("kmp-lib")
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.serialization"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}
