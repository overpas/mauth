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
```

Prefer `:shared:jvmTest` for rapid feedback on shared logic changes; run `allTests`
before pushing.

### No helper functions in tests

Never define helper functions inside a test class — no builders/factories with default
arguments, no custom `assertX` wrappers, no shared setup functions. Write every value as a
full literal at the point of use, and inline assertion logic into each test body, repeating
it as needed. A test case must be readable top to bottom without jumping to another
function to learn what the data actually is. Verbosity and duplication are the accepted
cost; do not "clean it up" into helpers later.

### Never use gradle's api()
Only implementation()

## Architecture

This is a **Kotlin Multiplatform** project with **Compose Multiplatform** for shared UI across Android, iOS, and Desktop.

```
shared/          — KMP library (all shared logic and UI)
  commonMain/    — platform-agnostic code; all UI lives here
  androidMain/   — Android actuals + Android-specific code
  iosMain/       — iOS actuals
  jvmMain/       — Desktop (JVM) actuals
androidApp/      — Android entry point (MainActivity → App())
desktopApp/      — Desktop entry point (main → Window → App())
iosApp/          — Xcode project; entry point calls MainViewController()
gradle/libs.versions.toml — single source of truth for all dependency versions
```

The `App()` composable in `commonMain` is the root UI for all three platforms.

## Git

Always `git add` any file you create, as soon as you create it. New files left untracked
are invisible to `git diff` and easy to lose. This is staging only — do not commit unless
asked.
