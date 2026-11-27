# 0038. Relock from the app lifecycle and the wall clock

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

mAuth locks at each start and after 30 seconds or more in the background (user decision on the
decision board). The monotonic clocks of Android and iOS stop while the device sleeps. Android
recreates the root component on rotation. The platform entry points already give the Essenty app
lifecycle to the work scheduler (ADR 0030).

## Decision

An app-scoped lock state observes the app lifecycle and keeps the time of each stop in memory. At
the next start it locks when 30 seconds or more passed, or when the current time is earlier than the
stop. The current time comes from the time provider of the app graph. The state starts locked when
the flag is on, so the end of the process always locks.

## Alternatives

- The monotonic clock: a device that slept for an hour can count less than 30 seconds and open with
  no prompt.
- The root component lifecycle: a rotation recreates the root component on Android and locks again.

## Consequences

- Sleep counts, and every change of the clock locks sooner, never later.
- Nothing about the lock time is stored, so there is no stored time to change.
- Tests replace the time provider and the lifecycle.
