# 0030. Background work reads its state at the scheduler events

- Status: accepted
- Date: 2026-11-21
- Feature: google-drive-sync

## Context

Sync runs on Android and iOS when the switch turns on, when mAuth goes to the background and once a
day; on desktop when mAuth starts and when the switch turns on. Only the switch changes the state
of sync. Only the sync screen must show the result of a run while it is open, and only the first
run after turn-on can end while the user looks at the screen. No storage is read or written on the
main thread.

## Decision

`:core:work` defines `BackgroundWork` (`id`, `suspend fun isOn(): Boolean`, `suspend fun run():
Result<Unit>`) and `WorkScheduler.start()`. Modules contribute works to the app graph as a set. The
app shell calls `start()` once at launch. Each platform scheduler reads `isOn()` only at its own
events:

- Android: at start and each time the app goes to the background. On: WorkManager keeps a daily run
  with a network constraint, and the background event also runs it once. Off: both are cancelled.
- iOS: at start, at the background event and in each `BGAppRefreshTask`. On: a refresh task is
  submitted, and the background event also runs it. Off: the task request is cancelled.
- Desktop: at start; on runs it once.

The sync work is on while a Google account is signed in. The sync screen runs the first sync after
turn-on itself through `SyncRunner` and then reads the account and the status again. The screen
reads them when it resumes and after each of its own actions. No store exposes a flow.

## Alternatives

- The scheduler collects a `Flow<Boolean>` of each work: every store keeps an in-memory not-loaded
  state to stay off the main thread, only to tell two known readers about changes of one writer.
- The switch tells the scheduler at each change: a cycle between the switch and the sync run.
- The scheduler runs the first sync: the screen must observe the status to show its result.

## Consequences

- No persisted schedule: the stored account is the truth after a restart.
- After turn-off, a daily run that starts before the next background event does nothing.
- A run that ends while the screen is open, other than the first one, shows when the screen
  resumes or opens again.
