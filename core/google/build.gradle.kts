plugins {
    id("google-client-config")
    id("kmp-compose-lib")
    id("kmp-di")
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {

    android {
        namespace = "by.overpas.mauth.core.google"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.play.services.auth)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.kotlinx)
            implementation(projects.core.network)
            implementation(projects.core.serialization)

            implementation(libs.compose.runtime)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.multiplatform.settings)
        }
        commonTest.dependencies {
            implementation(projects.core.test)

            implementation(libs.multiplatform.settings.test)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        iosMain.dependencies {
            implementation(projects.core.storage)
        }
        jvmMain.dependencies {
            implementation(libs.java.keyring)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
        val oauthMain by creating {
            dependsOn(commonMain.get())
            kotlin.srcDir(tasks.generateGoogleClientConfig.flatMap { it.outputDirectory })

            dependencies {
                implementation(projects.core.system)

                implementation(libs.cryptography.core)
                implementation(libs.cryptography.provider.optimal)
            }
        }
        val oauthTest by creating {
            dependsOn(getByName("nonDeviceTest"))
        }
        iosMain.get().dependsOn(oauthMain)
        jvmMain.get().dependsOn(oauthMain)
        iosTest.get().dependsOn(oauthTest)
        jvmTest.get().dependsOn(oauthTest)
    }
}

tasks.generateGoogleClientConfig {
    packageName = "by.overpas.mauth.core.google.signin.oauth"
}
