plugins {
    id("kmp-lib")
}

kotlin {

    android {
        namespace = "by.overpas.mauth.smoke"
    }

    sourceSets {
        getByName("androidDeviceTest").dependencies {
            implementation(projects.core.uiTest.lock)
            implementation(projects.feature.accounts.tags)
            implementation(projects.feature.add.manual.tags)
            implementation(projects.feature.export.tags)
            implementation(projects.feature.lock.tags)
            implementation(projects.feature.sync.tags)

            implementation(libs.androidx.test.ext.junit)
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.uiautomator)
            implementation(libs.junit)
        }

        getByName("androidMain").dependencies {
            implementation(projects.feature.accounts.tags)

            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.uiautomator)
        }
    }
}

tasks.matching { it.name == "connectedAndroidDeviceTest" }.configureEach {
    mustRunAfter(":androidApp:installQa")
}
