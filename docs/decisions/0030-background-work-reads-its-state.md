# 0030. The switch schedules background work and the app lifecycle runs it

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

The work module defines a background work (an id, a check whether it is enabled and a run) and a
work scheduler with four calls: start with the Essenty app `Lifecycle`, run a work id now and wait
for its result, schedule a work id periodically and cancel a work id. Modules contribute works
to the app graph as a set.

- The switch schedules the sync work periodically when it turns on and cancels it when it turns
  off. A run that finds no backup turns the switch off with the error as the reason. The switch gets
  the scheduler lazily: a run uses the switch, so switch, scheduler and works make a cycle.
- Each platform entry point creates and owns one coroutine scope and launches the start in it once
  at launch: the process lifecycle on Android, the application lifecycle on iOS and the window
  lifecycle on desktop. On iOS the scope is a Swift type. The schedulers create no scope. The scope
  uses the computation dispatcher of the app graph. A scheduler goes to the main dispatcher only to observe the lifecycle, because
  the app lifecycles accept observers only on the main thread.
- Start reads whether each work is enabled, schedules or cancels it, and then at each stop of the
  lifecycle runs the enabled works once in the background:
  - Android: WorkManager keeps a daily run with a network constraint that first runs one day after
    it is scheduled; the background run is one-time work. Cancel cancels both.
  - iOS: start registers the refresh task handlers before its first suspension, and the entry point
    launches it undispatched from the launch callback, so the handlers are registered on the main
    thread before launch ends. Scheduling requests a refresh task one day later; each refresh
    task requests the next one. The background run uses a background task.
  - Desktop: start runs the enabled works once; scheduling and cancelling do nothing.
- Start also serves the requests to run a work now, on all platforms in the scope of the entry
  point. A caller waits for the result, but a cancelled caller does not cancel the run. On iOS the
  run uses a background task.

The sync work is enabled while a Google account is saved. After turn-on the sync screen asks the
scheduler to run the sync now, waits for the result and then reads the account and the status
again. When the user leaves the screen first, the sync goes on. The screen reads them when it
resumes and after each of its own actions. No store exposes a flow.

## Alternatives

- The scheduler collects a flow of the enabled state of each work: every store keeps an in-memory
  not-loaded state to stay off the main thread, only to tell two known readers about changes of one
  writer.
- The scheduler reads the enabled state only at start and at each stop: the daily run then waits
  for the next background event after a turn-on or a turn-off.
- The sync screen runs the first sync in its own scope: leaving the screen cancels the sync.
- The run now request is a one-time WorkManager work on Android: it survives the end of the
  process, but the screen cannot wait for its result.
- A platform observer per scheduler (process lifecycle, notification center): each scheduler then
  owns a scope, and the three schedulers share no code for the background event.

## Consequences

- No persisted schedule of its own: start schedules or cancels each work again from the stored
  state.
- A run that ends while the screen is open, other than the first one, shows when the screen
  resumes or opens again.
