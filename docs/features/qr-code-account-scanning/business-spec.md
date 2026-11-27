# Add account by QR code scan

## Goal

When the user turns on two-factor sign-in, the site shows a QR code. The user points the phone
camera at it, and mAuth saves the account at once, with no typing and no typing errors.

## Users and flows

- Open the menu: on the accounts screen the user taps "Add account". A menu opens above the
  button with "Scan QR code" and "Enter manually", and the button turns into a close button.
  A tap on the close button, outside the menu or on system back closes the menu.
- First scan: the user taps "Scan QR code". A sheet "Let mAuth use the camera?" tells why mAuth
  needs the camera. "Use the camera" shows the system prompt; "Not now" closes the sheet.
- Allow: the user allows the camera. The scanner opens: the camera picture, a frame in the middle,
  the hint "Point the camera at the QR code the site shows when you turn on two-factor sign-in.",
  a close button, the title "Scan QR code", a torch button and "Enter manually" at the bottom.
- Scan: the user points the camera at the QR code. mAuth reads it, saves the account, closes the
  scanner and shows the accounts screen scrolled to the new account, which is marked, with the
  message "Account added" at the top.
- Wrong code: the code is not an account code. The scanner shows "This QR code is not for an
  account. Scan the code on the two-factor page of the site." and keeps looking.
- Already added: an account with the same secret key is already in mAuth. The scanner shows
  "GitHub (octocat@example.com) is already in mAuth. Scan another code, or close the scanner." and
  keeps looking. Nothing is saved.
- Deny: the user denies the camera. A sheet "Camera access is off" shows with "Open settings" and
  "Enter manually". Each later tap on "Scan QR code" shows this sheet until camera access is on.
- Other ways out: "Enter manually" in the scanner or in the sheet opens the manual add screen;
  the close button or system back in the scanner returns to the accounts screen.
- Desktop: there is no camera and no scan. "Add account" opens the manual add screen, as before.
  Changed by [add account from an image, criterion 2](../add-account-from-image/business-spec.md).

## Acceptance criteria

1. On Android and iOS, a tap on "Add account" opens a menu with "Scan QR code" and "Enter manually"
   and turns the button into a close button named "Close menu". The scrim of the menu covers the
   whole screen, the top bar and the status bar too. A tap on the close button, outside the menu or
   on system back closes the menu.
2. "Enter manually" in the menu opens the manual add screen.
3. A tap on "Scan QR code" when mAuth has never asked for the camera shows the sheet "Let mAuth use
   the camera?" with the text "mAuth uses the camera only to read the QR code that a site shows
   when you turn on two-factor sign-in. It records nothing and sends nothing." and "Next, your
   phone asks you to allow camera access.", and the buttons "Not now" and "Use the camera".
4. "Not now" closes the sheet and the accounts screen shows.
5. "Use the camera" shows the system prompt. If the user allows, the scanner opens.
6. A tap on "Scan QR code" when camera access is on opens the scanner at once, with no sheet.
7. If the user denies in the system prompt, the sheet "Camera access is off" shows with "mAuth needs
   the camera to read QR codes. Turn on camera access for mAuth in Settings, or type in the account
   details." and the buttons "Enter manually" and "Open settings". Each later tap on "Scan QR code"
   shows this sheet while camera access is off.
8. "Open settings" opens the system settings page of mAuth. "Enter manually" opens the manual add
   screen.
9. The scanner shows the close button named "Close scanner", the title "Scan QR code", the torch
   button named "Torch", the frame, the hint and the "Enter manually" button.
10. The torch button turns the torch on and off and shows when it is on. It does not show on a
    device with no torch.
11. A valid account QR code saves the account with its issuer, name, type, algorithm, digits, and
    period or counter. The scanner closes, the accounts screen scrolls to the new account, marks it
    and shows "Account added", which goes away by itself together with the mark.
12. A code that is not an account code shows "This QR code is not for an account." with "Scan the
    code on the two-factor page of the site." in the warning look, and the scanner keeps looking.
13. A code whose secret key is already in mAuth shows "<Issuer> (<name>) is already in mAuth." with
    "Scan another code, or close the scanner.", saves nothing, and the scanner keeps looking.
    Without an issuer the first part is "<name> is already in mAuth.".
14. A message in the scanner stays until a code with another result is read or the scanner closes.
    The same code read again does not show its message again.
15. "Enter manually" in the scanner opens the manual add screen; back from it returns to the
    accounts screen.
16. The close button and system back in the scanner return to the accounts screen and save nothing.
17. An account code is a text that starts with `otpauth://totp/` or `otpauth://hotp/` and has a
    valid Base32 `secret`. Lowercase letters, spaces and `=` padding in the secret are accepted.
    The issuer comes from the `issuer` value, else from the part of the label before `:`. The name
    is the rest of the label. Missing values take SHA-1, 6 digits, 30 seconds and counter 0.
18. A code with an algorithm other than SHA-1, SHA-256 or SHA-512, digits outside 5 to 9, a period
    outside 1 second to 1 hour, a counter that is not a whole number from 0 to 2147483647, or no
    name and no issuer counts as not an account code.
19. On desktop, "Add account" opens the manual add screen, and no scan option shows anywhere.
    Changed by [add account from an image, criterion 2](../add-account-from-image/business-spec.md).
20. The menu, the sheets and the scanner follow the light or dark appearance of the system, except
    the scanner, which is always dark.

## Scope

- In: the add menu on Android and iOS, the camera rationale and "camera access is off" sheets, the
  scanner with the torch and "Enter manually", the reading of `otpauth://` codes, the duplicate
  check by secret key, the save at once and the "Account added" message with the marked row.
- Out: "Choose QR image", "Import from another app" (Google Authenticator transfer codes
  `otpauth-migration://`, 2FAS, Microsoft), desktop drag and drop, the "Account added" message after
  a manual save, a duplicate check in the manual add screen, and an edit of the scanned values before
  the save.

## Edge cases and errors

- A QR code with more than one account code in view: mAuth uses the first one it reads.
- Google Authenticator transfer codes (`otpauth-migration://`) and all other texts count as not
  an account code.
- The issuer in the `issuer` value wins over the label prefix when both are present and differ.
  The label and the values are URL-decoded and trimmed.
- If the camera cannot start (it is in use by another app or broken), the scanner shows "The camera
  can't start. Close other apps that use it, or enter the account manually." and keeps the
  "Enter manually" button.
- If the account cannot be stored, the scanner shows "Couldn't save this account. Scan the code
  again." in the warning look and keeps looking.
- If camera access is turned off while the scanner is open, the scanner closes and the accounts
  screen shows.
- After the user turns camera access on in Settings and comes back, the next tap on "Scan QR code"
  opens the scanner.
- When the user turns on "reduce motion", the menu fades in and out with no movement.

## Security and privacy

- mAuth reads the camera picture only in memory while the scanner is open. It records, keeps and
  sends no picture.
- The scanned secret key goes only to the encrypted local store. The QR text is never shown, logged
  or written to the saved state for process death.
- Messages never show the secret key.
- The camera permission is asked only after the user taps "Scan QR code" and reads the reason.

## Platforms

Android and iOS. Desktop keeps the current add button behavior.

## Design

- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, "Add account by QR code" row)
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)
- Offline copies: `flatbird/screens/` and `flatbird/guidelines/` (FabMenu, Sheet, ScannerViewfinder,
  Banner, IconButton, Toast, ListItem) in this folder.

- Add menu (QrFabMenu): a scrim over the list; above the add button a column of 48 px pill items,
  right-aligned, 12 px apart, each on the raised ground with a strong border, a float shadow, a
  16 px semibold label and an icon at the end. The add button becomes a round close button with an
  X that turns in. Adjusted: only "Enter manually" (top) and "Scan QR code" (bottom, next to the
  button); "Import from another app" and "Choose QR image" are not in this feature.
- Camera rationale (QrRationale): a bottom sheet with a 24 px top radius, a grab handle, a 32 px
  camera icon, the 22 px semibold title, two body lines in secondary ink, then "Not now" (outlined)
  and "Use the camera" (dark, filled), both full width, 48 px, 12 px apart.
- Camera access is off (QrDenied): the same sheet with the same camera icon, the title, one body line,
  then "Enter manually" (outlined) and "Open settings" (dark, filled).
- Scanner (QrScanning): always the Night colors. The camera picture fills the screen, with the
  scrim outside a 248 px frame with 12 px radius and four 32 px corner marks. A 64 px top bar holds
  the 48 px round close button, the 22 px title "Scan QR code" and the 48 px round torch button with
  a strong border (filled with ink when on). The hint is centered below the frame. "Enter manually"
  is a full-width 48 px outlined button with a key icon at the bottom.
- Scanner, not an account code (QrNotAccount): a full-width strip below the top bar on the soft
  warning ground with a warning icon and the first sentence in bold.
- Scanner, already added (QrDuplicate): the same strip on the soft info ground with an info icon.
- Account added (QrAdded): the list scrolled to the new account, whose row has the soft accent
  ground, and the pill message with a check icon "Account added" at the top, as "code copied".
- Scanner, camera can't start (QrCameraError): the warning strip with "The camera can't start." over
  a dark screen with no camera picture.
- Scanner, couldn't save (QrSaveError): the warning strip with "Couldn't save this account." over the
  camera picture.
- Not in the design, decided here: the torch hides on a device with no torch.
