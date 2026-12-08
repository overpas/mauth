# Accounts

## Goal

The user opens mAuth to get a sign-in code. The start screen shows every saved account with its
issuer, its name and its current code, so the user finds the right code at a glance, copies it with
one tap, and manages the account from a menu. The screen replaces the old code list and the old
main menu, and it gets the Flatbird look.

## Users and flows

- See codes: the user opens the app. The "Accounts" screen lists every account: a round initial,
  the issuer, the name and the current code. A time-based account shows a countdown ring with the
  seconds left until the code changes. A counter-based account shows its counter.
- Copy a code: the user taps an account. The app copies its current code. On iOS and desktop a
  short message "<Issuer> code copied" appears at the top. On Android the system shows its own
  confirmation.
- Next code of a counter-based account: the user holds the account, picks "Next code". The counter
  goes up by one, and the new code and counter show.
- Edit an account: the user holds the account, picks "Edit account". The menu closes, and a short
  message says that editing is coming soon.
- Remove an account: the user holds the account, picks "Remove from mAuth". A confirmation sheet
  names the account. "Remove from mAuth" removes it from the list. "Cancel", a tap outside or back
  keeps it.
- Add an account: the user taps "Add account" at the bottom and gets the manual add screen. After
  save, the new account is in the list.
- No accounts: the screen says "No accounts yet" with one line on how to add one, and the
  "Add account" button.

## Acceptance criteria

1. Each account row shows the issuer, the name and the current code. The code is shown in two
   groups of digits, for example "482 913" or "3907 1152".
2. A time-based code changes to the new value when its period ends, without user action.
3. A time-based row shows the seconds left in its period, and the ring drains in step with it.
4. A counter-based row shows "Counter <n>" and no countdown ring.
5. A tap on a row puts the current code on the clipboard. On iOS and desktop a message
   "<Issuer> code copied" shows and goes away by itself. On Android no app message shows.
6. Holding a time-based row opens a menu with "Edit account" and "Remove from mAuth".
7. Holding a counter-based row opens a menu with "Next code", "Edit account" and
   "Remove from mAuth".
8. "Next code" increases the counter of that account by one, the row shows the new code and the new
   counter, and the new counter is still there after an app restart.
9. "Edit account" closes the menu and shows the message "Editing accounts is coming soon".
   Changed by [account editing, criterion 1](../account-editing/business-spec.md).
10. "Remove from mAuth" opens a confirmation sheet with the title "Remove <Issuer> from mAuth?".
    Confirming removes the row. Cancelling keeps it.
11. With no accounts, the screen shows "No accounts yet" and the "Add account" button.
12. "Add account" opens the manual add screen, and back returns to the accounts screen.
    Changed by [QR code scan, criterion 1](../qr-code-account-scanning/business-spec.md) and
    [add account from an image, criterion 2](../add-account-from-image/business-spec.md).
13. The held row stays marked while its menu is open.
14. The accounts screen follows the light or dark appearance of the system.

## Scope

- In: the accounts screen, the account menu, the remove confirmation, tap to copy, the next code
  of counter-based accounts, the edit stub message, the empty state, and the Flatbird look (colors,
  type, shapes, spacing, icons and the components the screen needs) for the accounts screen.
- Out: the redesign of the add screen (it keeps its current light look in both appearances), editing an
  account, search, reorder, export, a manual theme switch, and a clipboard auto-clear.

## Edge cases and errors

- An account without an issuer shows its name as the title, uses the name for the initial and in
  the messages, and has no second line.
- A long issuer or name is cut with an ellipsis on one line.
- A code with an odd number of digits is split with the shorter group first, for example
  "123 4567".
- Accounts with different periods (30 s, 60 s, 90 s) each count down on their own.
- When the user turns on "reduce motion", the ring does not animate; the seconds still update.
- A removed account that was the last one leads to the empty state.
- If saving the next counter fails, the old code and counter stay on screen.

## Security and privacy

- Codes and counters come from the encrypted local store; nothing leaves the device.
- A copied code is marked sensitive on Android 13 and later, so the system preview hides the
  digits. On iOS the copied code stays local and does not go to other devices.
- The secret key never shows on this screen.

## Platforms

Android, iOS and desktop.

## Design

- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, "Accounts list" row)
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)

- Accounts: title "Accounts", hint "Tap an account to copy its code. Hold it for more.", one card
  of rows separated by hairlines. Row: 32 px round initial on a sunken ground, issuer (semibold),
  meta on the right ("Counter 12" for counter-based), name below, code in 28 px bold tabular
  digits. A time-based row has a 40 px rounded-square ring on the right that drains clockwise from
  the top with the seconds left in its center. A bar at the bottom holds the full-width dark
  "Add account" button with a plus icon.
- Account menu: a floating menu anchored to the held row, the row tinted with the soft accent.
  Items with icons: "Next code" (counter-based only), "Edit account", a divider,
  "Remove from mAuth" in the error color.
- Remove confirmation: a bottom sheet over a scrim, with a handle, the title
  "Remove <Issuer> from mAuth?", the text "Codes for <name> will stop appearing here. Your
  <Issuer> account is not changed, so keep another way to sign in while two-factor is on." and
  "This can't be undone.", then two full-width buttons: "Cancel" (outlined) and
  "Remove from mAuth" (error fill).
- Code copied: a pill message at the top with a check icon, "<Issuer> code copied".
- Empty: the title only, a dashed frame with a key icon, "No accounts yet" and "Add one with the
  secret key a site gives you when you turn on two-factor sign-in.", and the "Add account" button.
- Dark: the same screens in the Flatbird "Night" colors.
