# Add account manually

## Goal

The user turns on two-factor sign-in on a site and types the details that the site shows into
mAuth. The add screen gets the Flatbird look, clear labels and hints, a secret key that the user
can show or hide, and errors that show while the user types and say what to fix, so the user saves
a working account on the first try.

## Users and flows

- Open: on the accounts screen the user taps "Add account". The "Add account" screen opens with a
  back arrow, the title, the line "Type in the details a site shows when you turn on two-factor
  sign-in." and the fields.
- Fill in: the user types the name, the issuer (optional), the secret key and a note (optional).
  The secret key is hidden; the eye button shows or hides it.
- More settings: the user taps "Additional properties". The section opens and shows the type
  (TOTP or HOTP), the algorithm (SHA-1, SHA-256, SHA-512), the digits, and the period (TOTP) or the
  counter (HOTP). The closed section shows a summary, for example "TOTP · SHA-1 · 6 digits · 30 s".
- Check: while the user types, each field shows its error as soon as its text is wrong, and the
  error goes away as soon as the text is correct. "Save account" stays disabled until the name and
  the secret key are filled in and valid.
- Save: the user taps "Save account". The account is saved and the accounts screen shows it. In the
  rare case that the app cannot store it, a banner "Couldn't save this account" shows at the top
  and the input stays.
- Leave: the back arrow or the system back returns to the accounts screen and drops the input.
- Come back: the user switches to another app while typing, and the system stops mAuth in the
  background. When the user comes back, the add screen shows the input again, except the secret
  key, which is empty.

## Acceptance criteria

1. The screen shows the back arrow, the title "Add account", the intro line, the fields "Name",
   "Issuer (optional)", "Secret key", "Note (optional)", the closed "Additional properties" row
   and the "Save account" button at the bottom.
2. Each field shows its placeholder when empty and its hint below: "The account these codes sign in
   to.", "The site or service. Shown above the name.", "The Base32 key shown beside the QR code.".
3. The secret key is hidden by default. The eye button shows it, and a second tap hides it again.
   The button is named "Show secret key" or "Hide secret key" for screen readers.
4. On a fresh, empty form no error shows, "Save account" is disabled, and the line "Add a name and
   a secret key to save." shows above it. The line shows while the name or the secret key is
   empty. "Save account" is enabled only when the name and the secret key are filled in and no
   field has an error.
5. A tap on "Additional properties" opens the section and a second tap closes it. The row shows the
   summary of the current type, algorithm, digits and, for TOTP, the period.
6. Type and algorithm are segmented choices; the selected one is marked. Digits (5 to 9) and period
   (10, 30, 60 or 90 seconds) open a list to pick from. The defaults are TOTP, SHA-1, 6 digits,
   30 seconds and counter 0.
7. HOTP shows the counter field in place of the period, and the type hint changes from
   "Time-based: a new code every period. Most sites use this." to "Counter-based: a new code each
   time you ask for one.".
8. An edit that leaves the name empty or only spaces shows "Enter a name so you can find this
   account later." under the name at once.
9. An edit that leaves the secret key empty shows "Enter the secret key the site shows.". A
   character that is not Base32 shows "This isn't a valid Base32 key. Base32 uses only the letters
   A to Z and the digits 2 to 7." at once.
10. A secret key of only valid characters but of an incomplete length (1, 3 or 6 characters, then
    each 8 more) shows "This key looks incomplete. Check that you typed all of it." after the user
    stops typing for 1 second. A new edit hides this error and starts the 1 second again. Until
    the key is complete, "Save account" stays disabled.
11. The HOTP counter is never empty and never too large: an edit that clears it sets it to 0, and
    the field does not take a digit that would make it larger than 2147483647. The counter has no
    error and does not block the save.
12. Editing a field to correct text removes its error at once. The error banner never shows for
    field errors.
13. The secret key accepts spaces and lowercase letters: "jbsw y3dp ehpk 3pxp" saves the same
    account as "JBSWY3DPEHPK3PXP".
14. A valid save returns to the accounts screen, and the new account shows there with its issuer,
    name and code.
15. If the store cannot save the account, the banner shows "Couldn't save this account" with
    "Something went wrong. Everything you typed is still here. Try again.", the screen scrolls to
    the banner and the user stays on the screen. The banner stays until the next tap on "Save
    account". This is the only case in which the banner shows.
16. The back arrow and the system back return to the accounts screen without a save.
17. The screen follows the light or dark appearance of the system.
18. After the system stops and restores the app (Android process death, iOS state restoration,
    desktop restart), the add screen shows the same name, issuer, note, type, algorithm, digits,
    period, counter and the open or closed section. The secret key is empty, no error or banner
    shows, "Save account" is disabled and the line "Add a name and a secret key to save." shows.
19. After a configuration change (rotation, appearance change) all input stays, the secret key
    too.

## Scope

- In: the Flatbird look of the add screen (light and dark), the header with back, the intro, labels,
  placeholders and hints, the secret reveal button, the additional properties section with its
  summary, segmented type and algorithm choices, digit and period lists, the field errors while
  the user types, the disabled "Save account" with its line, spaces and lowercase in the secret
  key, the save error banner, and the input restore after process death.
- Out: QR code scan, edit of an account, a duplicate account check, a discard confirmation on
  back, new digit or period values, and the note on the accounts screen.

## Edge cases and errors

- A name of only spaces counts as empty.
- A secret key of only spaces counts as empty. Spaces inside the key are ignored for the check and
  for the saved key.
- The counter field takes digits only; other characters, and digits that would make the counter
  larger than 2147483647, are not typed in. A cleared counter shows 0, and a digit typed after
  that 0 replaces it.
- A secret key with a character that is not Base32 shows the Base32 error, also when its length is
  incomplete.
- A paste of a complete key shows no error at any time.
- The issuer and the note have no checks. An empty issuer saves as no issuer.
- With the keyboard open, the "Save account" bar stays above the keyboard.
- Long text in a field scrolls inside the field; the note shows three lines.

## Security and privacy

- The secret key is hidden by default, has no autocorrect or suggestions, and is not stored by the
  keyboard where the platform allows it.
- The account goes only to the encrypted local store; nothing leaves the device.
- Error messages never repeat the secret key.
- The saved state that the system writes for process death holds the name, the issuer, the note
  and the additional properties, but never the secret key.
- On desktop this saved state goes to a plain, unencrypted file when the window closes. The user
  accepted this.

## Platforms

Android, iOS and desktop.

## Design

- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, "Add account manually" row)
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)
- Offline copies: `flatbird/screens/` and `flatbird/guidelines/` in this folder; the tokens are in
  `docs/features/accounts-search/flatbird/tokens.json`.

- Add account, empty: a 64 px top bar with a 48 px round back button (arrow) and the title
  "Add account" (22 px, semibold). The intro line in secondary ink. Fields 20 px apart: a 13 px
  medium label, a 48 px input with a 1 px line border, radius 8 and the raised ground, a 12 px muted
  hint. The secret key input has a 40 px eye button at the end. The note is a 96 px area with three
  lines. "Additional properties" is a row between two hairlines with a 16 px semibold title, the
  summary below in secondary ink and a chevron at the end. A bottom bar with a hairline on top holds
  the full-width 48 px dark "Save account" button.
- Add account, TOTP, open: the section shows "Type" as a two-part segmented choice on the sunken
  ground (selected part: raised ground, strong border, accent text) with its hint, "Algorithm" as a
  three-part segmented choice, then "Digits" and "Period" side by side as 48 px select fields with
  a chevron ("6", "30 seconds").
- Add account, HOTP with errors: a banner at the top on the soft error ground with an alert icon,
  "Couldn't save this account" (17 px semibold) and the body line. A bad field has an error
  border, and the hint is replaced by a 14 px error line with an alert icon. The counter field
  replaces the period. In the app the banner shows only for the store error, with the text of
  AC 15; field errors show without the banner and with "Save account" disabled.
- Add account, dark: the same screen in the Flatbird "Night" colors.
- Add account, empty: the disabled "Save account" (45 % opacity) and the line "Add a name and a
  secret key to save." (14 px, secondary ink, centered) above it in the bottom bar apply as drawn.
- Not in the design, decided here: the banner shows only for the store error; there is no banner
  that counts bad fields; the incomplete key error; the counter has no error.
