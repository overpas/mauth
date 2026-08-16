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

- `src/uiTest/` — **Compose UI tests only**, plus their Page objects and fakes. These run
  on JVM, iOS, the Android host (Robolectric) *and* on a device via `connectedAndroidTest`.
- `src/commonTest/` — everything else. Never dexed, never runs on a device.

Add a file to either directory and it is picked up automatically; no build change is
needed. Platform-specific test code still goes in `src/jvmTest/`, `src/androidHostTest/`,
etc. as usual.

The wiring lives in `build-logic/src/main/kotlin/kmp-lib.gradle.kts`: the Android
device-test compilation is a leaf of the `test` source set tree and always inherits that
tree's root — the `commonTest` source set — so the root is pointed at `src/uiTest/` and
ordinary tests get a `nonDeviceTest` child that only the non-device leaves depend on.

### The UI test base class

Compose UI tests extend `ComposeUiTestBase` from `:core:ui-test`. Add
`implementation(projects.core.uiTest)` to the module's `commonTest` dependencies and
import `by.overpas.mauth.core.ui.test.ComposeUiTestBase`. Its common supertype
`MainThreadAssertionsDisabled` already sets MviKotlin's `isAssertOnMainThreadEnabled` to
`false` — never set that flag again in a test.

`:core:ui-test` is a published module, so its single `androidMain` actual serves both
`androidHostTest` (Robolectric) and `androidDeviceTest` (dexed). That is why the Android
actual carries `@RunWith(AndroidJUnit4::class)`, which delegates to `RobolectricTestRunner`
off-device and `AndroidJUnit4ClassRunner` on-device — do not replace it with either runner
directly. Its `@Config(sdk = [34])` and `@GraphicsMode` come from `libs.robolectric.annotations`
on `androidMain`; that puts ~20 annotation classes into device test APKs but never
Robolectric itself, so on-device delegation is unaffected. `sdk` is pinned below
`compileSdk` because Robolectric cannot boot the current `compileSdk` — raise it only when
Robolectric adds support, and never add `libs.robolectric` proper to `androidMain`.

### Test method naming

Use `` `backticked names with spaces` `` freely — except in `src/uiTest/`, where methods
must be camelCase. D8 rejects space characters in method names below DEX version 040
(`minSdk` 30), and `src/uiTest/` is the only test code that gets dexed.

### Page objects: wait in assertions, never in actions

A page object's action functions — `clickX`, `typeX`, `clearX` — must never call
`waitUntil…`. They perform the interaction and return. Every wait lives in an assertion
function, so a test reads as act-then-await and no synchronisation is hidden inside a click.

Waiting for a node to *appear* is the one exception, and `node(tag)` from `:core:ui-test`
already handles it: it waits for exactly one node with that tag before returning the
interaction. That covers an action's own precondition — the field a screen reveals once a
section expands — without any `waitUntil` in the page object itself. Because `node(tag)`
waits for existence, never use it to assert absence; write those as
`waitUntilDoesNotExist(hasTestTag(...))`.

Assert values the same way — `waitUntilExactlyOneExists(hasTestTag(X) and hasTextExactly(v))`
rather than `assertTextEquals(v)`. Stores update on `Dispatchers.Default`, so a bare
assertion races the state it is checking.

### No helper functions in tests

Never define helper functions inside a test class — no builders/factories with default
arguments, no custom `assertX` wrappers, no shared setup functions. Write every value as a
full literal at the point of use, and inline assertion logic into each test body, repeating
it as needed. A test case must be readable top to bottom without jumping to another
function to learn what the data actually is. Verbosity and duplication are the accepted
cost; do not "clean it up" into helpers later.

### Never use gradle's api()
Only implementation()

## UI strings

Never hardcode a user-visible string in a composable. Every piece of text the user reads —
button labels, titles, field labels, placeholders, content descriptions, error messages,
window titles — lives in `core/strings/src/commonMain/composeResources/values/strings.xml`
and is read with `stringResource(Res.string.<name>)` from
`by.overpas.mauth.core.strings.Res`.

A module that shows text adds `implementation(projects.core.strings)` to its `commonMain`
dependencies.

### Resource naming

Three underscore-separated parts: **screen** + **UI element** + **text type/purpose**.

```
main_menu_add_button_label
add_manual_additional_properties_title
add_manual_type_hotp_label
user_profile_general_info_title
transactions_header_description
```

Group entries in `strings.xml` by screen under a `<!-- Screen name -->` comment, in the
same order the screens appear. `app_name` is the one exception to the naming rule.

Two things are *not* UI strings and must stay hardcoded: test tags (see the `Tags` object
in each screen file) and non-textual glyphs used as icons.

### Reusable components

A component in `:core:design` is screen-agnostic and must not reference `Res.string`. It
takes its text from the caller — as a `String` parameter, or as a `@Composable (T) -> String`
mapper when it renders a collection — and the calling screen resolves the resource.

## Architecture

This is a **Kotlin Multiplatform** project with **Compose Multiplatform** for shared UI across Android, iOS, and Desktop.

```
shared/          — app shell: App(), root navigation (Decompose), root DI graph
core/            — reusable libraries: arch, db, design, otp, platform, strings, system, ui-test
feature/         — one module per screen (otp, main-menu, add/manual); screen UI lives here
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

## Git

Always `git add` any file you create, as soon as you create it. New files left untracked
are invisible to `git diff` and easy to lose. This is staging only — do not commit unless
asked.
