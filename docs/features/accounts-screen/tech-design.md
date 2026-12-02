# Accounts: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Codes and countdown

- A time-based code reports the whole seconds left in its period, from the period down to 1, and
  the generator makes the new code on the period boundary with the full period left. Each account
  uses its own period. Why (inferred): the ring and the seconds must match the code that a site
  accepts. Source: user (criteria 2, 3, spec edge cases). Enforced by:
  `PeriodicRefreshingOtpGeneratorTest` "a time based code reports the whole seconds left in its
  period", "a time based code is regenerated on a period boundary with the full period left", "the
  period of the config is honoured".
- A counter-based code is made once, with no countdown. Source: user (criterion 4).
  Enforced by: `PeriodicRefreshingOtpGeneratorTest` "a counter based code is generated once
  without a countdown", `AccountsUiTest` "counterBasedRowShowsTheCounter".
- The code shows in two groups of digits, the shorter group first. Source: user (criterion 1,
  spec edge cases). Enforced by: `CodeGroupingTest` "six digits are split into two equal groups",
  "an odd number of digits puts the shorter group first".

### Stored state

- "Next code" saves the counter plus one in the encrypted store, so the counter stays after a
  restart. Source: user (criterion 8). Enforced by: `OnNextCodeClickHandlerTest` "the counter of
  the account goes up by one", `SqliteOtpDbTest` "otp counter updated".
- The rows show what the store holds, never a counter that is not saved. Why: after a failed save
  the old code and counter must stay on screen. Source: user (criterion 8, spec edge cases).
  Enforced by: `LoadAccountsHandlerTest` "items of a new database emission replace the previous
  ones", `OnNextCodeClickHandlerFailureTest` "the menu closes when saving the counter fails".

### Clipboard and messages

- A tap copies the plain code, without the space of the groups. Source: user (criterion 5).
  Enforced by: `OnAccountClickHandlerTest` "the plain code is copied", `AccountsUiTest`
  "clickCopiesThePlainCode".
- The app shows its "code copied" message only when the platform shows no confirmation of its own:
  Android shows one, iOS and desktop show none. Source: user (criterion 5). Enforced by:
  `OnAccountClickHandlerTest` "the copied notification is published when the platform shows no
  confirmation", "no notification is published when the platform shows its own confirmation",
  `AndroidSecureClipboardTest` "systemShowsItsOwnConfirmation", `IosSecureClipboardTest` "the app
  shows its own confirmation", `JvmSecureClipboardTest` "the app shows its own confirmation".
- On Android the copied code is marked sensitive, so the system preview hides the digits. Source:
  user (spec Security and privacy). Enforced by: `AndroidSecureClipboardTest`
  "copiedClipIsMarkedSensitive".
- On iOS the copied code is local only and does not go to other devices. Source: user (spec
  Security and privacy). Enforced by: none.
- The platform decides the clipboard rules and the store decides the message, not the UI. Source:
  user (ADR 0012). Enforced by: `OnAccountClickHandlerTest`.

### Look

- The screen uses the Flatbird design system: its colors, type, shapes, spacing, icons and
  components. The source of the values is the design system artifact of the spec and its copies in
  the `flatbird/` folder of this feature. Source: user (spec Scope and Design). Enforced by: none.
- The screen follows the light or dark appearance of the system. Source: user (criterion 14).
  Enforced by: `FlatbirdThemeTest` "darkThemeProvidesTheNightInkColor",
  "lightThemeProvidesThePaperSurfaceColor". These tests check the two palettes; no test checks the
  link to the system appearance.
- With reduce motion on, the ring does not animate, and the seconds still update. Source: user
  (spec edge cases). Enforced by: none.

### Navigation

- A navigator of the feature sends its commands through the stack navigation of the root, never
  through the root navigator. Why (inferred): the root builds its children while it is built, so
  a child that needs the root navigator makes a cycle that overflows the stack at launch. Source:
  user (architecture reference, section Navigation). Enforced by: `DefaultMainFlowComponentTest`
  "initial child equals accounts", `RootStackRestoreTest` "restored stack keeps Scan on top of
  Accounts".

## Approach

The accounts feature owns the start screen (ADR 0010). The design module holds the Flatbird theme
and components (ADR 0011). The platform module holds the clipboard service (ADR 0012). The OTP
generator gives each code with its seconds left, and the OTP store saves the new counter. The code
of the accounts feature, the design module, the platform module, the OTP modules and the root
shows the current shape.

## Left to code

The module layout and the dependency graphs, the number of stores and their intents and state, the
shape of the generated code, the tick of the generator and its alignment, how the ring smooths
between ticks, how long a message shows, how the screens share the system insets, and the token,
icon and component holders of the design module.

## Assumptions

- The timer of an older message does not hide a newer message. No user text covers two messages in
  a row.

## Decisions

- [0010. Accounts feature replaces the OTP list and the main menu](../../decisions/0010-accounts-feature-replaces-otp-and-main-menu.md)
- [0011. Flatbird as a standalone theme](../../decisions/0011-flatbird-standalone-theme.md)
- [0012. Clipboard as a platform service](../../decisions/0012-clipboard-platform-service.md)

## Risks

- The Material menu and bottom sheet limit how far the Flatbird components can style them.
- Each time-based account changes the state once per second on the main thread.
- The system clipboard of the JVM is not available in a headless JVM.
