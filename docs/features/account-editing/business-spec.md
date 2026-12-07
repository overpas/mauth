# Account editing

## Goal

The user fixes how a saved account shows in mAuth: a wrong or vague name, a missing issuer, or a
note. "Edit account" in the account menu opens an edit screen in place of the message "Editing
accounts is coming soon", and an edit can never break the codes of the account.

## Users and flows

- Open: on the accounts screen, also in a search result, the user holds an account and picks
  "Edit account". The menu closes and the "Edit account" screen opens with a back arrow, the title,
  the line "Change how this account shows in mAuth. Its codes stay the same." and the fields "Name",
  "Issuer (optional)" and "Note (optional)", filled in with the saved values.
- Change: the user changes one or more fields. A name that is empty or only spaces shows its error
  at once. "Save changes" is enabled only when a value differs from the saved one and the name is
  valid.
- Save: the user taps "Save changes". The app returns to the accounts screen, shows the message
  "Changes saved" at the top, and marks the changed row for a moment. The row shows the new issuer
  and name, and the code does not change. In the rare case that the app cannot store the change, a
  banner "Couldn't save this account" shows at the top and the input stays.
- Leave: the back arrow or the system back returns to the accounts screen with no question, and
  the account stays as it was.
- Come back: the user switches to another app while editing, and the system stops mAuth in the
  background. When the user comes back, the edit screen shows the input again.

## Acceptance criteria

1. Holding an account and picking "Edit account" closes the menu and opens the edit screen. The
   message "Editing accounts is coming soon" no longer shows.
2. The edit screen shows the back arrow, the title "Edit account", the intro line, the fields
   "Name", "Issuer (optional)" and "Note (optional)" with the saved values of the held account, and
   the "Save changes" button at the bottom. An empty issuer or note shows the placeholder.
3. The name and the issuer show the same hints as on the add screen: "The account these codes sign
   in to." and "The site or service. Shown above the name.".
4. The secret key, the type, the algorithm, the digits, the period and the counter do not show and
   do not change.
5. "Save changes" is disabled when the screen opens. It is enabled only when at least one field
   differs from the saved value and the name is not empty. When the user types the saved values
   back, it is disabled again.
6. An edit that leaves the name empty or only spaces shows "Enter a name so you can find this
   account later." under the name at once, and "Save changes" is disabled. Editing the name to a
   valid one removes the error at once.
7. A save returns to the accounts screen. The row of the account shows the new issuer and name and
   the same code, and the message "Changes saved" shows at the top and goes away by itself. The row
   is marked as after an add.
8. A cleared issuer saves as no issuer: the row then shows the name as its title, as for any
   account without an issuer. A cleared note saves as no note.
9. The changes are still there after an app restart.
10. The back arrow and the system back return to the accounts screen without a save and with no
    question. The account keeps its old values.
11. If the store cannot save the change, the banner shows "Couldn't save this account" with
    "Something went wrong. Everything you typed is still here. Try again.", and the user stays on
    the screen. The banner stays until the next tap on "Save changes".
12. After the system stops and restores the app (Android process death, iOS state restoration,
    desktop restart), the edit screen shows the same name, issuer and note as before.
13. After a configuration change (rotation, appearance change) all input stays.
14. The edit screen follows the light or dark appearance of the system.
15. With Google Drive sync on, the next sync takes the change to the other devices.

## Scope

- In: the edit screen with the name, the issuer and the note, its errors, the disabled "Save
  changes" until a change, the save error banner, the "Changes saved" message with the marked row,
  the input restore after process death, and the removal of the "coming soon" message.
- Out: a change of the secret key, the type, the algorithm, the digits, the period or the counter;
  a "Discard changes?" question on back; the note on the accounts screen; edit of several accounts
  at a time; a duplicate name check.

## Edge cases and errors

- A name of only spaces counts as empty.
- The issuer and the note have no checks.
- An account removed on another device by sync while the edit screen is open: "Save changes"
  returns to the accounts screen with no message, and the account stays removed.
- Long text in a field scrolls inside the field; the note shows three lines.
- With the keyboard open, the "Save changes" bar stays above the keyboard.

## Security and privacy

- The edit screen reads and writes only the name, the issuer and the note. The secret key never
  shows and never goes into the saved state for process death.
- The change goes only to the encrypted local store, and with Google Drive sync on, to the user's
  own sync file as every other change does.
- On desktop the saved state for process death goes to a plain, unencrypted file when the window
  closes, as on the add screen. It holds the name, the issuer and the note.

## Assumptions

- The edit screen uses the same look, field hints, error text and banner text as the add screen.
- An issuer or note made of only spaces saves as no issuer or no note, as on the add screen.

## Platforms

Android, iOS and desktop.

## Design

- Decision board: https://claude.ai/artifact/8XVNtBVewHw3RqBf9NqdpB
- Screens: https://claude.ai/artifact/2SFbmR4N4mDdn1AKb5wXQX (mAuth Edit account)
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)

- Edit account: the add screen layout in the Flatbird look: the top bar with the round back button
  and the title "Edit account", the intro line, the "Name", "Issuer (optional)" and "Note
  (optional)" fields with labels and hints, no secret key and no "Additional properties" section,
  and a bottom bar with the full-width dark "Save changes" button.
- Edit account, no change: "Save changes" disabled (45 % opacity).
- Edit account, name cleared: the name field with the error border and the error line; "Save
  changes" disabled.
- Edit account, store error: the error banner at the top, as on the add screen.
- Accounts after save: the pill message "Changes saved" at the top and the changed row marked.
- Dark: the same screens in the Flatbird "Night" colors.
