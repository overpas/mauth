# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Desktop (fastest iteration)
./gradlew :desktopApp:hotRun --auto   # hot reload
./gradlew :desktopApp:run             # standard

# Android
./gradlew :androidApp:assembleDebug   # build APK

# iOS — open iosApp/ in Xcode and run from there
```

## Style

### Do

- Be concise
- Write tests first, code second (TDD)

### Don't

- Write any comments in the code
- Use the word "screen" when naming or describing UI. A piece of UI that fills the display on
  a phone is a pane of a larger layout on a tablet, so name it after what it shows — `AddManualUi`,
  `MainMenuTags`, `OtpPage` — never `AddManualScreen`.

## Tests

```bash
./gradlew allTests                           # every module, every runnable target

./gradlew :shared:jvmTest                    # desktop (fastest, no device needed)
./gradlew :shared:testAndroidHostTest        # Android host tests
./gradlew :shared:iosSimulatorArm64Test      # iOS simulator

./gradlew connectedAndroidTest               # UI tests on a running emulator/device
```

Prefer `:shared:jvmTest` for rapid feedback on shared logic changes; run `allTests`
before pushing.

### Where a test goes

Two test directories per module, split by whether the test is dexed onto a device:

- `src/uiTest/` — **Compose UI tests only**, plus their fakes. These run on JVM, iOS, the
  Android host (Robolectric) *and* on a device via `connectedAndroidTest`.
- `src/commonTest/` — everything else. Never dexed, never runs on a device.

Page objects do not live in either: they live in the feature's own `ui-test` module — see below.

End-to-end tests are the exception and live in `androidApp/src/androidTest/` — see below.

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
object for the same UI.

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

    fun clickAddButton() { addButton.click() }
}
```

A page object never builds its own component: `setContent(component)` takes it as a parameter.
A test calls it as `with(MainMenuPage) { setContent(component) }`, which puts both receivers in
scope; an end-to-end test that drives the already-running app calls `MainMenuPage.clickAddButton()`
directly and never calls `setContent`.

`:shared` is the exception — `RootPage` has no end-to-end consumer and stays in `shared/src/uiTest/`.

### The UI test base class

Compose UI tests extend `ComposeUiTestBase` from `:core:ui-test`. Add
`implementation(projects.core.uiTest)` to the module's `commonTest` dependencies and
import `by.overpas.mauth.core.ui.test.ComposeUiTestBase`. Its common supertype
`ComposeUiTestInitSetup` already sets MviKotlin's `isAssertOnMainThreadEnabled` to
`false` and applies the Ultron config via `configureUltron()` — never set that flag or that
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

`androidApp/src/androidTest/` holds tests that drive the whole installed app — real
database, real DI graph, real navigation. **No fakes, no mocks, no seeded data**: a test
starts from what a fresh install starts from. Anything that needs a fake belongs in a
module's `src/uiTest/` instead.

```bash
./gradlew :androidApp:connectedAndroidTest     # all e2e tests
./gradlew :androidApp:connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=by.overpas.mauth.e2e.SomeTest
```

Three things about this source set differ from the per-feature UI tests:

- Isolation comes from Android Test Orchestrator with `clearPackageData`, configured in
  `androidApp/build.gradle.kts`. Each test gets a wiped app and a new process — the
  `AppScope` graph caches its `SqlDriver` for the life of the process, so nothing short of
  a restart gives the next test a clean database.
- A test drives the real `MainActivity` through `runAndroidComposeUiTest<MainActivity>`, so it
  builds the page objects it needs and never calls `setContent` on them.
- Back navigation goes through `SystemNavigation.pressBack(activity)`. `Espresso.pressBack()`
  does not work — the app is opted into predictive back, which swallows injected key events.

The only code that lives here is the tests themselves and `SystemNavigation`. Page objects come
from the features' `ui-test` modules, declared in `androidApp/build.gradle.kts`.

### Test method naming

Use `` `backticked names with spaces` `` freely — except in `src/uiTest/` and
`androidApp/src/androidTest/`, where methods must be camelCase. D8 rejects space characters
in method names below DEX version 040, and those two directories are the only test code
that gets dexed.

### Ultron drives every UI interaction

UI tests and page objects use [Ultron](https://open-tool.github.io/ultron/)
(`libs.ultron.compose`), never the raw Compose test API. A locator is a plain
`SemanticsMatcher` — `hasTestTag(SomeTags.FIELD)` — and every operation hangs straight off it:

```kotlin
private val saveButton = hasTestTag(AddManualTags.SAVE_BUTTON)

fun clickSave() { saveButton.click() }
fun assertSaveButtonIsEnabled() { saveButton.assertIsEnabled() }
fun assertNameEquals(name: String) { nameField.assertTextEquals(name) }
fun assertNameErrorIsNotDisplayed() { nameFieldError.assertDoesNotExist() }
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
`@ExperimentalTestApi`, which installs the test environment Ultron's operations read from. A test
that drives an already-running app builds its own `ComposeUiTest` instead (the e2e test uses
`runAndroidComposeUiTest<MainActivity>`) and must call `initUltron()` from `:core:ui-test` as its
first statement.

### No helper functions in tests

Never define helper functions inside a test class — no builders/factories with default
arguments, no custom `assertX` wrappers, no shared setup functions. Write every value as a
full literal at the point of use, and inline assertion logic into each test body, repeating
it as needed. A test case must be readable top to bottom without jumping to another
function to learn what the data actually is. Verbosity and duplication are the accepted
cost; do not "clean it up" into helpers later.

### Gradle: implementation() by default

Use `implementation()` everywhere. The one exception is `:shared`, whose `iosMain`
exports Decompose and Essenty to the iOS framework — those stay `api()`.

## UI strings

Never hardcode a user-visible string in a composable. Every piece of text the user reads —
button labels, titles, field labels, placeholders, content descriptions, error messages,
window titles — lives in `core/strings/src/commonMain/composeResources/values/strings.xml`
and is read with `stringResource(Res.string.<name>)` from
`by.overpas.mauth.core.strings.Res`.

A module that shows text adds `implementation(projects.core.strings)` to its `commonMain`
dependencies.

### Resource naming

Three underscore-separated parts: **feature** + **UI element** + **text type/purpose**.

```
main_menu_add_button_label
add_manual_additional_properties_title
add_manual_type_hotp_label
user_profile_general_info_title
transactions_header_description
```

Group entries in `strings.xml` by feature under a `<!-- Feature name -->` comment, in the
same order the features appear. `app_name` is the one exception to the naming rule.

Two things are *not* UI strings and must stay hardcoded: test tags and non-textual glyphs
used as icons. Test tags live in a `<Feature>Tags` object — `MainMenuTags`, `AddManualTags`,
`OtpTags`, `RootTags` — in its own file in the same `…ui` package as the UI that applies them,
and stay public so end-to-end tests can address nodes without repeating the literals.

### Reusable components

A component in `:core:design` is feature-agnostic and must not reference `Res.string`. It
takes its text from the caller — as a `String` parameter, or as a `@Composable (T) -> String`
mapper when it renders a collection — and the caller resolves the resource.

## Architecture

This is a **Kotlin Multiplatform** project with **Compose Multiplatform** for shared UI across Android, iOS, and Desktop.

```
shared/          — app shell: App(), root navigation (Decompose), root DI graph
core/            — reusable libraries: arch, db, design, otp, platform, strings, system, ui-test
feature/         — one module per feature (otp, main-menu, add/manual); its UI lives here,
                   alongside a nested ui-test module holding that feature's page objects
androidApp/      — Android entry point (MainActivity → App())
desktopApp/      — Desktop entry point (main → Window → App())
iosApp/          — Xcode project; entry point calls MainViewController()
build-logic/     — convention plugins (kmp-lib.gradle.kts, …)
gradle/libs.versions.toml — single source of truth for all dependency versions
```

Every module splits into `commonMain` plus `androidMain`/`iosMain`/`jvmMain` actuals. The
`App()` composable in `:shared` is the root UI for all three platforms.

### Dependency injection

Metro DI. `AppGraph` in `:shared` is the app-wide `@DependencyGraph(AppScope::class)`; do not
add another AppScope graph in `:shared` or a feature module. `core/` libraries attach their
bindings with `@BindingContainer @ContributesTo(AppScope::class)`, so they need no wiring at
the graph. Each feature and the root have their own scope (`OtpScope`, `MainMenuScope`,
`AddManualScope`, `RootScope`) and receive what they need through an `@Includes` dependencies
interface (`OtpDependencies`, `RootDependencies`, …) — never `GraphExtension`. The one
exception to the single-AppScope rule is `:core:platform`, which declares a per-platform
AppScope graph in each of `androidMain`/`iosMain`/`jvmMain` to build the `PlatformApi` that
`AppGraph.Factory` then takes as `@Includes`.

Root navigators (`RootMainMenuNavigator`, `RootAddManualNavigator`, …) inject
`StackNavigation<Config>` from `RootProviders`, never `RootNavigator` — `RootNavigator`
builds the child stack eagerly, so injecting it closes a cycle across graphs that Metro
cannot see and the app StackOverflows at launch instead of failing to compile.

## Git

Always `git add` any file you create, as soon as you create it. New files left untracked
are invisible to `git diff` and easy to lose. This is staging only — do not commit unless
asked.
