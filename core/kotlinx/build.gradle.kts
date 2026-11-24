plugins {
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.kotlinx"
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
