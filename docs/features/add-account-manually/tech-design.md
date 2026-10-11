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
- Store: field changes set the value and the error of that field at once, as before the feature.
  The secret key error for an incomplete length comes from a forwarded action that waits 1 second
  and drops itself when the key changed meanwhile. The counter has no error: the field turns an
  empty input into 0 and drops digits above the allowed range. The store state holds a "save
  enabled" flag that each change sets from the validator over the values, not from the shown
  errors. The save handler inserts only valid input; on a store exception it sets a "store error"
  save failure with an id that grows, so the UI scrolls to the banner once per failed tap. The
  secret key is checked and decoded after removing whitespace and upper-casing.
- Saved input (ADR 0013): `AddManualSavedInput` holds name, issuer, note, the open section, type,
  algorithm, period, counter and digits. The component consumes it from the state keeper, gives it
  to the store factory, and registers a supplier from the store state.
- UI state: the component maps the store state to the UI state, with the save enabled flag, the
  save hint flag (name or secret key empty) and the banner to show (none or store error). The
  reveal of the secret key is UI-only state.
- Design system: the Flatbird button gets a disabled state at the Flatbird disabled opacity.
- Navigation: the back button goes through an intent and a label to the navigator, like the
  accounts screen. The navigator method is renamed from "to main menu" to "back".
- Root: the add screen paints the Flatbird surface edge to edge and pads its own content and the
  keyboard; the root drops the Material surface and the padding for it.
- Desktop: the window close request calls the state saver before the app exits.

## Decisions

- [0013. Saved input for process death](../../decisions/0013-saved-input-for-process-death.md)

## Risks

- iOS state restoration depends on the app delegate saving and restoring the secure application
  state. A manual check on an iOS 26.5 simulator confirmed that the scene-based SwiftUI app still
  calls both methods and restores the input; Apple recommends scene activities for scene-based
  apps, so a future iOS can stop calling them. No E2E test covers the restore.
- The page object and the Swift page object change (type is a segmented choice, Save is disabled
  until the input is valid); the other E2E tests that add an account depend on them.
