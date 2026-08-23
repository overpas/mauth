plugins {
    id("kmp-compose-lib")
    alias(libs.plugins.metro)
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            export(projects.feature.otp.tags)
            export(projects.feature.mainMenu.tags)
            export(projects.feature.add.manual.tags)
            export(libs.decompose)
            export(libs.essenty.lifecycle)
            export(libs.essenty.state.keeper)
            export(libs.essenty.instance.keeper)
            export(libs.essenty.back.handler)
        }
    }

    android {
        namespace = "by.overpas.mauth.shared"
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.ui.tooling.preview)
        }
        commonMain.dependencies {
            implementation(projects.core.arch)
            implementation(projects.core.platform)
            implementation(projects.core.system)
            implementation(projects.core.db)
            implementation(projects.core.otp)
            implementation(projects.feature.otp)
            implementation(projects.feature.mainMenu)
            implementation(projects.feature.add.manual)
            api(projects.feature.otp.tags)
            api(projects.feature.mainMenu.tags)
            api(projects.feature.add.manual.tags)
            implementation(libs.mvikotlin)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.kotlinx.coroutines.core)
            api(libs.decompose)
            implementation(libs.decompose.extensions.compose)
            implementation(libs.kotlinx.serialization.json)
        }
        iosMain.dependencies {
            api(libs.essenty.lifecycle)
            api(libs.essenty.state.keeper)
            api(libs.essenty.instance.keeper)
            api(libs.essenty.back.handler)
        }
        commonTest.dependencies {
            implementation(projects.core.uiTest)
            implementation(libs.mvikotlin.main)

            implementation(libs.ultron.compose)
        }
    }
}
