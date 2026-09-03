## Tests

Arrange-Act-Assert pattern. newlines between the blocks in unit tests
Load /testing-on-the-toilet skill.
When testing compose code also load /compose-ui-testing-patterns skill.

```bash
./gradlew allTests                           # every module, every runnable target

./gradlew :shared:jvmTest                    # desktop (fastest, no device needed)
./gradlew :shared:testAndroidHostTest        # Android host tests
./gradlew :shared:iosSimulatorArm64Test      # iOS simulator

./gradlew connectedAndroidTest               # UI tests on a running emulator/device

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

### Where a test goes

Two test directories per module, split by whether the test is dexed onto a device:

- `src/uiTest/` — **Compose UI tests only**, plus their fakes. These run on JVM, iOS, the
  Android host (Robolectric) *and* on a device via `connectedAndroidTest`.
- `src/commonTest/` — everything else. Never dexed, never runs on a device.

Page objects do not live in either: they live in the feature's own `ui-test` module — see below.

End-to-end tests are the exception and live outside both: `androidApp/src/androidTest/` on
Android, `iosApp/iosAppUITests/` on iOS — see below.

Add a file to either directory and it is picked up automatically; no build change is
needed. Platform-specific test code still goes in `src/jvmTest/`, `src/androidHostTest/`,
etc. as usual.

The wiring lives in `build-logic/src/main/kotlin/kmp-lib.gradle.kts`: the Android
device-test compilation is a leaf of the `test` source set tree and always inherits that
tree's root — the `commonTest` source set — so the root is pointed at `src/uiTest/` and
ordinary tests get a `nonDeviceTest` child that only the non-device leaves depend on.

### Page objects live in a `ui-test` module

Each feature keeps its page objects in a nested module beside it — `:feature:otp:ui-test`,
`:feature:main-menu:ui-test`, `:feature:add:manual:ui-test` — in `commonMain`, in the same
`…ui` package as the UI they drive. They sit in a main source set because two source sets
consume them: the feature's own `src/uiTest/` and `androidApp/src/androidTest/`, and Gradle
cannot share test code across projects.

There is exactly one page object per piece of UI, used by both. Never write a second page
object for the same UI. The Swift page objects under `iosApp/iosAppUITests/Pages/` are not a
second one — they are the same page object on a toolchain that cannot consume Kotlin test
code, and they mirror its method names.

A page object is an `object`, not a class — Ultron's operations find the test environment on
their own, so nothing needs to be passed in. The single exception is `setContent`, declared as a
`ComposeUiTest` extension inside the object:

```kotlin
object MainMenuPage {

    private val addButton = hasTestTag(MainMenuTags.ADD_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: MainMenuComponent) = setContent {
        MainMenuUi(component = component, modifier = Modifier.fillMaxSize())
    }

    fun clickAddButton() {
        addButton.click()
    }
}
```

A page object never builds its own component: `setContent(component)` takes it as a parameter.
A test calls it as `with(MainMenuPage) { setContent(component) }`, which puts both receivers in
scope; an end-to-end test that drives the already-running app calls `MainMenuPage.clickAddButton()`
directly and never calls `setContent`.

`:shared` is the exception — `RootPage` has no end-to-end consumer and stays in
`shared/src/uiTest/`.

### The UI test base class

Compose UI tests extend `ComposeUiTestBase` from `:core:ui-test`. Add
`implementation(projects.core.uiTest)` to the module's `commonTest` dependencies and
import `by.overpas.mauth.core.ui.test.ComposeUiTestBase`. Its common supertype
`ComposeUiTestInitSetup` already sets MviKotlin's `isAssertOnMainThreadEnabled` to
`false` and applies the Ultron config via `configureCompose()` — never set that flag or that
timeout again in a test. A module whose tests use Ultron also needs
`implementation(libs.ultron.compose)`, because `:core:ui-test` takes it as `implementation`.

`:core:ui-test` is a published module, so its single `androidMain` actual serves both
`androidHostTest` (Robolectric) and `androidDeviceTest` (dexed). That is why the Android
actual carries `@RunWith(AndroidJUnit4::class)`, which delegates to `RobolectricTestRunner`
off-device and `AndroidJUnit4ClassRunner` on-device — do not replace it with either runner
directly. Its `@Config(sdk = [34])` and `@GraphicsMode` come from `libs.robolectric.annotations`
on `androidMain`; that puts ~20 annotation classes into device test APKs but never
Robolectric itself, so on-device delegation is unaffected. `sdk` is pinned below
`compileSdk` because Robolectric cannot boot the current `compileSdk` — raise it only when
Robolectric adds support, and never add `libs.robolectric` proper to `androidMain`.

### End-to-end tests

`androidApp/src/androidTest/` holds tests that drive the whole installed app.

```bash
./scripts/android-e2e-test.sh                  # all e2e tests, report in .allure/android/reports
./gradlew :androidApp:connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=by.overpas.mauth.e2e.SomeTest
```

### iOS end-to-end tests

`iosApp/iosAppUITests/` mirrors `androidApp/src/androidTest/` in XCUITest: the same scenario
against the same app.

```bash
./scripts/ios-e2e.sh                                  # all iOS e2e tests, report in .allure/ios/reports
DEVICE="iPhone 17e" ./scripts/ios-e2e.sh              # on another simulator
./scripts/ios-e2e.sh -only-testing:iosAppUITests/AddOtpEntryE2eTest
```

The script passes `-resultBundlePath` to `xcodebuild` and hands the resulting `.xcresult` to
Allure 3, whose built-in xcresult reader needs no Allure dependency in the Xcode project.
Name each phase of a test with `step("…") { }` from `iosAppUITests/Allure/Step.swift` — an
`XCTContext.runActivity` shim mirroring Ultron's `step`, which the reader turns into an Allure
step — using the same step names as the Kotlin test.

### Test method naming

Use `` `backticked names with spaces` `` freely — except in `src/uiTest/` and
`androidApp/src/androidTest/`, where methods must be camelCase. D8 rejects space characters
in method names below DEX version 040, and those two directories are the only test code
that gets dexed.

A Swift test method carries the `test` prefix XCTest discovers it by, and keeps the Kotlin
name after it: `otpCodeIsDisplayedAfterEntryIsAddedManually` becomes
`testOtpCodeIsDisplayedAfterEntryIsAddedManually`.

### Ultron drives every UI interaction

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

Every Ultron operation — actions included — retries until
`UltronComposeConfig.params.operationTimeoutMs`, which `:core:ui-test` sets to
`UI_TEST_TIMEOUT_MILLIS`. That is why **no `waitUntil…` call may appear anywhere in a test or a
page object**, and why an assertion is written as what it means rather than as a wait:
`assertTextEquals(v)`, not `waitUntilExactlyOneExists(hasTestTag(X) and hasTextExactly(v))`;
`assertDoesNotExist()`, not `waitUntilDoesNotExist(...)`. Stores update on `Dispatchers.Default`,
and the retry is what absorbs that race — as it also absorbs a real SQLite round trip when the
same page object runs end to end on a device.

Use the Ultron name for an operation, not the Compose one: `click`, `typeText`, `replaceText`,
`clearText`, `scrollTo`, `setSelection`, `assertMatches`, `getNodeConfigProperty`.

A test enters Ultron through `runUltronUiTest { }` — a drop-in for `runComposeUiTest`, still
`@ExperimentalTestApi`, which installs the test environment Ultron's operations read from. An
e2e test enters through `runE2eTest<MainActivity> { }` from `:core:ui-test` instead.

### No helper functions in tests

Never define helper functions inside a test class — no builders/factories with default
arguments, no custom `assertX` wrappers, no shared setup functions. Write every value as a
full literal at the point of use, and inline assertion logic into each test body, repeating
it as needed. A test case must be readable top to bottom without jumping to another
function to learn what the data actually is. Verbosity and duplication are the accepted
cost; do not "clean it up" into helpers later.

### Where tests are not needed

- Generated code, DI setup code, and other code excluded from test coverage
- Simple classes that serve the purpose of a "Factory", which simply redirects to other creator
  class or function
- Top level and `object` variables and constants
- Classes that fulfill the "helper" role for testing or previewing UI

### Asserts

- Unit tests must have only 1 assert per test
- Assertion must be as simple as possible. Do not compound function calls in it, extract the actual
  to a variable
- Expected value must never be calculated/produced by function calls in the assertion body
- When an exception is expected to be thrown - do not assert the exception message
