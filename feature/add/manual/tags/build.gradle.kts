plugins {
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.feature.add.manual.tags"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.otp)
        }
    }
}
