import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("code-coverage")
    id("static-analysis")
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.metro)
}

dependencies {
    implementation(projects.core.design)
    implementation(projects.core.platform)
    implementation(projects.core.strings)
    implementation(projects.core.work)
    implementation(projects.shared)

    implementation(compose.desktop.currentOs)
    implementation(libs.compose.components.resources)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.decompose)
    implementation(libs.decompose.extensions.compose)
    implementation(libs.essenty.back.handler)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.kotlinx.serialization.json)
}

testing {
    suites {
        register<JvmTestSuite>("e2eTest") {
            useJUnitJupiter(libs.versions.junit.jupiter)

            dependencies {
                implementation(project())
                implementation(projects.core.platform)
                implementation(projects.core.uiTest)
                implementation(projects.core.work)
                implementation(projects.feature.accounts.uiTest)
                implementation(projects.feature.add.manual.uiTest)
                implementation(projects.feature.edit.uiTest)
                implementation(projects.feature.export.uiTest)
                implementation(projects.feature.sync.uiTest)
                implementation(projects.shared)

                implementation(libs.allure.junit5)
                implementation(libs.essenty.back.handler)
                implementation(libs.essenty.lifecycle)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(project.dependencies.compose.desktop.currentOs)

                implementation(libs.compose.ui.test)
                implementation(libs.ultron.compose)
            }

            targets.configureEach {
                testTask.configure {
                    systemProperty(
                        "allure.results.directory",
                        rootProject.layout.projectDirectory
                            .dir(".allure/desktop/results")
                            .asFile
                            .absolutePath,
                    )
                }
            }
        }
    }
}

kover {
    currentProject {
        instrumentation {
            disabledForTestTasks.add("e2eTest")
        }
    }
}

compose.desktop {
    application {
        mainClass = "by.overpas.mauth.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "by.overpas.mauth"
            packageVersion = appVersionName().get()
            modules(
                "java.instrument",
                "java.management",
                "java.net.http",
                "java.prefs",
                "java.sql",
                "jdk.security.auth",
                "jdk.unsupported",
            )
            linux {
                iconFile.set(project.file("icons/app-icon.png"))
            }
            macOS {
                iconFile.set(project.file("icons/app-icon.icns"))
                packageVersion = macOsPackageVersion().get()
            }
            windows {
                iconFile.set(project.file("icons/app-icon.ico"))
            }
        }
    }
}
