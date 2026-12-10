plugins {
    id("code-coverage")
    id("static-analysis")
    alias(libs.plugins.android.test)
    alias(libs.plugins.androidx.baselineprofile)
}

val jdkVersion = properties["jdk.version"].toString()

android {
    namespace = "by.overpas.mauth.baselineprofile"
    compileSdk = libs.versions.android.compile.sdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.baseline.profile.min.sdk.get().toInt()
        targetSdk = libs.versions.android.target.sdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(jdkVersion)
        targetCompatibility = JavaVersion.toVersion(jdkVersion)
    }
    buildTypes {
        create("qa") {
            matchingFallbacks += "release"
        }
    }
    targetProjectPath = ":androidApp"
}

baselineProfile {
    useConnectedDevices = true
}

dependencies {
    implementation(projects.feature.accounts.tags)

    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.junit)
}
