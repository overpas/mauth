# 0038. Relock from the app lifecycle and the boot clock

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

- mAuth locks at each start and after 30 seconds or more in the background. Source: user
  (criteria 6, 8; decision board).
- The uptime clocks of Android and iOS stop while the device sleeps. The boot clocks of both
  platforms keep counting during sleep, and the user cannot set them. Source: external: Android and
  iOS system clocks.
- The user can set the wall clock back. Source: external: Android and iOS system settings.
- Android makes the root component again on a rotation. Source: external: Android configuration
  changes.
- The platform entry points give the app lifecycle to the work scheduler (ADR 0030). Source: user
  (ADR 0030).

## Decision

An app-scoped lock state observes the app lifecycle and keeps a mark of each stop in memory. At the
next start it locks when 30 seconds or more passed since that mark. The time away comes from the boot
clock of the platform, which the lock gets from the app graph. The state starts locked when the flag
is on.

## Invariants

- A return after 30 seconds or more locks, and a return after a shorter time does not. Source: user
  (criterion 8). Enforced by: `DefaultAppLockTest` "a return after 29 seconds keeps the lock open",
  "a return after 30 seconds locks".
- The time away is boot-clock time. Why: the sleep of the device counts, and a person who sets the
  wall clock back must not skip the lock. Source: user (fix of the wall-clock bypass), external:
  Android and iOS system clocks. Enforced by: `DefaultAppLockTest` "a return after five minutes of
  boot time locks".
- Each start of mAuth with the lock on is locked. Why: the end of the process must not skip the
  lock. Source: user (criterion 6, spec edge cases). Enforced by: `DefaultAppLockTest` "the lock is
  locked at start when the flag is on".
- A rotation does not lock. Why: the lock follows the app lifecycle, not the root component. Source:
  user (decision board). Enforced by: none.

## Left to code

How the lock state observes the lifecycle, on which dispatcher, which boot clock each platform reads
and the form of the stop mark.

## Alternatives

- The wall clock, with a lock when the current time is earlier than the stop: a person who sets the
  clock back to less than 30 seconds after the stop opens mAuth with no prompt.
- An uptime clock: a device that slept for an hour can count less than 30 seconds and open with no
  prompt.
- The root component lifecycle: a rotation makes the root component again on Android and locks
  again.

## Consequences

- No lock time is stored, so there is no stored time to change.
- The boot clock starts again at a reboot; the process ends then too, so the next start is locked.
- Tests replace the time source and the lifecycle.
