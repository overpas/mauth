# Add account from a QR image

## Goal

The user has the QR code of a site as an image: a screenshot, a photo or a saved file. The user
chooses the image in mAuth, and mAuth saves the account at once, with no camera and no typing.

## Users and flows

- Open the menu: on the accounts screen the user taps "Add account". On Android and iOS the menu
  shows, top to bottom, "Import from another app", "Enter manually", "Choose QR image" and
  "Scan QR code". On desktop the button now opens a menu with "Enter manually" and
  "Choose QR image".
- Choose: the user taps "Choose QR image". The system picker opens: the Photo Picker on Android,
  Photos on iOS, the open-file dialog on desktop, filtered to PNG, JPEG and WebP. mAuth asks for no
  permission.
- No image: the user closes the picker with no image. The accounts screen shows as before, with no
  message.
- Read: mAuth reads the image. When this takes more than 300 ms, the message "Reading the image…"
  with a turning ring shows at the top of the accounts screen.
- Good code: the image holds an account QR code. mAuth saves the account, the accounts screen
  scrolls to the new account, marks it and shows "Account added", as after a scan.
- Problem: a sheet shows on the accounts screen for no QR code, a code
  that is not for an account, an account that is already in mAuth, a file that cannot be opened and
  an account that cannot be saved. "Choose another image" opens the picker again; "Cancel" or
  "Done" closes the sheet and shows the accounts screen.

## Acceptance criteria

1. On Android and iOS the add menu shows, top to bottom, "Import from another app",
   "Enter manually", "Choose QR image" and "Scan QR code".
2. On desktop a tap on "Add account" opens a menu with "Enter manually" and "Choose QR image" and
   turns the button into a close button named "Close menu". A click on the close button, outside
   the menu or the Escape key closes the menu. "Enter manually" opens the manual add screen. On
  desktop the Escape key acts as back on all screens.
3. "Choose QR image" closes the menu and opens the system picker for one image: the Photo Picker
   on Android, Photos on iOS, and on desktop the open-file dialog filtered to PNG, JPEG and WebP.
   No permission prompt or sheet shows before it.
4. If the user closes the picker with no image, the accounts screen shows with no message and no
   sheet.
5. While mAuth reads the image for more than 300 ms, the message "Reading the image…" shows at the
   top of the accounts screen. It goes away when the reading ends. A reading that ends sooner shows
   no message.
6. An image with a valid account QR code saves the account with its issuer, name, type, algorithm,
   digits, and period or counter. The accounts screen scrolls to the new account, marks it and shows
   "Account added", which goes away by itself together with the mark.
7. An image with no QR code that mAuth can read shows the sheet "No QR code in this image" with
   "mAuth cannot find a QR code in this image. Choose an image that shows the whole code, sharp and
   not cut off." and the buttons "Cancel" and "Choose another image".
8. An image whose QR codes are not account codes shows the sheet "This QR code is not for an
   account" with "Choose an image of the QR code that the site shows when you turn on two-factor
   sign-in." and the buttons "Cancel" and "Choose another image".
9. An image with an account code whose secret key is already in mAuth saves nothing and shows the
   sheet "<Issuer> is already in mAuth" with "<name> from <Issuer> is already in your accounts.
   mAuth did not add it again." and the buttons "Done" and "Choose another image". Without an issuer
   the title is "<name> is already in mAuth" and the text is "<name> is already in your accounts.
   mAuth did not add it again.".
10. A file that is not an image or cannot be opened shows the sheet "mAuth cannot open this file"
    with "Choose a PNG, JPEG or WebP image." and the buttons "Cancel" and "Choose another image".
11. If the account cannot be stored, the sheet "Couldn't save this account" shows with "Try again,
    or choose another image." and the buttons "Cancel" and "Choose another image".
12. On each sheet "Choose another image" closes the sheet and opens the picker again; "Cancel" and
    "Done" close the sheet and the accounts screen shows. System back and a tap on the scrim close
    the sheet as "Cancel" does.
13. An account code follows the same rules as in the scanner: a text that starts with
    `otpauth://totp/` or `otpauth://hotp/` with a valid secret key and valid values.
14. When the image holds more than one QR code, mAuth uses the first account code that it finds.
15. The menu, the message and the sheets follow the light or dark appearance of the system.

## Scope

- In: "Choose QR image" in the add menu on Android, iOS and desktop; the add menu on desktop; the
  system picker; the "Reading the image…" message; the five problem sheets; the save at once with
  "Account added" and the marked row.
- Out: drag and drop of an image on the desktop window, Google Authenticator transfer codes and other
  imports from images ("Choose screenshots"), "Import from another app" on desktop, more than one
  image at a time, an edit of the values before the save, and a share of an image to mAuth from
  another app.

## Edge cases and errors

- A Google Authenticator transfer code (`otpauth-migration://`) in the image counts as not an
  account code.
- An image with an account code and other QR codes saves the account code.
- An image with two account codes saves only the first one that mAuth finds.
- A very large image is read in a smaller copy in memory, so that mAuth stays responsive.
- On desktop a file with the right extension but no image data shows "mAuth cannot open this file".
- A tap on "Choose QR image" while an image is being read does nothing: the menu does not open
  during the reading.

## Security and privacy

- mAuth reads the image only in memory. It keeps, copies and sends no image and no file path.
- The secret key goes only to the encrypted local store. The QR text is never shown, logged or
  written to the saved state for process death.
- Messages and sheets never show the secret key.
- The pickers give mAuth only the one image the user chooses, so no photo or storage permission is
  necessary.

## Platforms

Android, iOS and desktop.

## Design

- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, rows "Add account from a QR
  image" and "Add account from a QR image, desktop")
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)

- Flow (FileFlow): add menu → system picker → closed with no image: list as before; image picked:
  mAuth reads it → saved with "Account added", or one of the problem sheets. "Choose another image"
  on any sheet goes back to the picker.
- Phone add menu (QrFabMenu): the existing pill menu above the add button; "Choose QR image" is a
  new item above "Scan QR code", with an image icon at the end.
- Reading (FileReading): the accounts list at rest with a pill message at the top, 44 px high, on the
  raised ground with a strong border and a float shadow, a 20 px turning ring and "Reading the
  image…" in 15 px semibold. It shows only when the reading takes more than 300 ms.
- No QR code (FileNoCode): a bottom sheet over the scrim, 24 px top radius, grab handle, a 32 px
  warning icon in the warning color, the 22 px semibold title, the body in secondary ink, then
  "Cancel" (outlined) and "Choose another image" (dark, filled), full width, 48 px, 12 px apart.
- Not an account code (FileNotAccount): the same sheet with the warning icon.
- Already added (FileDuplicate): the same sheet with an info icon in the info color and the buttons
  "Done" (outlined) and "Choose another image" (dark, filled).
- Cannot open the file (FileUnreadable): the same sheet with the warning icon.
- Account added (QrAdded): the list scrolled to the new account, whose row has the soft accent
  ground, and the pill message with a check icon "Account added" at the top.
- Desktop list (DesktopList) and menu (DesktopMenu): the add button opens the same pill menu over a
  scrim; on desktop it has "Enter manually" and "Choose QR image" ("Import from another app" is not
  in this feature).
- Desktop problem (DesktopNoCode): the phone sheet content. Adjusted: a bottom sheet, as the other
  desktop sheets today, not a centred dialog.
- Desktop account added (DesktopAdded): the marked row and the "Account added" pill.
- Not in the design, decided here: the save error sheet "Couldn't save this account" with the
  warning icon, "Cancel" and "Choose another image".
