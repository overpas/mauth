import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.properties.loadProperties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlinx.serialization)
}

val goldenSetDefault = layout.projectDirectory.file("src/commonMain/resources/golden_set.json")
val config = loadProperties(layout.projectDirectory.file("src/commonMain/resources/config.properties").asFile.path)

kotlin {
    macosArm64()
    linuxArm64()
    linuxX64()

    targets.withType<KotlinNativeTarget>().configureEach {
        binaries {
            executable {
                entryPoint = "main"
                runTaskProvider?.configure {
                    args(
                        goldenSetDefault.asFile.absolutePath,
                        config["repetitions"].toString(),
                    )
                    if (project.hasProperty("baseline")) {
                        args("--baseline")
                    }
                }
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.okio)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
        }
    }
}
