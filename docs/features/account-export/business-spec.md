# Account export

## Goal

A user who moves to another authenticator app, or adds a second device, must today add each account
again, site by site. With this feature mAuth shows its accounts as transfer codes, the QR codes of
the Google Authenticator transfer format, and the other app scans them. Transfer codes are the first
way out of mAuth; one QR code per account and a file of accounts come later.

## Users and flows

- Start: on the accounts screen the user taps the "More" button next to the title, then "Export
  accounts" in its menu.
- Choose the way: the screen "Export accounts" lists the ways under "Export as". "Transfer codes"
  opens the next step. "One QR code per account" and "A file of accounts" show dimmed with "Coming
  later" and do nothing.
- Choose the accounts: the screen "Choose accounts" lists all accounts with a tick box, all ticked.
  The user unticks the accounts that stay out and taps "Show 3 codes for 24 accounts".
- Warning: a sheet tells that the codes hold the secret keys. The user taps "Show codes".
- Scan: the screen "Transfer codes" shows code 1 of 3. In the other app the user starts an import
  from Google Authenticator and scans the code, then taps "Next" in mAuth and scans the next code.
- Finish: on the last code the user taps "Done". mAuth shows the accounts screen. The accounts stay
  in mAuth.

## Acceptance criteria

1. On Android, iOS and desktop the accounts screen with at least one account shows a button named
   "More" at the right of the large title, and also in the bar that shows after a scroll. A tap
   opens a menu with "Export accounts". With no accounts the button does not show.
   Changed by [Google Drive sync, criterion 1](../google-drive-sync/business-spec.md).
2. A tap on "Export accounts" closes the menu and opens the screen "Export accounts" with a close button named "Close",
   the title "Export accounts", the text "Move your accounts to another authenticator app. The
   accounts stay in mAuth.", the heading "Export as", and three rows:
   - "Transfer codes" with "QR codes that Google Authenticator and many other apps scan. Many
     accounts move at once." and a chevron;
   - "One QR code per account", dimmed, with "Coming later";
   - "A file of accounts", dimmed, with "Coming later".
   Changed by [Export: one QR code per account, criterion 1](../export-code-by-code/business-spec.md).
3. A tap on "One QR code per account" or "A file of accounts" does nothing. The close button and
   system back return to the accounts screen.
   Changed by [Export: one QR code per account, criterion 2](../export-code-by-code/business-spec.md).
4. A tap on "Transfer codes" opens the screen "Choose accounts" with a back button named "Back", the
   title "Choose accounts", the line "24 of 24 accounts ticked", the button "Untick all" (or "Tick
   all" when not all are ticked), and one row with a tick box for each account that a transfer code
   can hold, with the initial, the issuer, the name and the type ("TOTP · 30 s", "TOTP · 8 digits",
   "HOTP"). All rows are ticked at the start.
5. A tap on a row ticks or unticks it. The line and the button follow the ticks.
6. Accounts that a transfer code cannot hold show in the part "Cannot be exported" with "Transfer
   codes hold only 30-second codes with 6 or 8 digits." and no tick box. These are time-based
   accounts with a period other than 30 s, and accounts with a digit count other than 6 or 8.
7. The button says "Show 1 code for 1 account", "Show 1 code for 10 accounts" or "Show 3 codes for
   24 accounts". One code holds at most 10 accounts. With no tick the button says "Show codes", is
   disabled, and "Tick at least one account" shows below it.
8. A tap on the button opens the sheet "Show the secret keys?" with the text "These codes hold the
   secret keys of 24 accounts. Anyone who scans them can make your sign-in codes. Show them only to
   your own device, where nobody else sees the screen." (the number is the count of ticked accounts,
   "1 account" for one) and the buttons "Show codes" and "Cancel".
   "Cancel", a tap outside and back close the sheet and keep the ticks.
9. "Show codes" opens the screen "Transfer codes" with a close button named "Close", the title
   "Transfer codes", the line "Code 1 of 3", the QR code, the line "10 accounts on this code" and the
   text "In the other app, choose to import from Google Authenticator, then scan each code."
10. The screen has "Previous" and "Next". "Previous" is disabled on code 1. On the last code "Next"
    is replaced by "Done". With one code, only "Done" shows.
11. "Done", the close button and system back on the screen "Transfer codes" close the export and
    show the accounts screen. All accounts stay in mAuth.
12. A QR code holds the text `otpauth-migration://offline?data=...` of the Google Authenticator
    transfer format, with the issuer, the name, the secret key, the type, the algorithm, the digits
    and, for counter-based accounts, the counter of each account. All codes of one export carry the
    same export id, their number and the total count.
13. The import of mAuth reads the codes of an export from mAuth and gives the same accounts with the
    same issuer, name, secret key, type, algorithm, digits and counter.
14. On Android, a screenshot or a screen recording of the screen "Transfer codes" shows no code.
15. When mAuth goes to the background or to the app switcher, the screen "Transfer codes" hides the
    code. When mAuth comes back, the code shows again.
16. The export screens and the sheet follow the light or dark appearance of the system. The QR code
    is always dark on a light ground, so that cameras read it.

## Scope

- In: the "More" button and its menu item "Export accounts" on the accounts screen; the screens "Export accounts", "Choose
  accounts" and "Transfer codes"; the warning sheet; the screenshot block on Android and the hidden
  code in the app switcher on all platforms; Android, iOS and desktop.
- Out: one QR code per account and a file of accounts (shown as "Coming later"); a device lock check
  before the codes show (a later feature); the removal of the exported accounts from mAuth; the
  export of notes and use counts; any change in the other app.

## Edge cases and errors

- An account with no issuer shows its name as the title and uses the name for the initial.
- All accounts are in "Cannot be exported": the line says "0 of 0 accounts ticked", the button is
  disabled, and "Tick at least one account" shows.
- The user scans the codes in another order: the other app reads them in any order, mAuth does not
  care.
- The user closes "Transfer codes" before the last code: the export ends. To show the codes again,
  the user starts a new export, which asks again with the warning sheet.
- The system stops mAuth in the background while the export is open: the export is lost. After a
  restart the user starts it again.
- When the user turns on "reduce motion", the screens change with no movement.

## Security and privacy

- The secret keys of the export stay only in memory while the screen "Transfer codes" is open. They
  are never logged, written to a file, or kept in the saved state for process death.
- mAuth sends nothing over the network. The codes show only on the screen.
- The warning sheet shows before each display of the codes. A device lock check comes in a later
  feature.
- On Android the screen "Transfer codes" blocks screenshots and screen recording. On all platforms
  the code hides in the app switcher. iOS and desktop cannot block a screenshot.
- The other app is never changed by mAuth.

## Platforms

Android, iOS and desktop.

## Design

- Decision board: https://claude.ai/artifact/Qkecu7E8hufYha5vgDyP3X (cards "Where \"Export
  accounts\" sits on the accounts screen" and "What shows under a transfer code" have mockups)
- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, row "Export accounts: transfer
  codes": ExportMore, ExportPick, ExportChoose, ExportChooseNone, ExportWarning, ExportCodes,
  ExportCodesLast, ExportHidden, ExportDark)
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)
- Desktop uses the same layouts in its window. The QR codes in the design are placeholders.

- Accounts (more button): a round "More" button with a three-dot icon at the right of the large
  title "Accounts" and next to the search icon in the scrolled bar. Its floating menu, anchored to
  the button, has one item with an export icon: "Export accounts".
- Export accounts: the look of "Import accounts": a 64 px top bar with a round close button and the
  22 px title; the intro text; the heading "Export as" over a raised, bordered card of 72 px rows,
  each with a 40 px round icon, the name, a one-line text and, for "Transfer codes", a chevron.
  The two later rows are dimmed and show "Coming later" in place of the chevron.
- Choose accounts: the look of "Review import": back button and title; the tick count line with the
  "Tick all" / "Untick all" text button; a raised card of rows with a 24 px tick box, the round
  initial, issuer, type and name; the part "Cannot be exported" with dimmed rows; at the bottom a
  dark filled button "Show 3 codes for 24 accounts", disabled with the hint when no row is ticked.
- Warning sheet: the look of "Remove <Issuer> from mAuth?": a bottom sheet over a scrim, with a
  handle, the title, the text, then a dark filled "Show codes" above an outlined "Cancel".
- Transfer codes: back-less top bar with a round close button and the title; "Code 1 of 3" in the
  label style; a progress line of code marks, the current one in the accent color; the QR code,
  about 240 px, dark on a white rounded square with a quiet zone, in both appearances; "10 accounts
  on this code" in the strong style; the help text; at the bottom an outlined "Previous" and a dark
  filled "Next" (or "Done") side by side.
- Hidden code: in the app switcher, the code area shows the sunken ground with a lock icon.
