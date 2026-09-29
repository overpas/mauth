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
            export(projects.feature.addNote.tags)
            export(projects.feature.noteDetail.tags)
            export(projects.feature.noteList.tags)
            export(libs.decompose)
            export(libs.essenty.lifecycle)
            export(libs.essenty.state.keeper)
            export(libs.essenty.instance.keeper)
            export(libs.essenty.back.handler)
        }
    }

    android {
        namespace = "by.overpas.notes.shared"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.db)
            implementation(projects.feature.addNote)
            implementation(projects.feature.noteDetail)
            implementation(projects.feature.noteList)

            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.decompose.extensions.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.mvikotlin)
            implementation(mauth.core.arch)
            implementation(mauth.core.platform)

            api(projects.feature.addNote.tags)
            api(projects.feature.noteDetail.tags)
            api(projects.feature.noteList.tags)

            api(libs.decompose)
        }
        commonTest.dependencies {
            implementation(projects.feature.addNote.uiTest)
            implementation(projects.feature.noteDetail.uiTest)
            implementation(projects.feature.noteList.uiTest)

            implementation(libs.mvikotlin.main)
            implementation(mauth.core.ui.test)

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
