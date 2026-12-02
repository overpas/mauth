# Add account manually: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Validation

- Each edit of a field sets the value and the error of that field at once; an edit to correct text
  removes the error. Source: user (criteria 8, 9, 12). Enforced by: `AddManualComponentTest`
  "emptied name shows its error and disables Save", "bad character shows the Base32 error at once
  and disables Save", "name error is cleared when name is changed".
- The error for an incomplete secret key shows only after 1 second with no change of the key. Why
  (inferred): a key is incomplete while the user types it. Source: user (criterion 10). Enforced by:
  `AddManualComponentTest` "incomplete key keeps Save disabled and shows Incomplete after 1
  second", "incomplete key that was completed in time shows no error",
  `CheckSecretLengthHandlerTest` "nothing is dispatched when the secret changed".
- "Save account" is enabled from a check of the values, not from the errors on the screen. Why: the
  incomplete key error shows late and no error shows after a restore, but Save must stay disabled
  in both cases. Source: user (criteria 4, 10, 18). Enforced by: `CheckInputHandlerTest`
  "incomplete secret disables Save without missing input", `AddManualComponentRestoreTest` "Save
  is disabled and the hint shows after process death".
- The save line shows while the name or the secret key is empty or only spaces. Source: user
  (criterion 4, spec edge cases). Enforced by: `CheckInputHandlerTest` "empty input disables Save
  and reports missing input", "blank name reports missing input".
- The secret key is checked and saved without its spaces and in upper case. Source: user (criterion
  13, spec edge cases). Enforced by: `SecretValidatorTest` "spaces and lowercase are valid",
  `OnSaveClickHandlerTest` "lowercase spaced secret is inserted with the decoded key".
- The counter has no error: a cleared counter becomes 0, and an edit to a value above 2147483647 is
  not taken. Source: user (criterion 11). Enforced by: `CounterInputSanitizerTest` "empty input
  gives 0", "number above 2147483647 is discarded".

### Save

- A save writes only valid input. Source: user (criterion 4). Enforced by:
  `OnSaveClickHandlerTest` "nothing is inserted when Save is not enabled".
- A failed write shows the store error banner, scrolls to it on each failed tap, and keeps the user
  on the screen with the input. The banner shows for no other case. Source: user (criteria 12,
  15). Enforced by: `AddManualComponentTest` "save error is shown when the insert fails", "save
  error id grows on a second failed save", "navigator is not invoked when the insert fails", "no
  save error is shown for field errors".
- An empty issuer saves as no issuer. Source: user (spec edge cases). Enforced by:
  `OnSaveClickHandlerTest` "empty issuer is inserted as no issuer".

### Secret key

- The secret key is hidden by default and after a restore. Source: user (criterion 3, security
  section of the spec). Enforced by: `AddManualComponentRestoreTest` "secret is hidden after
  process death", `AddManualUiTest` "testSecretIsUpdatedAndHidden".

### Process death and configuration change

- See ADR 0013 for the input that survives process death and how it is kept.
- A configuration change keeps all input, the secret key too. Source: user (criterion 19).
  Enforced by: none.

### Layout

- With the keyboard open, the "Save account" bar stays above the keyboard. Source: user (spec edge
  cases). Enforced by: none.
- "Save account" when disabled uses the Flatbird disabled look and takes no tap. Source: user
  (design section of the spec). Enforced by: `FlatbirdButtonTest`
  "disabledButtonIsNotEnabledAndDoesNotReportClicks".

## Approach

The screen stays in its feature module and is built from Flatbird components of the design system.
The store of the feature validates while the user types and holds the save state; the component
maps it to the UI state. The saved input follows ADR 0013. Back goes through the store to the
navigator, like on the accounts screen.

## Left to code

The set and the API of the design system components, the fate of the earlier Material-based
components, the mechanism of the delayed key check, the way the UI scrolls once per failed tap,
where the reveal state lives, the names of the navigator methods, and which layer paints the
surface and pads the content for the keyboard.

## Decisions

- [0013. Saved input for process death](../../decisions/0013-saved-input-for-process-death.md)

## Risks

- iOS gives back the saved state only while the app delegate saves and restores the secure
  application state. A manual check on a simulator showed that a scene-based app still does this.
  Source: measured: 2026-10-11. Apple recommends scene activities for scene-based apps, so a later
  iOS can stop it. Source: external: iOS. No E2E test covers the restore.
- The E2E tests that add an account go through the page objects of this screen on each platform,
  so a change of the screen changes them.
