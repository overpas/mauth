# 0039. Lock E2E tests on real prompts

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

E2E tests are mandatory for added UI, and the apps have no test seams (ADR 0016). The Android E2E
script boots its own emulator with the screen lock off, and other E2E tests need it off. An XCUITest runs inside the simulator and cannot send a Face ID
match; a simulator with no Face ID enrollment has no passcode. Desktop has no lock.

## Decision

- Android: each lock test sets a device PIN through the shell of the instrumentation before it
  starts and removes the PIN after it ends, also after a failure. The tests unlock and confirm through the
  real system prompt by typing the PIN. A scenario that turns the lock on ends by turning it off,
  which is itself a protected action. After each lock test, also after a failure, the test turns
  the lock off before it removes the PIN, so the next test starts with the lock off.
- Android: one test runs with no device PIN and covers the screen "App lock" with no screen lock.
- iOS: the tests cover the screen "App lock" with the switch off and active. The simulator always
  has a passcode, so no iOS test covers the state with no screen lock.
- Desktop: the tests check that the "More" menu has no "App lock".
- Compose UI tests cover every prompt result with a fake prompt launcher.

## Alternatives

- A launch flag that confirms every prompt: a test seam in both apps, and the real prompt is never
  tested.
- The iOS script sends the Face ID match from the host while the test waits: timing between two
  processes, so the test is flaky.

## Consequences

- No iOS E2E test covers a successful unlock or the state with no screen lock.
- No E2E test covers a cold start with the lock on, because the test process ends with the app.
  Unit and Compose UI tests cover it.
- When the system ends the test process during a lock test, the PIN and the lock stay on.
- The emulator has a PIN only while a lock test runs; the E2E script does not change.
