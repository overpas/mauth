# Notes sample

A minimal Kotlin Multiplatform / Compose Multiplatform note-taking app for Android and iOS. Notes
are plain text, stored in a local SQLite database through SQLDelight.

The app follows the conventions in `.claude/skills/code-conventions` of the mauth repository.

## Structure

- `shared` — app shell: root component, stack and sheet navigation (Decompose), root UI, Metro
  graphs and the iOS framework `Shared`.
- `core:db` — the notes store: SQLite schema, per-target drivers.
- `core:strings` — all user-visible strings as Compose resources.
- `feature:note-list`, `feature:add-note`, `feature:note-detail` — one module per feature, each with
  a nested `tags` module (test tags) and `ui-test` module (page objects).
- `androidApp` — Android entry point and e2e tests.
- `iosApp` — Xcode project; builds and embeds the `Shared` framework with Gradle, and holds the
  XCUITest e2e tests.

## Parts taken from mauth

The build includes the mauth build (`includeBuild("../..")`) and uses:

- `core:arch`, `core:platform`, `core:test` and `core:ui-test`, through the `mauth` version catalog.
- The convention plugins of `build-logic` and the mauth version catalog as `libs`.
- The detekt config in `../../config/detekt` and the custom rules of `:detekt-rules`.

## Build and test

```sh
./gradlew allTests
./gradlew :feature:note-list:jvmTest
./gradlew :feature:note-list:testAndroidHostTest
./gradlew :feature:note-list:iosSimulatorArm64Test
./gradlew detekt
./gradlew :androidApp:assembleDebug
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
./scripts/android-e2e-test.sh # needs a connected emulator or a device
./scripts/ios-e2e.sh # runs on the iOS simulator
```

Never run `./gradlew build`: it compiles every iOS target and does not finish on the daily machine.
Never run the Android emulator and the iOS simulator at the same time.

Open `iosApp/iosApp.xcodeproj` in Xcode to run on iOS.
