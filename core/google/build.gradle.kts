import java.io.StringReader
import java.util.Properties

plugins {
    id("kmp-compose-lib")
    id("kmp-di")
    alias(libs.plugins.kotlinx.serialization)
}

abstract class GenerateGoogleClientConfig : DefaultTask() {

    @get:Input
    abstract val iosClientId: Property<String>

    @get:Input
    abstract val desktopClientId: Property<String>

    @get:Input
    abstract val desktopClientSecret: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val directory = outputDirectory.get().asFile.resolve("by/overpas/mauth/core/google")
        directory.mkdirs()
        directory.resolve("GoogleClientConfig.kt").writeText(
            """
                package by.overpas.mauth.core.google

                internal object GoogleClientConfig {

                    const val IOS_CLIENT_ID = "${iosClientId.get()}"

                    const val DESKTOP_CLIENT_ID = "${desktopClientId.get()}"

                    const val DESKTOP_CLIENT_SECRET = "${desktopClientSecret.get()}"
                }
            """.trimIndent() + "\n",
        )
    }
}

val localProperties = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .orElse("")
    .map { text -> Properties().apply { load(StringReader(text)) } }

val generateGoogleClientConfig = tasks.register<GenerateGoogleClientConfig>(
    "generateGoogleClientConfig",
) {
    description = "Generates the Google client ids from local.properties"
    iosClientId.set(localProperties.map { it.getProperty("google.clientId.ios", "") })
    desktopClientId.set(localProperties.map { it.getProperty("google.clientId.desktop", "") })
    desktopClientSecret.set(
        localProperties.map { it.getProperty("google.clientSecret.desktop", "") },
    )
    outputDirectory.set(layout.buildDirectory.dir("generated/googleClientConfig"))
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
            implementation(libs.multiplatform.settings.coroutines)
        }
        commonTest.dependencies {
            implementation(libs.multiplatform.settings.test)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        jvmMain.dependencies {
            implementation(libs.java.keyring)
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
        val oauthMain by creating {
            dependsOn(commonMain.get())
            kotlin.srcDir(generateGoogleClientConfig.flatMap { it.outputDirectory })

            dependencies {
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
