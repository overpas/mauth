# 0030. The switch schedules background work and the app lifecycle runs it

- Status: accepted
- Date: 2026-11-21
- Feature: google-drive-sync

## Context

- Sync runs on turn-on, when the app goes to the background and once a day; on desktop at start
  and on turn-on. Source: user (criterion 4).
- The app lifecycles accept observers only on the main thread. Source: external: Android, iOS and
  Compose desktop lifecycles.
- iOS accepts refresh task handlers only before launch ends. Source: external: BGTaskScheduler.
- iOS runs a daily task only when the system allows. Source: external: BGTaskScheduler.

## Decision

A shared background work contract, scheduled by the switch and run from the app lifecycle, with
one platform scheduler each. The work reads its own enabled state at each start, so no store
exposes a flow.

## Invariants

- No storage access on the main thread; the scheduler goes to main only to observe the lifecycle.
  Why: the main thread is the UI thread on all platforms. Source: user (coding reference).
  Enforced by: none.
- The first sync after turn-on outlives the screen: leaving the screen does not cancel it.
  Why (inferred): the user expects "on" to mean "synced", also when the screen closes. Source: user
  (criterion 4). Enforced by: `JvmWorkSchedulerTest` "a work run now goes on when its caller is
  cancelled".
- The schedule is not persisted on its own; it is derived again from the stored state at each
  start. Why: one source of truth, so the schedule cannot disagree with the switch. Source: user
  (decision board, work scheduler). Enforced by: none.
- A run that finds no backup after an earlier sync turns sync off with the reason. Why: another
  device deleted the backup on purpose. Source: user (criterion 14). Enforced by: `SyncWorkTest` "a
  backup that is gone after a sync turns sync off", `DefaultSyncSwitchTest` "turn off with a reason
  keeps the reason as the error".

## Left to code

The shape of the scheduler contract, the scope owner per platform, the WorkManager and
BGTaskScheduler setup, and how the switch gets the scheduler.

## Assumptions

- Only the switch changes whether sync is on. No source: the spec, the decision board and the
  history do not say it.

## Alternatives

- A flow of the enabled state per work: each store needs an in-memory not-loaded state to stay off
  the main thread, for two readers of one writer.
- Read the enabled state only at start and at stop: a turn-on waits for the next background event.
- The screen runs the first sync in its own scope: leaving the screen cancels it.
- A one-time WorkManager work for "run now" on Android: it survives the process, but the screen
  cannot wait for its result.
- A platform observer per scheduler (process lifecycle, notification center): each scheduler then
  owns a scope, and the three schedulers share no code for the background event.

## Consequences

- A run that ends while the screen is open, other than the first one, shows only when the screen
  resumes.
