import org.jetbrains.kotlin.gradle.plugin.mpp.TestExecutable

plugins {
    id("kmp-di")
    id("kmp-lib")
    alias(libs.plugins.sqldelight)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.db"
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.withType<TestExecutable>().configureEach {
            linkerOpts("-lsqlite3")
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.sqlcipher.android)
            implementation(libs.sqldelight.driver.android)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.otp)
            implementation(projects.core.platform)
            implementation(projects.core.storage)
            implementation(projects.core.system)

            implementation(libs.cryptography.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.sqldelight.coroutines.extensions)
        }
        commonTest.dependencies {
            implementation(projects.core.test)

            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.driver.native)
        }
        jvmMain.dependencies {
            implementation(libs.sqldelight.driver.jvm)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

sqldelight {
    databases {
        create("OtpEntriesDatabase") {
            packageName.set("by.overpas.mauth.core.db")
        }
    }
    linkSqlite.set(false)
}
