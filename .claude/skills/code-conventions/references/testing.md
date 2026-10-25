# Testing

Arrange-Act-Assert pattern. newlines between the blocks in unit tests
Use /testing-on-the-toilet skill.
When testing compose code also use /compose-ui-testing-patterns skill.

```bash
./gradlew allTests                           # every module, every runnable target

./gradlew :shared:jvmTest                    # desktop (fastest, no device needed)
./gradlew :shared:testAndroidHostTest        # Android host tests
./gradlew :shared:iosSimulatorArm64Test      # iOS simulator

./gradlew connectedAndroidTest               # UI tests on a running emulator/device, no camera image

./scripts/android-e2e-test.sh                # Android e2e tests + Allure report
./scripts/ios-e2e.sh                         # iOS e2e tests + Allure report

./gradlew koverHtmlReport                    # coverage report at build/reports/kover/
./gradlew koverVerify                        # fails under 80% line coverage
```

Prefer `:shared:jvmTest` for rapid feedback on shared logic changes; run `allTests`
before pushing.

Never run `./gradlew build`. It compiles every iOS target and exhausts the daemon heap on this
machine, so it does not finish; run the narrow per-target tasks instead, one at a time. The Android
emulator and the iOS simulator must never run at the same time — shut one down and confirm it is
gone before the other starts.

## Where a test goes

Two test directories per module:

- `src/uiTest/` — **Compose UI tests only**, plus their fakes. These run on JVM, iOS, the
  Android host (Robolectric) *and* on a device via `connectedAndroidTest`.
- `src/commonTest/` — everything else. Never dexed, never runs on a device.

End-to-end tests are the exception and live outside both: `androidApp/src/androidTest/` on
Android, `iosApp/iosAppUITests/` on iOS — see below.

## Page objects

Each feature keeps its page objects in a nested module beside it — `:feature:<feature>:ui-test` — in
`commonMain`, in the same `…ui` package as the UI they drive.

There is exactly one page object per piece of UI, used by both. Never write a second page
object for the same UI. The Swift page objects under `iosApp/iosAppUITests/Pages/` are not a
second one — they are the same page object on a toolchain that cannot consume Kotlin test
code, and they mirror its method names.

A page object is an `object`, not a class — Ultron's operations find the test environment on
their own, so nothing needs to be passed in. The single exception is `setContent`, declared as a
`ComposeUiTest` extension inside the object:

```kotlin
object AccountsPage {

    private val addButton = hasTestTag(AccountsTags.ADD_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: AccountsComponent) = setContent {
        AccountsUi(component = component, modifier = Modifier.fillMaxSize())
    }

    fun clickAddButton() {
        addButton.click()
    }
}
```

## End-to-end tests

`androidApp/src/androidTest/` holds tests that drive the whole installed app.

```bash
./scripts/android-e2e-test.sh                  # all e2e tests, report in .allure/android/reports
./scripts/android-e2e-test.sh -Pandroid.testInstrumentationRunnerArguments.class=by.overpas.mauth.e2e.SomeTest
E2E_CAMERA_IMAGE=/path/to/qr.jpg ./scripts/android-e2e-test.sh   # another back camera image
ANDROID_SERIAL=emulator-5554 ./scripts/android-e2e-test.sh       # on a running device instead
```

The Android script owns its device: it writes the AVD `e2e` into `e2e-avd` in the git common
directory, never into `~/.android/avd`, boots it headless on port 5584 without animations, soft
keyboard, spell check, autofill, heads-up notifications, error dialogs, package verifier and lock
screen, and powers it off after the Allure pull. `E2E_SYSTEM_IMAGE` (sdkmanager id, default
`system-images;android-36.1;google_apis_playstore;<host abi>`), `E2E_CAMERA_IMAGE`,
`E2E_EMULATOR_PORT`, `E2E_GRPC_PORT` (default the emulator port + 3000), `E2E_AVD_HOME` and
`BOOT_TIMEOUT` change it, and `ANDROID_SERIAL` runs on that
device as it is. Delete the AVD (about 2.5 GB) with `rm -rf "$(git rev-parse --git-common-dir)/e2e-avd"`.

The back camera shows `E2E_CAMERA_IMAGE` (PNG or JPEG) or the app's own
`androidApp/src/androidTest/camera/back.png`, if any, through `-camera-back environment`, because
the plain `imagefile:` mode gives the guest no back camera. Only the left 3:4 part of a centred 4:3 landscape crop of the image reaches the
camera, about x 0–500, y 270–930 of a 900x1200 image, so keep the code inside it.

A test chooses another image from `androidApp/src/androidTest/camera/` by its file name with the rule
from `:core:ui-test:camera`; `BackCamera.show("…")` switches it inside a step, for example while
the scanner is open:

```kotlin
@get:Rule
val backCameraImage = BackCameraImage("switch-b.png")
```

The rule logs a request that the module's camera relay (`core/ui-test/camera/scripts/camera-relay.sh`,
started by the Android e2e script) serves through the emulator gRPC endpoint, and it returns once the
camera shows the image; after the test it shows the boot image again (the reserved name `default`).
The relay needs an emulator that booted with an `environment.ini`, so the rule fails on a physical
device. Give each QR image a secret that no other test uses: the scanner rejects a secret that a
leftover account already has. The iOS simulator has no camera, so these tests have no iOS
counterpart. Keep `:core:ui-test:camera` free of other project modules and of Compose and Ultron, so
it can leave the project. `./scripts/android-camera-probe.sh` measures the switch again with the
module's opt-in probe (`-Pe2e.cameraProbe`). Findings and timings:
`docs/investigations/emulator-camera-per-test.md`.

Name each phase of a test with `step("…") { }` from `:core:ui-test`, not Ultron's: with the
instrumentation argument `stepScreenshots=true` it waits for Compose idle and a still screen and
attaches a screenshot at the end of the phase. Only the demo capture sets the argument, because the wait slows
regular runs. End each action step with an assertion that waits for the action's visible result,
such as the next screen, menu or dialog: the app reacts on background dispatchers that neither
Compose idling nor XCUITest waits for, so a step without it can end, and be shot, too early.

## iOS end-to-end tests

`iosApp/iosAppUITests/` mirrors `androidApp/src/androidTest/` in XCUITest: the same scenario
against the same app.

```bash
./scripts/ios-e2e.sh                                  # all iOS e2e tests, report in .allure/ios/reports
DEVICE="iPhone 17e" ./scripts/ios-e2e.sh              # on another simulator
OS_VERSION=27.0 DEVICE="iPhone 18 Pro" ./scripts/ios-e2e.sh  # on another iOS version
./scripts/ios-e2e.sh -only-testing:iosAppUITests/AddAccountE2eTest
```

The script pins the simulator to `DEVICE` on `OS_VERSION` (default iPhone 17 Pro on iOS 26.5) and
fails if that pair is not installed; a device name alone makes `xcodebuild` pick the newest iOS.
The script passes `-resultBundlePath` to `xcodebuild` and hands the resulting `.xcresult` to
Allure 3, whose built-in xcresult reader needs no Allure dependency in the Xcode project.
Name each phase of a test with `step("…") { }` from `iosAppUITests/Allure/Step.swift` — an
`XCTContext.runActivity` shim mirroring the Kotlin `step`, which the reader turns into an Allure
step with its end-of-phase screenshot when `TEST_RUNNER_STEP_SCREENSHOTS=1` is set for
`xcodebuild` — using the same step names as the Kotlin test.

## E2e scripts for other apps

Both e2e scripts serve any app in the repository. `APP_DIR` (relative to the repository root)
selects the app, `APP_ID` sets the Android application ID and `BUNDLE_ID` the iOS bundle ID. Add a
thin wrapper that sets them, not a copy of the script.

## Test method naming

Use `` `backticked names with spaces` `` freely — except in `src/uiTest/` and
`androidApp/src/androidTest/`, where methods must be camelCase.

A Swift test method carries the `test` prefix XCTest discovers it by, and keeps the Kotlin
name after it: `accountCodeIsDisplayedAfterAccountIsAddedManually` becomes
`testAccountCodeIsDisplayedAfterAccountIsAddedManually`.

## Ultron drives every UI interaction

UI tests and page objects use [Ultron](https://open-tool.github.io/ultron/)
(`libs.ultron.compose`), never the raw Compose test API. A locator is a plain
`SemanticsMatcher` — `hasTestTag(SomeTags.FIELD)` — and every operation hangs straight off it:

```kotlin
private val saveButton = hasTestTag(AddManualTags.SAVE_BUTTON)

fun clickSave() {
    saveButton.click()
}
fun assertSaveButtonIsEnabled() {
    saveButton.assertIsEnabled()
}
fun assertNameEquals(name: String) {
    nameField.assertTextEquals(name)
}
fun assertNameErrorIsNotDisplayed() {
    nameFieldError.assertDoesNotExist()
}
```

Use the Ultron name for an operation, not the Compose one: `click`, `typeText`, `replaceText`,
`clearText`, `scrollTo`, `setSelection`, `assertMatches`, `getNodeConfigProperty`.

A test enters Ultron through `runUltronUiTest { }` — a drop-in for `runComposeUiTest`, still
`@ExperimentalTestApi`, which installs the test environment Ultron's operations read from. An
e2e test enters through `runE2eTest<MainActivity> { }` from `:core:ui-test` instead.

## No helper functions in tests

Never define helper functions inside a test class — no builders/factories with default
arguments, no shared setup functions. A test case must be readable top to bottom without jumping to
another function to learn what the data actually is. Verbosity and duplication are the accepted
cost; do not "clean it up" into helpers later.

## Where tests are not needed

- Generated code, DI setup code, and other code excluded from test coverage.
- Simple classes that serve the purpose of a "Factory", which simply redirects to other creator
  class or function.
- Classes and functions made for preview, usually having "preview" in their name.
- Top level and `object` variables and constants
- Classes that fulfill the "helper" role for testing purposes.
