# Accounts: technical design

## Context

The start screen is two feature modules: a code list and a main menu with one add button. Codes
come from the refreshing OTP generator once per period, so the screen cannot show a countdown. The
OTP store has no update operation, so the counter of an HOTP account cannot move. No module has
clipboard access. `:core:design` holds two Material-based fields and one dimension; there is no
design system theme.

## Design

- Modules: a new `:feature:accounts` with `:feature:accounts:tags` (exported to the iOS framework
  through `:shared`, like the other tags modules) and `:feature:accounts:ui-test`. `:feature:otp`
  and `:feature:main-menu` with their nested modules are removed.
- Design system: `:core:design` holds a standalone `FlatbirdTheme`: CompositionLocals for the
  colors (light and dark, from the system appearance), the type scale, the radii and the motion
  tokens; spacing and sizes as `Dimens` properties; the 34 Flatbird icons as vector drawables in
  its compose resources with a public `Res` class; and the components the accounts screen needs.
  The components may use Material primitives inside, with explicit Flatbird colors. The screens
  that are not refactored yet run inside `FlatbirdMaterialTheme`, a Material theme derived from the
  active Flatbird colors and type; `FlatbirdTheme` wraps it at the app root. The font is the platform
  default family with the Flatbird sizes, weights, line heights and tracking. Source of the values:
  `flatbird/tokens.json`, `flatbird/icons.json` and `flatbird/guidelines/` in this folder.
- Data: the refreshing OTP generator emits `GeneratedOtp(code, secondsLeft)`. For TOTP it emits once
  per second, aligned to whole seconds, with `secondsLeft` in `1..period`; for HOTP it emits once
  with `secondsLeft = null`. `OtpDb` gets `update(otpInfo)` over the existing `updateOtpEntry`
  query. No schema change and no migration.
- Clipboard: `SecureClipboard` in `:core:platform` with `copy(text)` and
  `hasSystemConfirmation`. Android marks the clip sensitive and returns `true`; iOS writes a
  local-only pasteboard item and returns `false`; desktop uses the AWT system clipboard and returns
  `false`. Each platform contributes its binding to `AppScope`.
- State: one `AccountsStore`. The action that loads the accounts combines the OTP store flow with
  the generator flows into `AccountItem(id, issuer, name, code, kind)`, where the kind is TOTP
  (seconds left, period seconds) or HOTP (counter). Intents: account click (copy, and a
  "code copied" toast when the platform shows no confirmation), long click (menu), menu dismiss,
  next code (counter + 1 through `OtpDb.update`), edit (close the menu, "coming soon" toast),
  remove (confirmation), remove confirm (delete), remove cancel, add (navigate label). A toast
  carries an id and hides after 2 seconds unless a newer toast replaced it.
- UI: `AccountsUi` follows the design artboards in `flatbird/screens/`. The code shows in two digit
  groups, the shorter group first. The countdown ring smooths between the one-second ticks and does
  not animate when reduce motion is on.
- Navigation: the root `Config.MainMenu` becomes `Config.Accounts` with `Child.Accounts(component)`.
  `RootAccountsNavigator` injects `StackNavigation<Config>`, never the root navigator.
- DI: `AccountsGraph` takes `@Includes AccountsAppDependencies` (store factory, OTP store,
  generator, clipboard, dispatchers) and `@Includes AccountsRootDependencies` (navigator). The app
  graph providers extend the first, the root graph providers the second.
- Insets: the app root no longer pads every child. The accounts screen paints `surface` edge to edge
  and pads its own content; the add screen keeps the safe drawing padding.
- Libraries: none new.

## Decisions

- [0009. Accounts feature replaces the OTP list and the main menu](../../decisions/0009-accounts-feature-replaces-otp-and-main-menu.md)
- [0010. Flatbird as a standalone theme](../../decisions/0010-flatbird-standalone-theme.md)
- [0011. Clipboard as a platform service](../../decisions/0011-clipboard-platform-service.md)

## Risks

- Material `DropdownMenu` and `ModalBottomSheet` limit how far the Flatbird wrappers can style them.
- Every TOTP account dispatches a state change once per second on the main thread.
- The iOS reduce-motion flag needs a platform actual.
- The AWT clipboard is not available in a headless JVM.
