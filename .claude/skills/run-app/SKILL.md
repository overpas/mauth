---
name: run-app
description: Build and run the mauth app for a specific target platform
---

Use these commands for each target:

- **Desktop (hot reload)**: `./gradlew :desktopApp:hotRun --auto`
- **Desktop (standard)**: `./gradlew :desktopApp:run`
- **Android debug APK**: `./gradlew :androidApp:assembleDebug`
- **Android tests**: `./gradlew :shared:testAndroidHostTest`
- **Desktop tests**: `./gradlew :shared:jvmTest`
- **iOS tests**: `./gradlew :shared:iosSimulatorArm64Test`
- **All common tests**: `./gradlew :shared:allTests`
- **UI tests on a device**: `./gradlew connectedAndroidTest` (needs a running emulator; runs
  everything under `src/uiTest/`)

Always prefer desktop tests for fastest iteration. Use Android tests only for Android-specific code.
