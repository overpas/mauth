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

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(jdkVersion)
    }
}

dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.decompose)
    implementation(mauth.core.platform)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(projects.feature.addNote.uiTest)
    androidTestImplementation(projects.feature.noteDetail.uiTest)
    androidTestImplementation(projects.feature.noteList.uiTest)

    androidTestImplementation(mauth.core.ui.test)

    androidTestImplementation(libs.androidx.compose.ui.test.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.ultron.allure)
    androidTestImplementation(libs.ultron.compose)

    androidTestUtil(libs.androidx.test.orchestrator)
    androidTestUtil(libs.androidx.test.services)
}

android {
    namespace = "by.overpas.notes.android"
    compileSdk = libs.versions.android.compile.sdk.get().toInt()

    defaultConfig {
        applicationId = "by.overpas.notes"
        minSdk = libs.versions.android.min.sdk.get().toInt()
        targetSdk = libs.versions.android.target.sdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "com.atiurin.ultron.allure.UltronAllureTestRunner"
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
        sourceCompatibility = JavaVersion.toVersion(jdkVersion)
        targetCompatibility = JavaVersion.toVersion(jdkVersion)
    }
}
