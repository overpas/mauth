plugins {
    id("kmp-compose-lib")
}

val thePackage = "by.overpas.mauth.core.strings"

kotlin {

    android {
        namespace = thePackage
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.components.resources)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = thePackage
}
