# Coding

## General

- Don't edit the code that doesn't affect the task you are working on.
- Keep visibility of interfaces, classes, functions, properties minimal.
- In error handling, prefer `kotlin.Result` or custom result types (enums, sealed interfaces, sealed
  classes) to throwing exceptions.

## Kotlin

When writing kotlin code use skills:

- /chrisbanes-skills:kotlin-control-flow
- /chrisbanes-skills:kotlin-api-design

When using kotlin concurrency features, coroutines, suspend functions, Flow, use
/chrisbanes-skills:kotlin-concurrency-and-flow skill.

### Naming

- Do not give domain types generic, ambiguous short names: `DriveBackup`, not `Copy`.
- Business code uses no platform terms, such as a launcher or an activity.
- A class or interface name has an optional prefix part and a main part. Each part can have more
  than one word. The main part tells what the type is. The prefix tells its kind or
  characteristic. In `MainDispatcher`, `Dispatcher` is the main part and `Main` is the prefix.

### Concurrency

- Expose a `Flow` only when the business spec needs live updates. Otherwise read on demand.
- Reads and writes of persistent storage run on the IO dispatcher, never on Main. Use Main only for
  UI and for Decompose methods that must run on the main thread.
- Try not to create a `CoroutineScope`. Move scope creation to the most upstream level you can.

### Placement

- Before you add an extension for the standard library or coroutines, look for it in the shared
  Kotlin extensions core module.
- Add an extension only to a receiver that the function is about. `Logger.uploadReport()` is
  wrong, because uploading a report is not the work of a logger. Put the function on the report
  uploader, or call the uploader directly.

## Compose

When writing compose code always use skills:

- /chrisbanes-skills:compose-component-design
- /chrisbanes-skills:compose-state-and-effects

When working on animations in compose use /chrisbanes-skills:compose-animations skill.

When working on compose UI performance use /chrisbanes-skills:compose-performance skill.

When writing or reviewing Jetpack Compose UI for TV, keyboard, desktop, accessibility focus, D-pad
navigation, FocusRequester, focusProperties, key events, or initial focus behavior, use
/chrisbanes-skills:compose-focus-navigation skill.
