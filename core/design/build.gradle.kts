plugins {
    id("kmp-compose-lib")
}

val thePackage = "by.overpas.mauth.core.design"

kotlin {

    android {
        namespace = thePackage
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }

        commonMain.dependencies {
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.qrose.encoder.matrix)
        }

        commonTest.dependencies {
            implementation(projects.core.uiTest)

            implementation(libs.ultron.compose)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = thePackage
}
