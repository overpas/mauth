plugins {
    id("kmp-di")
    id("kmp-lib")
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.sync"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.db)
            implementation(projects.core.google)
            implementation(projects.core.kotlinx)
            implementation(projects.core.otp)
            implementation(projects.core.serialization)
            implementation(projects.core.system)
            implementation(projects.core.work)

            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.multiplatform.settings)
        }
        commonTest.dependencies {
            implementation(projects.core.test)

            implementation(libs.essenty.lifecycle)

            implementation(libs.multiplatform.settings.test)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}
