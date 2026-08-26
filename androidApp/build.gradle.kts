import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.metro)
    id("code-coverage")
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(properties["jdk.version"].toString())
    }
}
dependencies {
    implementation(projects.shared)
    implementation(projects.core.platform)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.foundation)
    implementation(libs.compose.runtime)
    implementation(libs.decompose)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(projects.core.uiTest)
    androidTestImplementation(projects.feature.mainMenu)
    androidTestImplementation(projects.feature.mainMenu.uiTest)
    androidTestImplementation(projects.feature.otp)
    androidTestImplementation(projects.feature.otp.uiTest)
    androidTestImplementation(projects.feature.add.manual)
    androidTestImplementation(projects.feature.add.manual.uiTest)
    androidTestImplementation(libs.androidx.compose.ui.test.junit)
    androidTestImplementation(libs.ultron.compose)
    androidTestImplementation(libs.ultron.allure)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)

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
//        testInstrumentationRunnerArguments["clearPackageData"] = "true"
    }
    testOptions {
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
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
        sourceCompatibility = JavaVersion.toVersion(properties["jdk.version"].toString())
        targetCompatibility = JavaVersion.toVersion(properties["jdk.version"].toString())
    }
}