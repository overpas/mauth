# Add account manually: technical design

## Context

The add screen is one feature module with a store that validates while the user types, keeps Save
disabled until all is valid, and writes to the OTP store without error handling. Its UI is
Material3 with two Material-based wrappers from the design module, and the root wraps it in a
Material surface with safe drawing padding. The store lives in the instance keeper, so it
survives a configuration change but not process death. No feature uses the state keeper yet; the
desktop app never writes its saved state file.

## Design

- Module: no new module. The feature module applies the Kotlin serialization plugin.
- Design system: `:core:design` gets the Flatbird components that the screen needs, from
  `flatbird/guidelines/` and the artboards in `flatbird/screens/`: a top bar with a back button and
  a title, a text field (label, placeholder, hint, error line, trailing slot; kinds secret, number,
  multiline), a segmented control, a select (closed field like the text field, list from the
  Flatbird menu), a disclosure (title, summary, chevron, hairlines) and a callout with the error
  tone (icon, title, body). The two Material-based wrappers stay with their tests, unused.
- Store: Save is always enabled. Field changes set the value and clear the error of that field.
  The save handler checks name, secret key and, for HOTP, counter; with errors it sets them,
  opens the additional properties when the counter has an error, and sets an "invalid fields"
  save failure; with no errors it inserts, and on a store exception it sets a "store error" save
  failure. Each save failure carries an id that grows, so the UI scrolls to the banner once per
  failed tap. The secret key is checked and decoded after removing whitespace and upper-casing.
- Saved input (ADR 0013): `AddManualSavedInput` holds name, issuer, note, the open section, type,
  algorithm, period, counter and digits. The component consumes it from the state keeper, gives it
  to the store factory, and registers a supplier from the store state.
- UI state: the component maps the store state to the UI state, with the count of field errors and
  the banner to show (none, invalid fields with the count, store error). The reveal of the secret
  key is UI-only state.
- Navigation: the back button goes through an intent and a label to the navigator, like the
  accounts screen. The navigator method is renamed from "to main menu" to "back".
- Root: the add screen paints the Flatbird surface edge to edge and pads its own content and the
  keyboard; the root drops the Material surface and the padding for it.
- Desktop: the window close request calls the state saver before the app exits.

## Decisions

- [0013. Saved input for process death](../../decisions/0013-saved-input-for-process-death.md)

## Risks

- iOS state restoration depends on the app delegate saving and restoring the secure application
  state; only unit tests over the state keeper cover the restore, no E2E test.
- The page object and the Swift page object change (type is a segmented choice, Save is never
  disabled); the other E2E tests that add an account depend on them.
