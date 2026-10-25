# Import accounts from Google Authenticator

## Goal

A user who moves to mAuth has many accounts in Google Authenticator. Today the user must add each
account again, site by site. With this feature the user scans the transfer codes that Google
Authenticator shows, ticks the accounts, and mAuth adds all of them at once.

## Users and flows

- Start: on the accounts screen the user opens the add menu and taps "Import from another app". On
  an empty accounts screen the button "Import from another app" also shows below the text.
- Choose the app: the screen "Import accounts" shows "Google Authenticator" in the list "Import
  from", and the part "Another app" with "Scan QR code" and "Enter manually".
- Steps: a tap on "Google Authenticator" opens the screen "Google Authenticator" with the four steps
  to show the transfer codes and the button "Scan transfer codes".
- Camera access: "Scan transfer codes" asks for the camera as "Scan QR code" does: the sheet "Let
  mAuth use the camera?" the first time, the sheet "Camera access is off" after a denial.
- Scan: the scanner "Scan transfer codes" reads the codes on the other phone. After each code it
  shows how many codes are read, of how many, and how many accounts are found. The user taps
  "Next" in Google Authenticator and scans the next code. The codes can come in any order.
- Review: when all codes are read, the screen "Review import" opens. All new accounts are ticked.
  Accounts that are already in mAuth and accounts that mAuth cannot use show below, with no tick.
- Import: the user taps "Import 22 accounts". mAuth adds the ticked accounts and shows the accounts
  screen with the message "22 accounts imported".
- Stop early: the user closes the scanner when codes are still to scan. A sheet tells which code is
  missing and offers "Scan code 3", "Review the 20 found" and "Cancel import".

## Acceptance criteria

1. On Android and iOS the add menu shows "Import from another app" above "Enter manually" and
   "Scan QR code". A tap opens the screen "Import accounts".
2. On Android and iOS the empty accounts screen shows the button "Import from another app", which
   opens the screen "Import accounts".
3. The screen "Import accounts" has a close button named "Close", the title "Import accounts", the
   text "Bring your accounts from the authenticator app you use now. The other app stays as it
   is.", the item "Google Authenticator" with "Scan its transfer codes. All accounts move at
   once.", the part "Another app" with "Scan QR code" and "Enter manually", and the note "Imports
   happen on this phone. mAuth reads the codes, and keeps no copy of them."
4. "Scan QR code" and "Enter manually" on the screen "Import accounts" do the same as in the add
   menu. The close button and system back return to the accounts screen.
5. A tap on "Google Authenticator" opens the screen "Google Authenticator" with a back button named
   "Back", the heading "Show the transfer codes in Google Authenticator", the four steps of the
   design, the note "Only one phone? The camera cannot see its own screen. Open Google
   Authenticator on one device and mAuth on another." and the button "Scan transfer codes".
6. "Scan transfer codes" shows the camera sheets of "Scan QR code" when camera access is not given,
   with the same texts and buttons. When camera access is on, it opens the scanner at once.
7. The scanner has the close button "Close scanner", the title "Scan transfer codes", the torch
   button "Torch", the frame, the hint "Point the camera at the transfer code in Google
   Authenticator." and, after the first code, a panel "1 of 3 codes read" with "10 accounts so far"
   and the button "Stop scanning".
8. After each new code the scanner shows "Code 1 of 3 read: 10 accounts." with "Now show the next
   code in Google Authenticator." and keeps looking.
9. When the last missing code is read, the scanner closes and the screen "Review import" opens. An
   export with one code goes to the review after that code.
10. A code that is already read is ignored and shows no new message.
11. A code that is not a Google Authenticator transfer code shows "This is not a transfer code."
    with "Scan the code that Google Authenticator shows after Export accounts." in the warning look,
    and the scanner keeps looking.
12. A transfer code from another export than the codes read before shows "This code is from another
    export." with "Scan the codes of one export, or close the scanner to start again." in the
    warning look, and the scanner keeps looking. Nothing of that code is kept.
13. The close button, "Stop scanning" and system back in the scanner with no code read return to the
    screen "Google Authenticator". With codes read and codes missing, they show the sheet "A transfer
    code is not scanned" (or "2 transfer codes are not scanned") with "Google Authenticator made 3
    codes. You scanned 2 of them, with 20 accounts. The accounts on code 3 will not be imported."
    and the buttons "Scan code 3", "Review the 20 found" and "Cancel import".
14. "Scan code 3" closes the sheet and the scanner keeps looking. "Review the 20 found" opens the
    review. "Cancel import" forgets the read codes and returns to the accounts screen.
15. The screen "Review import" has a back button "Back", the title "Review import", the heading
    "24 accounts found in Google Authenticator", the text "Ticked accounts are added to mAuth.
    Nothing changes in Google Authenticator.", the line "22 of 22 new accounts ticked", the button
    "Untick all" (or "Tick all" when not all are ticked) and one row with a tick box for each new
    account, with the initial, the issuer, the name and the type ("TOTP · 30 s", "TOTP · 8 digits",
    "HOTP").
16. A tap on a row ticks or unticks it. The line and the import button follow the ticks.
17. Accounts whose secret key is already in mAuth show in the part "Already in mAuth, skipped" with
    no tick box. Accounts that mAuth cannot use show in the part "Cannot be imported" with "mAuth
    does not support this account." and no tick box.
18. The import button says "Import 1 account" or "Import 22 accounts". With no tick it is disabled
    and "Tick at least one account" shows below it.
19. A tap on the import button adds all ticked accounts with their issuer, name, secret key, type,
    algorithm, digits and counter, closes the import screens and shows the accounts screen with the
    message "22 accounts imported" ("1 account imported" for one).
20. If the accounts cannot be stored, the review shows "Couldn't import the accounts. Try again." in
    the warning look, adds no account, and keeps the ticks.
21. Back from the review returns to the screen "Google Authenticator". The read codes stay while the
    import screens are open; a new "Scan transfer codes" continues the same export.
22. A transfer code is read from its text `otpauth-migration://offline?data=...`. Each account takes
    its secret, name and issuer. A name in the form `Issuer:name` with no issuer gives the issuer
    from the part before `:`. A missing algorithm is SHA-1, missing digits are 6, the period is
    always 30 s, and the counter is used for HOTP.
23. An account with the MD5 algorithm, an unknown type, an unknown digit count, an empty secret, or
    no name and no issuer is an account that mAuth cannot use.
24. Two accounts with the same secret key in one export show once.
25. On desktop, "Import from another app" does not show anywhere.
26. The import screens and sheets follow the light or dark appearance of the system, except the
    scanner, which is always dark.

## Scope

- In: Google Authenticator transfer codes read by the camera on Android and iOS; the screens
  "Import accounts", "Google Authenticator", the transfer code scanner, the missing code sheet, the
  review and the "accounts imported" message; the button on the empty accounts screen.
- Out: screenshots or images of transfer codes ("Choose screenshots"), import on desktop, 2FAS,
  Microsoft Authenticator, an edit of the accounts before the import, and an export from mAuth.

## Edge cases and errors

- The user scans a code from a later export after a cancel: the import starts new with that export.
- A transfer code with no accounts counts as read and adds nothing.
- All accounts are already in mAuth: the review shows only the skipped part, the line "0 of 0 new
  accounts ticked" and the disabled import button.
- The camera cannot start: the scanner shows "The camera can't start. Close other apps that use
  it." in the warning look.
- Camera access is turned off while the scanner is open: the scanner closes and the screen "Google
  Authenticator" shows. The read codes stay.
- The system stops mAuth in the background during an import: the read codes are lost. After a
  restart the user starts the import again.
- When the user turns on "reduce motion", the screens change with no movement.

## Security and privacy

- mAuth reads the camera picture only in memory while the scanner is open. It records, keeps and
  sends no picture.
- The transfer code text and the read secret keys stay only in memory until "Import" or a cancel.
  They are never shown, logged, or written to the saved state for process death.
- The imported secret keys go only to the encrypted local store.
- Google Authenticator is never changed. mAuth does not delete or change accounts there.

## Platforms

Android and iOS. Desktop shows no import.

## Design

- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, rows "Import from another app:
  Google Authenticator" and "Accounts list")
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)

- Add menu (QrFabMenu): the current menu with a third pill "Import from another app" with a
  download icon, on top.
- Empty accounts (ListEmpty): the dashed empty box with, below the text, an outlined 44 px button
  "Import from another app" with a download icon.
- Import accounts (ImportPick): a 64 px top bar with a round close button and the 22 px title; the
  intro text; the heading "Import from" over a raised, bordered card with one 72 px row: a 40 px
  round initial "G", the name, the one-line text and a chevron. Adjusted: no 2FAS and no Microsoft
  rows. Then the heading "Another app", its text "Most apps can show the QR code or the secret key
  of each account. Add them one at a time." and two outlined 48 px buttons side by side; at the
  bottom a sunken note with a lock icon.
- Google Authenticator (ImportGoogleHow): back button and title; a sunken picture of two phones;
  the heading and text; four numbered steps; an info note on the soft info ground; at the bottom a
  dark filled 48 px button "Scan transfer codes" with a QR icon. Adjusted: no "Choose screenshots"
  button, and the note text of criterion 5.
- Scanner (ImportGoogleScanning): the dark scanner of "Scan QR code" with the title "Scan transfer
  codes"; the message strip below the top bar on the soft info ground for a read code; at the
  bottom a panel with a progress line of code marks, "1 of 3 codes read", "10 accounts so far" and
  an outlined "Stop scanning" button.
- Missing code (ImportGoogleMissing): a bottom sheet over the steps screen with the title, the
  text, a progress line, a dark filled "Scan code 3", an outlined "Review the 20 found" and a text
  button "Cancel import".
- Review (ImportReview, ImportReviewNone): back button and title; heading and text; a line with the
  tick count and the "Tick all" / "Untick all" text button; a raised card of rows with a 24 px tick
  box, the round initial, issuer, type and name; the parts "Already in mAuth, skipped" and "Cannot
  be imported" with dimmed rows; at the bottom a dark filled import button, disabled with the hint
  when no row is ticked.
- Import done (ImportDone): the accounts list at rest with the pill message "22 accounts imported"
  and a check icon at the top, as "Account added".
