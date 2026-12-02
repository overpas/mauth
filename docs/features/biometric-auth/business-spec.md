# Biometric app lock

## Goal

Anyone who holds the user's unlocked phone can open mAuth, read all codes, show the secret keys and
remove accounts. With this feature the user turns on "App lock", and mAuth asks for the fingerprint,
the face or the device screen lock when it opens and before each action that shows secret keys or
loses data.

## Users and flows

- Turn on: on the accounts screen the user taps "More", then "App lock". The screen "App lock" tells
  what the lock does. The user turns on the switch "App lock" and confirms with the fingerprint, the
  face or the device screen lock.
- Open mAuth: mAuth starts on the lock screen and shows the system prompt at once. After the user
  confirms, mAuth shows the accounts screen.
- Come back: the user leaves mAuth and comes back. After 30 seconds or more away, mAuth shows the
  lock screen and the prompt; after a shorter time it shows the same screen as before.
- Sensitive action: the user taps "Export accounts", turns on Google Drive sync, confirms the
  removal of an account, deletes the copy from Drive or turns off the lock. The system prompt shows
  first, and the action continues only after the user confirms.
- Turn off: the user turns off the switch "App lock" and confirms with the prompt. mAuth opens with
  no prompt from then on.

## Acceptance criteria

1. On Android and iOS the "More" menu of the accounts screen has "App lock" below "Google Drive
   sync", also with no accounts. On desktop the menu has no "App lock".
2. "App lock" opens the screen "App lock" with a back button named "Back", the title "App lock", the
   text "Ask for your fingerprint, face or screen lock when mAuth opens and before actions that show
   secret keys or remove data." and a raised row "App lock" with a switch that is off.
3. Turning the switch on shows the system prompt. When the user confirms, the switch is on. When
   the user cancels or the prompt fails, the switch stays off and nothing else changes.
4. The system prompt accepts the fingerprint or the face that is set up on the device, and the
   device PIN, pattern or password. A device with only a screen lock can use the lock.
5. On a device with no screen lock, the switch is off and inactive, and the row shows "Set up a
   screen lock on this device to use App lock." with the button "Open settings", which opens the
   security settings of the system.
6. With the lock on, each start of mAuth shows the lock screen with the name "mAuth", the title
   "mAuth is locked", the text "Use your fingerprint, face or screen lock." and the button "Unlock",
   and the system prompt shows at once. The lock screen shows no account, no code and no number of
   accounts.
7. When the user confirms, the lock screen goes and mAuth shows the screen that the user would see
   with no lock. When the user cancels or the prompt fails, the lock screen stays; "Unlock" shows
   the prompt again.
8. When mAuth was in the background for 30 seconds or more, the lock screen and the prompt show on
   return. After a shorter time no prompt shows. After the unlock the user is on the same screen,
   sheet or step as before, with the same data.
9. With the lock on, these actions show the system prompt first and continue only when the user
   confirms:
   - a tap on "Export accounts" in the "More" menu; after the confirmation the export flow runs to
     the end with no further prompt;
   - turning on the switch "Google Drive sync", before the Google sign-in;
   - "Remove from mAuth" on the sheet "Remove <Issuer> from mAuth?";
   - "Delete" on the sheet "Delete the copy from Drive?";
   - turning off the switch "App lock".
10. When the user cancels the prompt of criterion 9, or the prompt fails, the action does not happen
    and the user stays where they were: the menu closes, the switch keeps its position, the sheet
    stays open.
11. With the lock off, no prompt shows anywhere, as before this feature.
12. When the device has no screen lock any more while the lock is on, the lock screen shows "Set up
    a screen lock on this device to open mAuth." and the button "Open settings" in place of
    "Unlock". After the user sets a screen lock again, the lock screen and the prompt work as in
    criteria 6 and 7.
13. The lock screen and the screen "App lock" follow the light or dark appearance of the system.

## Scope

- In: the "App lock" item in the "More" menu; the screen "App lock"; the lock screen at start and
  after 30 seconds away; the prompt before the actions of criterion 9; Android and iOS.
- Out: desktop; a delay that the user picks; a PIN of mAuth's own; a prompt before adding an
  account, copying a code or the next code of a counter account; hiding the accounts screen in the
  app switcher during the 30 seconds.

## Edge cases and errors

- The lock is on and the user removes the screen lock of the device: the switch stays on and is
  inactive, and the row shows the text and the button of criterion 5. The prompt cannot confirm
  until the user sets a screen lock again.
- The system blocks the fingerprint or the face after too many failures: the prompt offers the
  device screen lock.
- The user adds a new fingerprint or face in the system settings: it also opens mAuth.
- The user removes all fingerprints and faces but keeps a screen lock: the prompt asks for the
  screen lock.
- mAuth opens a system screen (the photo picker, the Google sign-in, the camera settings) and the
  user comes back after 30 seconds or more: the lock screen shows, and after the unlock the result
  of the system screen is not lost.
- The user leaves mAuth while the prompt shows: on return the lock screen shows and the prompt shows
  again.
- The system ends mAuth in the background: the next start shows the lock screen.
- The lock is on and a sync runs in the background: the sync works as before.

## Security and privacy

- Before the unlock, mAuth shows no account data: no names, no codes, no secret keys and no count.
- The lock adds no new data outside the device. mAuth keeps only whether the lock is on. The
  fingerprint, the face and the device PIN stay with the system, so mAuth does not see them.
- Anyone who knows the device PIN, pattern or password can open mAuth.

## Assumptions

- The prompt title is "Unlock mAuth" on the lock screen and "Confirm it's you" for the switch and
  the actions of criterion 9.
- On iOS, "Open settings" opens the Settings app, because iOS has no public link to the passcode
  settings.
- Back on the lock screen does nothing.
- While mAuth reads whether the lock is on, it shows an empty screen, not the accounts.
- "Sign in again" of Google Drive sync does not show the prompt, because it signs in the same
  account again.
- A position that a screen does not keep as its data, such as the scroll position, can reset after
  an unlock.

## Platforms

Android and iOS. Desktop does not have the lock.

## Design

- Decision board: https://claude.ai/artifact/Njv2sxFUK3M5ZiuWTErrht (cards "Layout of the lock
  screen" and "Layout of the screen \"App lock\"" have mockups)
- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, row "App lock": LockMore,
  AppLockOff, AppLockOn, AppLockNoScreenLock, LockPrompt, LockScreen, LockNoScreenLock)
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)
- The system prompt is the platform's own UI; the design shows it only as a placeholder.

- Accounts, "More" menu: "App lock" with a lock icon below "Google Drive sync".
- Lock screen: the large title "mAuth" at the top as on the accounts screen; in the middle the lock
  icon, the title "mAuth is locked" and the text in the secondary ink; at the bottom a bottom action
  bar with a divider and the filled button "Unlock".
- Lock screen, no screen lock: the same layout with "Set up a screen lock on this device to open
  mAuth." in place of the text and "Open settings" in place of "Unlock".
- App lock, off: the look of "Google Drive sync": a 64 px top bar with a back arrow and the 22 px
  title "App lock"; the intro text; a raised, bordered card with one 64 px row, "App lock" in the
  strong style and a switch that is off.
- App lock, on: the same with the switch on.
- App lock, no screen lock: the switch is off and inactive; under a divider in the card an
  error-colored line with an alert icon, "Set up a screen lock on this device to use App lock.", and
  the text button "Open settings".
