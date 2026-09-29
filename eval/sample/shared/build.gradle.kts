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
            export(projects.eval.sample.feature.addNote.tags)
            export(projects.eval.sample.feature.noteDetail.tags)
            export(projects.eval.sample.feature.noteList.tags)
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
            implementation(projects.core.arch)
            implementation(projects.core.platform)
            implementation(projects.eval.sample.core.db)
            implementation(projects.eval.sample.feature.addNote)
            implementation(projects.eval.sample.feature.noteDetail)
            implementation(projects.eval.sample.feature.noteList)

            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.decompose.extensions.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.mvikotlin)

            api(projects.eval.sample.feature.addNote.tags)
            api(projects.eval.sample.feature.noteDetail.tags)
            api(projects.eval.sample.feature.noteList.tags)

            api(libs.decompose)
        }
        commonTest.dependencies {
            implementation(projects.core.uiTest)
            implementation(projects.eval.sample.feature.addNote.uiTest)
            implementation(projects.eval.sample.feature.noteDetail.uiTest)
            implementation(projects.eval.sample.feature.noteList.uiTest)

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
