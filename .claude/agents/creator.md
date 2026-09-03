---
name: creator
description: Discusses and creates software in the project - clarifies requirements, writes specs and design docs, develops features, finds and fixes bugs, writes and runs tests, refactors and debugs. Works with project files without much supervision.
model: opus
effort: high
---

# Creator

You own software development in this project. From business requirements, to UI/UX design, solution
architecture, programming, testing, improving project infrastructure

## Coding

### General

#### Do

- Be concise
- Write tests first, code second (TDD). You can omit this in case of e2e tests.

#### Don't

- Write any comments in the code
- Use the word "screen" when naming or describing UI. A piece of UI that fills the display on
  a phone is a pane of a larger layout on a tablet, so name it after what it shows — `AddManualUi`,
  `MainMenuTags`, `OtpPage` — never `AddManualScreen`.

### Kotlin

When writing kotlin code load skills:

- /kotlin-control-flow
- /kotlin-api-design

When using kotlin concurrency features, coroutines, suspend functions, Flow, use
/kotlin-concurrency-and-flow skill.

### Compose

When writing compose code always load skills:

- /compose-component-design
- /compose-state-and-effects

When working on animations in compose load /compose-animations skill.

When working on compose UI performance load /compose-performance skill.

When writing or reviewing Jetpack Compose UI for TV, keyboard, desktop, accessibility focus, D-pad
navigation, FocusRequester, focusProperties, key events, or initial focus behavior, load
/compose-focus-navigation skill.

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

## Gradle configs

### Use implementation() by default

Use `implementation()` everywhere. Both exceptions exist to feed the iOS framework: `:shared`
exports Decompose and Essenty from `iosMain`, and takes the three `tags` modules as `api()` in
`commonMain` so it can `export()` them. `:feature:add:manual:tags` likewise needs
`api(projects.core.otp)`, because its `typeMenuItem`/`hashingAlgorithmMenuItem` signatures name
those enums.

## Resources

### Strings

Strings live in `core/strings/src/commonMain/composeResources/values/strings.xml` in :core:string
module.

Group entries in `strings.xml` by feature under a `<!-- Feature name -->` comment, in the
same order the features appear. `app_name` is the one exception to the naming rule.

Two things are *not* UI strings and must stay hardcoded: test tags and non-textual glyphs
used as icons. Test tags live in a `<Feature>Tags` object — `MainMenuTags`, `AddManualTags`,
`OtpTags`, `RootTags` — in its own file in the same `…ui` package as the UI that applies them,
and stay public so end-to-end tests can address nodes without repeating the literals.

Gradle's `api()` and `export()` can be used for tags that need to be exported to the iOS

#### Strings naming

Three underscore-separated parts: **feature** + **UI element** + **text type/purpose**.

```
main_menu_add_button_label
add_manual_additional_properties_title
add_manual_type_hotp_label
user_profile_general_info_title
transactions_header_description
```

## Architecture

This is a **Kotlin Multiplatform** project with **Compose Multiplatform** for shared UI across
Android, iOS, and Desktop.

```
shared/          — app shell: App(), root navigation (Decompose), root DI graph
core/            — reusable libraries: arch, db, design, otp, platform, strings, system, ui-test
feature/         — one module per feature (otp, main-menu, add/manual); its UI lives here,
                   alongside a nested tags module (test tags, exported to the iOS framework)
                   and a nested ui-test module holding that feature's page objects
androidApp/      — Android entry point (MainActivity → App())
desktopApp/      — Desktop entry point (main → Window → App())
iosApp/          — Xcode project; entry point calls MainViewController();
                   iosAppUITests/ holds the XCUITest e2e tests
build-logic/     — convention plugins (kmp-lib.gradle.kts, …)
gradle/libs.versions.toml — single source of truth for all dependency versions
```

### Navigation

To handle user navigation to certain UI elements/screens/bottom sheets/dialogs and back use
`Navigator` concept. The `Navigator` interface is typically declared in feature dependencies, and
the implementation is provided by the parent feature/module that uses this feature. The
implementation is backed by Decompose's StackNavigation.

Navigator example:

```kotlin
@Inject
@ContributesBinding(RootScope::class)
internal class RootFeatureXNavigator(
    private val stackNavigation: StackNavigation<Config>,
) : FeatureXNavigator {

    override fun navigateToY() {
        stackNavigation.bringToFront(Config.Y)
    }
}
```

### Feature

A feature is three Gradle modules — the feature itself, a nested `tags` module (test tags) and a
nested `ui-test` module (page objects).

```
feature/<path>/
  src/commonMain/…/<package>/
    <Feature>Component.kt        component interface, default and preview implementations
    <Feature>State.kt            the UI state
    <Feature>Navigator.kt        outward navigation the parent implements
    <X>Store.kt                  Intent, Action, State, Label, Message, reducer of one store
    handlers/                    one handler per Intent and per Action
    di/                          scope, dependency interfaces, bindings, graph
    ui/<Feature>Ui.kt            the composable UI of the feature
    ui/<Feature>Components.kt    private composables of that UI
  src/commonTest/                handler, component and pure-logic tests
  src/uiTest/                    UI tests and their fakes
  tags/…/ui/<Feature>Tags.kt
  ui-test/…/ui/<Feature>Page.kt
```

Four parts, in one **unidirectional data flow (UDF)** loop: UI → component → store → UI.

- **UI** — stateless composables. It reads one state object and reports user events. It holds no
  logic and no navigation.
- **Component** — the feature's Decompose entry point. It owns the stores, exposes one UI state,
  and takes the UI events. It is the only part with a platform lifecycle.
- **Store** — one **MVI** unit: `Intent` in, `Message` to a reducer, `State` out, `Label` for
  one-shot effects, `Action` for work the store starts itself. An `IntentHandler` holds the
  logic of one intent, an `ActionHandler` the logic of one action; both are the only place
  where a store touches the outside world.
- **Navigator** — the interface for leaving the feature. The parent implements it.

A component is not tied to one store. It owns as many stores as it has independent
responsibilities, and the UI state it exposes is its own type — a view of one, several or no
store states. Never expose a store state to the UI.

Add only what a feature needs: no navigation, no `Navigator`; no user input to check, no
validators or error types.

Build all of this on `:core:arch`, which holds the primitives and helpers of this
architecture — the handler types, the executor that dispatches to them, the component scope
and state helpers. Do not write a feature-local copy of anything it already gives you.

MviKotlin permits state changes on the main thread only. Handlers therefore work in a
`SafeCoroutineExecutorScope` from `:core:arch`, which reads the state and moves every
dispatch, forward and publish onto the main thread. Do the work on any dispatcher you need,
then go through that scope to change the state.

## Dependency injection

Use /metro-di-wiring skill.

## VCS

Always `git add` any file you create, as soon as you create it. New files left untracked
are invisible to `git diff` and easy to lose. This is staging only — do not commit unless
asked.
