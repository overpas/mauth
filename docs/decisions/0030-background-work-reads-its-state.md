# 0030. The switch schedules background work and the app lifecycle runs it

- Status: accepted
- Date: 2026-11-21
- Feature: google-drive-sync

## Context

- Sync runs on turn-on, when the app goes to the background and once a day; on desktop at start
  and on turn-on. (user)
- Only the switch changes whether sync is on. (user)
- The app lifecycles accept observers only on the main thread. (external: Android, iOS, Compose
  desktop)
- iOS accepts refresh task handlers only before launch ends. (external: BGTaskScheduler)
- iOS runs a daily task only when the system allows. (external)

## Decision

A shared background work contract, scheduled by the switch and run from the app lifecycle, with
one platform scheduler each. The work reads its own enabled state at each start, so no store
exposes a flow.

## Invariants

- No storage access on the main thread; the scheduler goes to main only to observe the lifecycle.
  Why: the main thread is the UI thread on all platforms. Check: coding reference, IO dispatcher
  rule.
- The first sync after turn-on outlives the screen: leaving the screen does not cancel it. Why:
  the user expects "on" to mean "synced", also when the screen closes. (user)
- The schedule is not persisted on its own; it is derived again from the stored state at each
  start. Why: one source of truth, so the schedule cannot disagree with the switch.
- A run that finds no backup after an earlier sync turns sync off with the reason. Why: another
  device deleted the backup on purpose. (user)

## Left to code

The shape of the scheduler contract, the scope owner per platform, the WorkManager and
BGTaskScheduler setup, and how the switch gets the scheduler.

## Alternatives

- A flow of the enabled state per work: each store needs an in-memory not-loaded state to stay off
  the main thread, for two readers of one writer.
- Read the enabled state only at start and at stop: a turn-on waits for the next background event.
- The screen runs the first sync in its own scope: leaving the screen cancels it.
- A one-time WorkManager work for "run now" on Android: it survives the process, but the screen
  cannot wait for its result.

## Consequences

- A run that ends while the screen is open, other than the first one, shows only when the screen
  resumes.
