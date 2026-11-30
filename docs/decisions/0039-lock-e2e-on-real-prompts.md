# 0039. Lock E2E tests on real prompts

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

- E2E tests are mandatory for added UI, and the apps have no test seams. Source: user (verification
  levels, ADR 0016).
- The Android E2E emulator runs with no screen lock, and the other E2E tests need it that way. The
  app data stays between E2E tests. Source: user (E2E scripts).
- An XCUITest runs inside the simulator and cannot send a Face ID match, and the simulator has a
  passcode also with no Face ID enrollment. Source: external: XCUITest; measured: 2026-11-27.
- Desktop has no lock. Source: user (platforms).

## Decision

- Android: each lock test sets a device PIN before it starts and passes the real system prompt by
  typing the PIN. After the test, also after a failure, it turns the lock off and then removes the
  PIN.
- Android: one test runs with no device PIN and covers the screen "App lock" with no screen lock.
- iOS: the tests cover the screen "App lock" with the switch off and active.
- Desktop: the tests check that the "More" menu has no "App lock".
- Compose UI tests cover every prompt result with a fake prompt launcher.

## Invariants

- Each Android lock test leaves the device with no PIN and mAuth with the lock off, also after a
  failure. Why: the other E2E tests need a device with no screen lock and mAuth with no lock, and
  the app data stays between tests. Source: user (decision board). Enforced by:
  `DevicePinAndAppLockRule`.
- The Android lock E2E test unlocks and confirms through the real system prompt. Why: a seam that
  confirms every prompt never tests the real prompt. Source: user (decision board).
  Enforced by: `AppLockE2eTest`.
- The state with no screen lock has an Android E2E test, the screen "App lock" has an iOS E2E test,
  and the absent item has a desktop E2E test. Source: user (verification levels). Enforced by:
  `AppLockNeedsScreenLockE2eTest`, `AppLockScreenOpensE2eTest`, `MoreMenuHasNoAppLockE2eTest`.
- Each prompt result, confirmed, cancelled and failed, has a Compose UI test. Source: user
  (criteria 3, 7, 10). Enforced by: `ConfirmationUiTest`, `LockScreenUiTest`,
  `AppLockSettingsUiTest`.

## Left to code

The PIN, how the tests type it, the waits for the prompt and the shell commands.

## Alternatives

- A launch flag that confirms every prompt: a test seam in both apps, and the real prompt is not
  tested.
- The iOS script sends the Face ID match from the host while the test waits: timing between two
  processes, so the test is flaky.
- iOS: the tests cover the screen "App lock" on a simulator with no screen lock: dropped, because
  the simulator always has a passcode.

## Consequences

- No iOS E2E test covers a successful unlock or the state with no screen lock.
- No E2E test covers a cold start with the lock on, because the test process ends with the app.
  Unit and Compose UI tests cover it.
- When the system ends the test process during a lock test, the PIN and the lock stay on.
- Known gap: `DevicePinAndAppLockRule` uses `runTest` as a blocking bridge from the rule to its
  suspending steps, and no check enforces that it stays so.
- The emulator has a PIN only while a lock test runs, so the E2E scripts do not change.
