plugins {
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.serialization)

            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.test)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
