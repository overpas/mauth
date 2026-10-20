plugins {
    id("kmp-compose-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.add.scan.ui.test"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.design)
            implementation(projects.core.uiTest)
            implementation(projects.feature.add.scan)
            implementation(projects.feature.add.scan.tags)

            implementation(libs.compose.foundation)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)

            implementation(libs.compose.ui.test)
            implementation(libs.ultron.compose)
        }
    }
}
