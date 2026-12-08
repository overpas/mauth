plugins {
    id("kmp-compose-lib")
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.metro)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            export(projects.feature.accounts.tags)
            export(projects.feature.add.importing.tags)
            export(projects.feature.add.manual.tags)
            export(projects.feature.add.scan.tags)
            export(projects.feature.edit.tags)
            export(projects.feature.export.tags)
            export(projects.feature.lock.tags)
            export(projects.feature.sync.tags)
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
            implementation(projects.core.accountResult)
            implementation(projects.core.arch)
            implementation(projects.core.camera)
            implementation(projects.core.db)
            implementation(projects.core.design)
            implementation(projects.core.google)
            implementation(projects.core.lock)
            implementation(projects.core.network)
            implementation(projects.core.otp)
            implementation(projects.core.platform)
            implementation(projects.core.qrImage)
            implementation(projects.core.serialization)
            implementation(projects.core.storage)
            implementation(projects.core.sync)
            implementation(projects.core.system)
            implementation(projects.core.work)
            implementation(projects.feature.accounts)
            implementation(projects.feature.add.importing)
            implementation(projects.feature.add.manual)
            implementation(projects.feature.add.scan)
            implementation(projects.feature.edit)
            implementation(projects.feature.export)
            implementation(projects.feature.lock)
            implementation(projects.feature.sync)

            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.decompose.extensions.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.mvikotlin)
            implementation(libs.mvikotlin.extensions.coroutines)

            api(projects.feature.accounts.tags)
            api(projects.feature.add.importing.tags)
            api(projects.feature.add.manual.tags)
            api(projects.feature.add.scan.tags)
            api(projects.feature.edit.tags)
            api(projects.feature.export.tags)
            api(projects.feature.lock.tags)
            api(projects.feature.sync.tags)

            api(libs.decompose)
        }
        commonTest.dependencies {
            implementation(projects.core.uiTest)
            implementation(projects.feature.add.scan.uiTest)
            implementation(projects.feature.lock.uiTest)

            implementation(libs.mvikotlin.main)

            implementation(libs.ultron.compose)
        }
        iosMain.dependencies {
            api(libs.essenty.back.handler)
            api(libs.essenty.instance.keeper)
            api(libs.essenty.lifecycle)
            api(libs.essenty.state.keeper)
        }
    }
}
