# 0013. Saved input for process death

- Status: accepted
- Date: 2026-10-11
- Feature: add-account-manually

## Context

- After the system stops and restores the app, the add screen shows its input again, except the
  secret key, and no error or banner. Source: user (criterion 18).
- The saved state holds no secret key. Source: user (security section of the spec).
- Desktop restores the input after a restart, and the user accepts that this state goes to a
  plain, unencrypted file when the window closes. Source: user (criterion 18, security section of
  the spec).
- The instance keeper keeps a store across a configuration change but not across process death;
  only the state keeper survives process death. Source: external: Decompose and Essenty.

## Decision

A feature keeps input for process death in a separate serializable type that holds only the kept
fields. The component reads it from the state keeper, gives it to the store as the initial state,
and registers a supplier that maps the current store state to it. The desktop app writes its saved
state when the window closes, so the navigation stack and the saved input come back after a
restart.

## Invariants

- The saved input holds the name, the issuer, the note, the open or closed section, the type, the
  algorithm, the digits, the period and the counter. Why: these come back after process death.
  Source: user (criterion 18). Enforced by: `AddManualComponentRestoreTest` "input except the
  secret is restored after process death".
- The saved input never holds the secret key. Why: the saved state is not encrypted on desktop and
  is outside the encrypted store on all platforms. Source: user (security section of the spec).
  Enforced by: `AddManualSavedInputTest` "serialized input does not hold the secret".
- Validation errors, the save failure and the reveal of the secret key are not part of the saved
  input. Why: after a restore the form shows no error or banner, and the secret key is empty and
  hidden. Source: user (criterion 18, security section of the spec). Enforced by:
  `AddManualComponentRestoreTest` "errors and the save error are not restored after process
  death", "secret is hidden after process death".
- The saved input is a type of its own, not the store state. Why: the saved state is a storage
  format; when the store state is the format, one field that a change forgets to exclude writes
  the secret key to disk. Source: user (this decision). Enforced by: none.
- After a restore, "Save account" is disabled and the save line shows. Why: the secret key is
  empty, so the input is not valid. Source: user (criterion 18). Enforced by:
  `AddManualComponentRestoreTest` "Save is disabled and the hint shows after process death".
- The navigation stack comes back from the saved state. Why: without it the restored app does not
  open the add screen. Source: user (criterion 18). Enforced by:
  `RootStackRestoreTest` "restored stack keeps Scan on top of Accounts".
- The desktop app writes its saved state before it exits on a window close. Why: desktop has no
  system saved-state storage, so without the write nothing comes back after a restart. Source: user
  (criterion 18, security section of the spec). Enforced by: none.
- A failed write of the saved state does not stop the exit of the desktop app. Why: the user must
  always be able to close the window. Source: user (issue 23). Enforced by: `FileStateSaverTest`
  "a failed write is returned and not thrown".

## Left to code

The name of the saved input type, its serialization setup in the build, the key
under which it is registered, and how each app gives the root its state keeper.

## Alternatives

- A serializable store state with transient fields: one missing annotation writes the secret key
  to disk, and the store state becomes a storage format.
- No desktop save: the user wants desktop to restore the input after a restart.

## Consequences

- On desktop the name, the issuer, the note and the additional properties of an unsaved account,
  and the navigation stack, go unencrypted to a saved state file in the data folder of the app.
- Android and iOS keep the saved state in the saved-state storage of the system.
- The next feature that keeps input for process death follows the same shape.
