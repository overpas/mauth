# 0030. Background work reacts to the state of the work

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

Sync runs on Android and iOS when the switch turns on, when mAuth goes to the background and once a
day; on desktop when mAuth starts and when the switch turns on. Handlers must not trigger work; the
platform schedulers must.

## Decision

`:core:work` defines `BackgroundWork` (`id`, `isOn: Flow<Boolean>`, `suspend fun run():
Result<Unit>`) and `WorkScheduler.start()`. Modules contribute works to the app graph as a set. The
app shell calls `start()` once at launch. Each platform scheduler collects `isOn` of each work:

- On a change from off to on it runs the work at once, on all platforms.
- Android: while on, WorkManager runs it daily with a network constraint, and
  `ProcessLifecycleOwner` runs it once when the app goes to the background. Off cancels both.
- iOS: while on, a `BGAppRefreshTask` runs it daily, and a background task runs it when the app
  enters the background.
- Desktop: the first value `on` at start runs it.

The sync work is on while a Google account is signed in.

## Alternatives

- `runNow` and `runRegularly` by name: a handler still starts the work.
- Explicit triggers per call: the sync code knows the platform times.
- WorkManager-like requests: a handler still enqueues, and "periodic" differs per platform.

## Consequences

- No persisted schedule: the flow is the truth after a restart.
- The scheduler tells a change to `on` from the first value at start.
