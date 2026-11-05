plugins {
    id("kmp-compose-lib")
    id("kmp-di")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.qrimage"
    }

    sourceSets {
        val zxingMain by creating {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.zxing.core)
            }
        }
        androidMain {
            dependsOn(zxingMain)
            dependencies {
                implementation(libs.androidx.activity.compose)
            }
        }
        commonMain.dependencies {
            implementation(projects.core.arch)

            implementation(libs.compose.runtime)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        iosMain.dependencies {
            implementation(libs.compose.ui)
        }
        jvmMain {
            dependsOn(zxingMain)
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.filekit.dialogs.compose)
            }
        }
    }
}
