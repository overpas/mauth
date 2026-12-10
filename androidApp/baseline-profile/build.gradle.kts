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
        minSdk = 28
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
    sourceSets {
        getByName("main") {
            kotlin.directories.add("src/androidTest/kotlin")
        }
    }
    targetProjectPath = ":androidApp"
    experimentalProperties["android.experimental.self-instrumenting"] = true
}

baselineProfile {
    useConnectedDevices = true
}

androidComponents {
    onVariants { variant ->
        val isQa = variant.buildType.orEmpty().endsWith("qa", ignoreCase = true)
        val targetAppId = if (isQa) "by.overpas.mauth.qa" else "by.overpas.mauth"
        variant.instrumentationRunnerArguments.put("targetAppId", targetAppId)
    }
}

dependencies {
    implementation(projects.feature.accounts.tags)

    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.junit)
}
