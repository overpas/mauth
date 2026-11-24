plugins {
    id("kmp-di")
    id("kmp-lib")
    alias(libs.plugins.sqldelight)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.db"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.androidx.datastore.tink)
            implementation(libs.multiplatform.settings.datastore)
            implementation(libs.sqlcipher.android)
            implementation(libs.sqldelight.driver.android)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.otp)
            implementation(projects.core.platform)
            implementation(projects.core.system)

            implementation(libs.cryptography.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.settings.coroutines)
            implementation(libs.sqldelight.coroutines.extensions)
        }
        commonTest.dependencies {
            implementation(projects.core.test)

            implementation(libs.multiplatform.settings.test)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        iosMain.dependencies {
            implementation(projects.core.storage)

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
