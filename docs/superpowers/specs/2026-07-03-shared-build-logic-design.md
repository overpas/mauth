# Shared Gradle Build Logic — Design

**Date:** 2026-07-03
**Status:** Approved

## Goal

Extract the repeated Kotlin Multiplatform Gradle configuration into reusable
convention plugins so future library modules can adopt it with a single line.
Two convention plugins:

- `kmp-lib` — plain KMP library structure.
- `kmp-compose-lib` — KMP library structure + Compose Multiplatform.

**Constraints:**

- Library **dependencies stay in the consuming modules**. Convention plugins
  configure structure only (applied plugins, targets, Android base config), never
  functional library dependencies.
- The leaf app modules — `androidApp`, `desktopApp`, `iosApp` — keep their own
  build files and do **not** use the convention plugins.

## Mechanism: `build-logic` composite build

A standalone included build (not `buildSrc`) so edits to it don't invalidate the
whole project build cache. Uses **precompiled script plugins** (`.gradle.kts`
files) rather than class-based `Plugin<Project>`, because they read like the DSL
already in the module build files and make the migration near copy-paste.

```
build-logic/
  settings.gradle.kts        # repositories + imports ../gradle/libs.versions.toml as `libs`
  build.gradle.kts           # applies `kotlin-dsl`; depends on plugin markers
  src/main/kotlin/
    kmp-lib.gradle.kts         → plugin id "kmp-lib"
    kmp-compose-lib.gradle.kts → plugin id "kmp-compose-lib"
```

### Wiring

- Root `settings.gradle.kts`: add `includeBuild("build-logic")` inside
  `pluginManagement { ... }`.
- `build-logic/settings.gradle.kts`: declare the same plugin/dependency
  repositories as root, and import the version catalog:
  ```kotlin
  dependencyResolutionManagement {
      versionCatalogs {
          create("libs") { from(files("../gradle/libs.versions.toml")) }
      }
  }
  ```
- `build-logic/build.gradle.kts`: apply `kotlin-dsl`; add the Kotlin / AGP /
  Compose Gradle plugins to the classpath as **plugin-marker dependencies** so the
  precompiled scripts can apply them by id. Versions come only from the catalog —
  the scripts never restate a version. Expose the type-safe catalog accessor via
  the standard trick:
  ```kotlin
  dependencies {
      implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
  }
  ```
  Inside a script plugin the catalog is then read with `val libs = the<LibrariesForLibs>()`.

## `kmp-lib` convention plugin

Applies and configures **structure only**:

- Plugins: `org.jetbrains.kotlin.multiplatform`,
  `com.android.kotlin.multiplatform.library`.
- iOS targets: `iosArm64()`, `iosSimulatorArm64()` — **declared only**, no framework
  binary. The iOS app can embed exactly one framework, so building a framework in the
  convention plugin would make every `kmp-lib` module emit a competing framework. The
  framework is instead built solely in `:shared` (see below), which acts as the umbrella
  module the iosApp consumes.
- `jvm()` target.
- Multiplatform-wide `compilerOptions`: `freeCompilerArgs.add("-Xexpect-actual-classes")`
  to suppress the Beta `expect`/`actual` classes warning (KT-61573) across all targets.
- Android block: `compileSdk` / `minSdk` from the catalog, `jvmTarget` from the
  `jdk.version` Gradle property, and `withDeviceTestBuilder { sourceSetTreeName = "test" }`.
- **No** `namespace` (per-module), **no** library dependencies.
- **Not** `withHostTest`: the AGP KMP DSL allows `withHostTest` to be called only
  once, and host-test resource inclusion is coupled with `androidResources.enable`
  (a Compose concern here), so host-test setup lives entirely in `kmp-compose-lib`.
  A plain `kmp-lib` module that wants Android host tests opts in itself.

## `kmp-compose-lib` convention plugin

- Applies `id("kmp-lib")` first (composition, not duplication).
- Adds `org.jetbrains.compose` + `org.jetbrains.kotlin.plugin.compose`.
- Adds the Compose-specific Android resource configuration:
  `androidResources.enable = true` and `withHostTest { isIncludeAndroidResources = true }`
  (this is the sole `withHostTest` call across both plugins).
- Adds the Compose tooling runtime-classpath dependency
  `androidRuntimeClasspath(libs.compose.uiTooling)`. (This is Compose plumbing, not
  a functional library dependency, so it lives here rather than in the module.)

## Resulting `shared/build.gradle.kts`

```kotlin
plugins { id("kmp-compose-lib") }

kotlin {
    // The single iOS framework lives here — :shared is the umbrella module the
    // iosApp consumes (import Shared / embedAndSignAppleFrameworkForXcode).
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    android { namespace = "by.overpas.mauth.shared" }   // module-specific

    sourceSets {
        // all existing dependency blocks stay here, unchanged:
        androidMain.dependencies { ... }
        commonMain.dependencies { ... }
        commonTest.dependencies { ... }
        getByName("androidHostTest").dependencies { ... }
        jvmTest.dependencies { ... }
        getByName("androidDeviceTest").dependencies { ... }
    }
}
```

The `import ... JvmTarget` and the standalone `dependencies { androidRuntimeClasspath(...) }`
block are removed from the module (both now handled by the plugins).

## Leaf apps

`androidApp/build.gradle.kts`, `desktopApp/build.gradle.kts`, and the `iosApp`
Xcode project are left exactly as they are.

## Verification

After the refactor, both must still pass:

- `./gradlew :shared:jvmTest`
- `./gradlew :androidApp:assembleDebug`

A `./gradlew :desktopApp:run` sanity check is optional but nice-to-have.
