import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("code-coverage")
    id("static-analysis")
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.metro)
}

val jdkVersion = properties["jdk.version"].toString()
val isCameraProbeEnabled = providers.gradleProperty("e2e.cameraProbe").isPresent

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(jdkVersion)
    }
}

dependencies {
    implementation(projects.core.platform)
    implementation(projects.shared)

    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.decompose)

    debugImplementation(libs.compose.ui.tooling)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(projects.core.uiTest)
    androidTestImplementation(projects.feature.accounts)
    androidTestImplementation(projects.feature.accounts.uiTest)
    androidTestImplementation(projects.feature.add.manual)
    androidTestImplementation(projects.feature.add.manual.uiTest)
    androidTestImplementation(projects.feature.add.scan)
    androidTestImplementation(projects.feature.add.scan.uiTest)

    androidTestImplementation(libs.androidx.compose.ui.test.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.ultron.allure)
    androidTestImplementation(libs.ultron.compose)
    if (isCameraProbeEnabled) {
        androidTestImplementation(libs.androidx.camera.camera2)
        androidTestImplementation(libs.androidx.camera.core)
        androidTestImplementation(libs.androidx.camera.lifecycle)
        androidTestImplementation(libs.zxing.core)
    }

    androidTestUtil(libs.androidx.test.orchestrator)
    androidTestUtil(libs.androidx.test.services)
}

android {
    namespace = "by.overpas.mauth"
    compileSdk = libs.versions.android.compile.sdk.get().toInt()

    defaultConfig {
        applicationId = "by.overpas.mauth"
        minSdk = libs.versions.android.min.sdk.get().toInt()
        targetSdk = libs.versions.android.target.sdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "com.atiurin.ultron.allure.UltronAllureTestRunner"
    }
    testOptions {
        animationsDisabled = true
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }
    sourceSets {
        getByName("androidTest") {
            if (isCameraProbeEnabled) {
                kotlin.directories.add("src/androidTest/cameraProbe/kotlin")
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(jdkVersion)
        targetCompatibility = JavaVersion.toVersion(jdkVersion)
    }
}
