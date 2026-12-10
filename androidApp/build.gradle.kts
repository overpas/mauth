import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("code-coverage")
    id("qa-build-type")
    id("static-analysis")
    alias(libs.plugins.android.application)
    alias(libs.plugins.androidx.baselineprofile)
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
    implementation(projects.core.lock)
    implementation(projects.core.platform)
    implementation(projects.core.work)
    implementation(projects.shared)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.compose.foundation)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.decompose)
    implementation(libs.kotlinx.coroutines.core)

    debugImplementation(libs.compose.ui.tooling)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(projects.core.uiTest)
    androidTestImplementation(projects.core.uiTest.camera)
    androidTestImplementation(projects.core.uiTest.gallery)
    androidTestImplementation(projects.core.uiTest.lock)
    androidTestImplementation(projects.feature.accounts)
    androidTestImplementation(projects.feature.accounts.uiTest)
    androidTestImplementation(projects.feature.add.importing)
    androidTestImplementation(projects.feature.add.importing.uiTest)
    androidTestImplementation(projects.feature.add.manual)
    androidTestImplementation(projects.feature.add.manual.uiTest)
    androidTestImplementation(projects.feature.add.scan)
    androidTestImplementation(projects.feature.add.scan.uiTest)
    androidTestImplementation(projects.feature.edit)
    androidTestImplementation(projects.feature.edit.uiTest)
    androidTestImplementation(projects.feature.export)
    androidTestImplementation(projects.feature.export.uiTest)
    androidTestImplementation(projects.feature.lock)
    androidTestImplementation(projects.feature.lock.uiTest)
    androidTestImplementation(projects.feature.sync)
    androidTestImplementation(projects.feature.sync.uiTest)

    androidTestImplementation(libs.androidx.compose.ui.test.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.ultron.allure)
    androidTestImplementation(libs.ultron.compose)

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
        versionCode = providers.gradleProperty("app.version.code").get().toInt()
        versionName = "1.0"
        testInstrumentationRunner = "com.atiurin.ultron.allure.UltronAllureTestRunner"
    }
    testOptions {
        animationsDisabled = true
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }
    androidResources {
        localeFilters += "en"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/**/LICENSE.txt"
            excludes += "/META-INF/NOTICE.md"
            excludes += "/META-INF/native-image/**"
            excludes += "/META-INF/**/verification.properties"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
            }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(jdkVersion)
        targetCompatibility = JavaVersion.toVersion(jdkVersion)
    }
}

androidComponents {
    onVariants { variant ->
        if (variant.buildType != "debug") {
            variant.packaging.resources.excludes.addAll("/kotlin/**", "/DebugProbesKt.bin")
        }
    }
}

configurations.matching { it.name == "qaBaselineProfile" }.configureEach {
    dependencies.add(project.dependencies.create(projects.androidApp.baselineProfile))
}

baselineProfile {
    mergeIntoMain = true
    automaticGenerationDuringBuild = false
    dexLayoutOptimization = true
}
