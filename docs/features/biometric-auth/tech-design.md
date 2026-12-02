# Biometric app lock: technical design

## Constraints and invariants

The criteria numbers refer to the business spec. The prompt, the modules, the place of the lock,
what the lock protects, when it locks and the E2E tests are each one decision below, with their own
invariants.

### Where the lock exists

- The "More" item "App lock" and a lock that locks exist only on platforms that have the lock;
  desktop has neither. Source: user (criterion 1, platforms). Enforced by: `AccountsMoreUiTest`
  "appLockItemIsAbsentWhenTheLockIsNotAvailable", `DefaultAppLockTest` "the lock is unlocked on a
  platform with no lock", `MoreMenuHasNoAppLockE2eTest`.

### Screen "App lock"

- The switch changes only after a confirmed prompt, to turn the lock on and to turn it off. A
  cancelled or failed prompt keeps the switch. Source: user (criteria 3, 9). Enforced by:
  `AppLockSettingsUiTest` "confirmedPromptTurnsTheLockOn", "confirmedPromptTurnsTheLockOff",
  "cancelledPromptKeepsTheSwitchOff", "failedPromptKeepsTheSwitchOff".
- A flag that cannot be written keeps the lock as it was. Why (inferred): the switch must show what
  the next start does. Source: user (criterion 3). Enforced by: `OnPromptResultHandlerTest` "a flag
  that cannot be written keeps the lock as it was".
- On a device with no screen lock, the switch is off and inactive, and the notice and "Open
  settings" show. Source: user (criterion 5). Enforced by: `AppLockSettingsUiTest`
  "noScreenLockMakesTheSwitchOffAndInactive", "noScreenLockShowsTheNoticeAndOpenSettings".

### Lock screen

- With a screen lock, the prompt shows at once, and "Unlock" shows it again after a cancel. Source:
  user (criteria 6, 7). Enforced by: `LockScreenUiTest` "promptShowsAtOnceWithTheUnlockTitle",
  "unlockButtonShowsThePromptAgainAfterACancel".
- With no screen lock, the lock screen shows its text and "Open settings" and no prompt. Each
  return to the lock screen checks the screen lock again. Source: user (criterion 12). Enforced by:
  `LockScreenUiTest` "noScreenLockShowsTheNoScreenLockTextAndOpenSettings",
  "noScreenLockShowsNoPrompt", `OnStartHandlerTest` "a start refreshes the screen when the lock is checked".

### Protected actions

- Each action of criterion 9 runs only after the confirmation of its own request, and with the lock
  off it runs as before (ADR 0035). Source: user (criteria 9, 10, 11). Enforced by:
  `DefaultAccountsConfirmationTest`, `DefaultGoogleDriveSyncConfirmationTest`,
  `AppLockSettingsUiTest` "turningOnAsksTheConfirmPrompt".
- Turning on sync asks before the Google sign-in starts. Source: user (criterion 9). Enforced by:
  `OnSwitchClickHandlerTest` "no account asks for the confirmation before the sign in",
  `DefaultGoogleDriveSyncConfirmationTest` "turning on asks for the confirmation before the sign
  in".
- After the confirmation of "Export accounts", the export flow runs to the end with no further
  prompt. Source: user (criterion 9). Enforced by: `DefaultAccountsConfirmationTest` "export opens
  after the confirmation".

## Approach

The lock core module gives the flag, the app lock state, the check for a screen lock, the prompt
launcher and the confirmation store. The lock feature module gives the screen "App lock", a
destination of the main flow stack, and the lock screen, a root child slot beside the main flow
(ADR 0036). The accounts and sync components each own a confirmation instance and ask it before
their protected actions. The platform entry points start the lock state with the app lifecycle.

## Left to code

The module, package and file layout, the request keys, the intents, state and labels of the
stores, the resource names of the strings, the prompt titles and what the root shows while the lock
state is not known yet.

## Assumptions

- The assumptions of the business spec.

## Decisions

- [0034. androidx.biometric for the system prompt](../../decisions/0034-androidx-biometric-for-the-system-prompt.md)
- [0035. Lock core and feature modules](../../decisions/0035-lock-core-and-feature-modules.md)
- [0036. The lock as a root child slot](../../decisions/0036-lock-as-a-root-child-slot.md)
- [0037. The lock hides the UI](../../decisions/0037-lock-hides-the-ui.md)
- [0038. Relock from the app lifecycle and the boot clock](../../decisions/0038-relock-from-the-app-lifecycle-and-boot-clock.md)
- [0039. Lock E2E tests on real prompts](../../decisions/0039-lock-e2e-on-real-prompts.md)

## Risks

- When the system ends the test process during an Android lock test, the cleanup does not run, and
  the lock and the device PIN stay on for the next tests.
- The Android prompt library is a release candidate.
- A rotation while the Android prompt shows is covered only with a fake prompt.
- No test shows that the iOS prompt opens at once when the user returns to the app.
