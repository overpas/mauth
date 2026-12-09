# Export: one QR code per account

## Goal

Transfer codes move many accounts at once, but only to apps that read the Google Authenticator
transfer format, and only accounts with a 30-second period and 6 or 8 digits. With this feature the
user can also export accounts one by one: mAuth shows the standard QR code of each account, the same
code that a site shows when the user turns on two-factor sign-in, and almost every authenticator app
scans it. Transfer codes stay as they are.

## Users and flows

- Start: on the accounts screen the user taps "More", then "Export accounts".
- Choose the way: on the screen "Export accounts" the user taps "One QR code per account".
- Choose the accounts: the screen "Choose accounts" lists all accounts with a tick box, all ticked.
  The user unticks the accounts that stay out and taps "Show 24 codes".
- Warning: the sheet "Show the secret keys?" shows. The user taps "Show codes".
- Scan: the screen "QR codes" shows code 1 of 24 with the account that it holds. In the other app
  the user adds an account by QR code and scans it, then taps "Next" in mAuth and scans the next
  code.
- Finish: on the last code the user taps "Done". mAuth shows the accounts screen. The accounts stay
  in mAuth.

## Acceptance criteria

1. On the screen "Export accounts" the row "One QR code per account" shows like the row "Transfer
   codes": not dimmed, with the text "Standard QR codes that almost every authenticator app scans.
   One account per code." and a chevron in place of "Coming later". "A file of accounts" stays
   dimmed with "Coming later".
2. A tap on "One QR code per account" opens the screen "Choose accounts" with the back button
   "Back", the title "Choose accounts", the line "24 of 24 accounts ticked", the button "Untick all"
   (or "Tick all") and one row with a tick box for each account, all ticked at the start. Every
   account can be ticked, also time-based accounts with a period other than 30 s and accounts with a
   digit count other than 6 or 8. The part "Cannot be exported" does not show.
3. A tap on a row ticks or unticks it. The line and the button follow the ticks.
4. The button says "Show 1 code" or "Show 24 codes", one code for each ticked account. With no tick
   the button says "Show codes", is disabled, and "Tick at least one account" shows below it.
5. A tap on the button opens the sheet "Show the secret keys?" with the same text and buttons as
   for transfer codes. "Cancel", a tap outside and back close the sheet and keep the ticks.
6. "Show codes" opens the screen "QR codes" with the close button "Close", the title "QR codes",
   the line "Code 1 of 24", a progress line, the QR code, the account of the code and the text "In
   the other app, scan the code to add the account."
7. The progress line is one line that fills from the left in the accent color: on code 3 of 48 it is
   3/48 full. It shows the same for any number of codes. Transfer codes keep one mark per code.
8. The account of the code shows as in the account list: the round initial, the issuer and, below
   it, the name. An account with no issuer shows its name as the title, with no second line.
9. The codes follow the order of the rows on "Choose accounts". "Previous", "Next" and "Done" work
   as for transfer codes: "Previous" is disabled on code 1, "Done" replaces "Next" on the last code,
   and with one code only "Done" shows.
10. "Done", the close button and system back on the screen "QR codes" close the export and show the
    accounts screen. All accounts stay in mAuth. System back on "Choose accounts" returns to "Export
    accounts".
11. Each QR code holds the standard key link of one account,
    `otpauth://totp/<issuer>:<name>?secret=<key>&issuer=<issuer>&algorithm=<algorithm>&digits=<digits>&period=<seconds>`,
    or for a counter-based account `otpauth://hotp/...&counter=<counter>` in place of the period.
12. The QR code scanner of mAuth reads each code and gives the same account with the same issuer,
    name, secret key, type, algorithm, digits and period or counter. This holds also for an issuer
    or a name with a colon, a space or a non-Latin letter, and for an account with no issuer.
13. On Android, a screenshot or a screen recording of the screen "QR codes" shows no code. When
    mAuth goes to the background or to the app switcher, the code hides, and it shows again when
    mAuth comes back.
14. The screens and the sheet follow the light or dark appearance of the system. The QR code is
    always dark on a light ground.

## Scope

- In: the row "One QR code per account" on "Export accounts"; "Choose accounts", the warning sheet
  and the screen "QR codes" for this way; Android, iOS and desktop.
- Out: any change to transfer codes; a file of accounts (stays "Coming later"); a copy or share of
  the link; a device lock check before the codes show; the removal of the exported accounts.

## Edge cases and errors

- The user goes back from "Choose accounts" to "Export accounts" and taps the other way: "Choose
  accounts" starts again with all the accounts of that way ticked.
- An account with no name: the issuer is the title, with no second line.
- An app that ignores the period or the digits in the link makes wrong codes for such an account.
  mAuth cannot see this; the link holds the correct values.
- The user closes "QR codes" before the last code: the export ends. A new export asks again with
  the warning sheet.
- The system stops mAuth in the background while the export is open: the export is lost.

## Security and privacy

- Each code holds the secret key of one account. The keys and the links stay only in memory while
  the export is open. They are never logged, written to a file, kept in the saved state for process
  death or sent over the network.
- The warning sheet shows before each display of the codes.
- The screenshot block on Android and the hidden code in the app switcher apply as for transfer
  codes.

## Assumptions

- The order of the codes is the order of the rows on "Choose accounts".
- Switching the way on "Export accounts" resets the ticks.

## Platforms

Android, iOS and desktop.

## Design

- Decision board: https://claude.ai/artifact/Au96tciTS71keECvRZJ3fF (mockups on the cards "What
  shows under each per-account code" and "The progress line with many codes")
- Export accounts: as in the account export spec, with the row "One QR code per account" active, a
  one-line text and a chevron.
- Choose accounts: the layout of the transfer code way, without the part "Cannot be exported"; the
  button "Show 24 codes".
- Warning sheet: unchanged.
- QR codes: the layout of "Transfer codes" with the title "QR codes"; the progress line is one
  rounded line in the line color that fills in the accent color; under the QR code a raised card
  with the round initial, the issuer and the name; then the help text; at the bottom "Previous" and
  "Next" (or "Done").
