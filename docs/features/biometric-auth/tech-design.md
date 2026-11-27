# Biometric app lock: technical design

## Context

App lock needs a system prompt on Android and iOS, a lock state that follows the app lifecycle, a
lock screen above root navigation, a screen "App lock" reached from the "More" menu, and a
confirmation before five actions in the accounts and sync features. The camera access is the model
for a system prompt that several features use: a core store that each feature component owns, and
a composable launcher (ADR 0016, ADR 0019).

## Design

- Modules (ADR 0035):
  - `:core:lock`: the enabled flag in the secure storage of the platform (ADR 0037); the app-scoped
    lock state; the platform check whether the device has a screen lock; the composable prompt
    launcher (ADR 0034); and the confirmation store with its handlers, a request key per action,
    and a component that the feature UI renders as the launcher.
  - `:feature:lock` with `tags` and `ui-test`: the screen "App lock" (switch, notice, "Open
    settings") and the lock screen (unlock, no screen lock).
- Lock state (ADR 0038): an app singleton. It reads the flag at start and is locked while the flag
  is on. It observes the app lifecycle that the platform entry points already pass to the work
  scheduler, keeps the time of each stop in memory, and locks at the next start after 30 seconds or
  more, or when the clock went back. A failed read of the flag counts as on. Desktop has no lock
  state that locks.
- Root navigation (ADR 0036): a child slot for the lock beside the stack. The slot follows the lock
  state; the root UI shows the lock child in place of the stack while it is active. The screen "App
  lock" is a new root stack destination that the accounts navigator brings to the front.
- Confirmation: a feature store asks its confirmation instance with a request key before the
  protected action and runs the action when the confirmed label returns the key. With the lock off,
  the request confirms at once with no prompt. A cancel or a failure of the prompt returns nothing,
  so the action does not happen.
  - Accounts: "Export accounts" in the "More" menu and "Remove from mAuth" on the remove sheet.
  - Sync: turning on the switch before the sign-in, and "Delete" on the delete sheet.
  - Lock: turning off the switch "App lock".
- Prompt: Android uses one biometric request with the device credential fallback and the class 2
  strength; iOS evaluates the device owner authentication policy. The launcher gives the store
  confirmed, cancelled or failed. The iOS app declares the Face ID usage description.
- Platforms: the "More" item "App lock" and the lock state exist only where the platform supports
  the lock; desktop shows neither.
- Tests (ADR 0039): handler tests in `:core:lock` and in the features with a fake confirmation;
  Compose UI tests of both screens with a fake prompt launcher; E2E on Android with the real PIN
  prompt and for the state with no screen lock, on iOS and on Android for the screen on a device
  that has a screen lock, on desktop for the absent item.

## Decisions

- [0034. androidx.biometric for the system prompt](../../decisions/0034-androidx-biometric-for-the-system-prompt.md)
- [0035. Lock core and feature modules](../../decisions/0035-lock-core-and-feature-modules.md)
- [0036. The lock as a root child slot](../../decisions/0036-lock-as-a-root-child-slot.md)
- [0037. The lock hides the UI](../../decisions/0037-lock-hides-the-ui.md)
- [0038. Relock from the app lifecycle and the wall clock](../../decisions/0038-relock-from-the-app-lifecycle-and-wall-clock.md)
- [0039. Lock E2E tests on real prompts](../../decisions/0039-lock-e2e-on-real-prompts.md)

## Risks

- The E2E database and secure storage survive between tests: a test rule turns the lock flag off
  and removes the device PIN after each Android lock test, also after a failure. When the flag
  write fails, the rule fails the test, so the next tests do not start on a lock screen that
  cannot unlock.
- androidx.biometric 1.4.0 is a release candidate.
- The rotation of `MainActivity` while the Android prompt shows must keep the result for the store.
