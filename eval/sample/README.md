# Notes sample

A minimal Kotlin Multiplatform / Compose Multiplatform note-taking app for Android and iOS.
Notes are plain text, stored in a local SQLite database through SQLDelight.

## Structure

- `composeApp` — KMP library: UI, repository, database, and both platform entry points.
- `androidApp` — Android application wrapper (`MainActivity`, manifest).
- `iosApp` — Xcode project; builds and embeds the `ComposeApp` framework with Gradle.

## Build

```sh
./gradlew :androidApp:assembleDebug
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
./gradlew :composeApp:testAndroidHostTest
./gradlew detekt
```

Detekt uses the main project config in `../../config/detekt` and the custom rules of `:detekt-rules`.

Open `iosApp/iosApp.xcodeproj` in Xcode to run on iOS.
