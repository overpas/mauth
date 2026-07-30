plugins {
    id("kmp-lib")
    alias(libs.plugins.sqldelight)
    id("kmp-di")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.db"
    }

    sourceSets {
        commonMain.dependencies {
            // api: DbProviders exposes the dispatcher qualifiers from core:arch
            api(projects.core.arch)
            implementation(projects.core.platform)
            implementation(projects.core.otp)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.sqldelight.coroutines.extensions)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.driver.android)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.driver.native)
        }
        jvmMain.dependencies {
            implementation(libs.sqldelight.driver.jvm)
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

sqldelight {
    databases {
        create("OtpEntriesDatabase") {
            packageName.set("by.overpass.mauth.core.db")
        }
    }
    linkSqlite.set(false)
}
