# Google Drive sync

## Goal

Without sync, the accounts of mAuth live only on one device. A lost, broken or new device means that
the user adds each account again, site by site, and an account on a second device must be added
twice. With this feature mAuth keeps a copy of the accounts in the user's own Google Drive and syncs
it between all devices of the user that turn the feature on, as the 2FAS app does.

## Users and flows

- Turn on: on the accounts screen the user taps "More", then "Google Drive sync". The screen
  "Google Drive sync" tells what the feature does. The user turns on the switch "Google Drive
  sync", picks a Google account and allows mAuth to keep its data in Google Drive. mAuth syncs and
  shows the Google account and the time of the last sync under the switch.
- New device: the user installs mAuth, taps "More" on the empty accounts screen, then "Google Drive
  sync", turns it on with the same Google account, and all accounts show on the accounts screen.
- Daily use: the user adds or removes accounts as before. On Android and iOS mAuth syncs in the
  background each time it goes to the background, and about once a day when the system allows. On
  desktop mAuth syncs when it starts. The user never starts a sync. The other devices get the
  change at their next sync.
- Turn off: the user turns off the switch and chooses to keep the copy in Drive, or to delete it
  after a second confirmation.

## Acceptance criteria

1. On Android, iOS and desktop the accounts screen always shows the "More" button, also with no
   accounts. Its menu has "Google Drive sync"; with at least one account it also has "Export
   accounts" above it. This replaces criterion 1 of the account export spec, where "More" shows
   only with accounts.
2. With sync off, the screen "Google Drive sync" has a back button named "Back", the title
   "Google Drive sync", the text "Keep a copy of your accounts in your Google Drive and get them on
   all your devices that turn this on." and a raised row "Google Drive sync" with a switch that is
   off.
3. Turning the switch on opens the Google sign-in of the platform, which asks only for access to
   the data of mAuth in Google Drive. When the user cancels it, does not allow the access or signs
   in without the permission for Google Drive, the switch goes back to off and the row shows "Access
   to Google Drive was not given.". When the sign-in fails for another reason, such as no network,
   the switch goes back to off and the row shows "The sign-in failed. Try again.".
4. Sync runs in the background and shows no progress. On Android and iOS mAuth syncs right after
   the switch is turned on, each time mAuth goes to the background, and about once a day when the
   system allows. On desktop mAuth syncs when it starts and right after the switch is turned on.
   mAuth does not sync after each change of an account and does not sync on a short schedule.
   There is no button to start a sync. After the sign-in the switch is on at once, and the row
   shows, under a divider, the e-mail of the Google account and "Not synced yet".
5. After a successful sync the row shows "Last sync: now" (later "Last sync: 20 seconds ago", "Last
   sync: 5 minutes ago", "Last sync: today at 14:05", "Last sync: 3 Nov at 14:05") in place of "Not
   synced yet". Only a failed sync shows a message (criteria 14-18, 21 and 22).
6. On the first sync, mAuth merges the accounts of the device with the accounts of the copy. Each
   account shows once; two accounts with the same secret key become one. Nothing is removed.
7. An account added on one device shows on another device after the next sync of both devices:
   the first device sends the change when mAuth goes to the background (Android, iOS) or the next
   time mAuth starts (desktop); the second device gets it at its next sync of criterion 4.
8. An account removed on one device is removed on the other devices at their next sync. The sheet
   "Remove <Issuer> from mAuth?" does not change.
9. When a counter-based account gives its next code on two devices, the higher counter is kept on
   all devices after sync. When the same account changes on two devices, the later change is kept.
10. The copy holds the issuer, the name, the secret key, the type, the algorithm, the digits, the
    period, the counter and the note of each account. Use counts stay on each device.
11. Turning the switch off opens the sheet "Turn off Google Drive sync?" with "This device stops
    syncing. Its accounts stay on it.", the filled main button "Keep the copy in Drive", the red
    button "Delete the copy from Drive" and "Cancel". "Cancel", a tap outside and back close the
    sheet and leave the switch on.
12. "Keep the copy in Drive" turns sync off on this device; the copy stays in Drive and the accounts
    stay on the device. To turn sync off never removes the access of mAuth to Google Drive, so the
    other devices go on syncing.
13. "Delete the copy from Drive" opens the sheet "Delete the copy from Drive?" with "Your other
    devices stop syncing. Accounts stay on all devices. You can't undo this.", the red button
    "Delete" and "Cancel". "Delete" removes the copy from Drive and turns sync off on this device.
    "Cancel" closes the sheet and changes nothing. When the deletion fails, sync stays on, the sheet
    stays open and shows "The copy was not deleted. Try again.", and its buttons are active again.
    The error goes away when the user taps "Delete" again or closes the sheet.
14. A device that synced before and finds no copy in Drive turns sync off and shows "The copy in
    Google Drive was deleted. Google Drive sync is off on this device."
15. With no network, the accounts screen works as before; the row under the switch shows "Last sync
    failed: no connection." and "Last good sync: today at 14:05". The change goes up at the next
    sync.
16. When mAuth loses access to Google Drive (access removed in the Google account, password
    change), the row shows "mAuth can't reach your Google Drive. Sign in again." with the button
    "Sign in again", which runs the sign-in of criterion 3 with the same account. After it the time
    of the last sync stays, and criterion 14 applies when the copy is gone. When that
    sign-in fails, the switch stays on and the row also shows the message of criterion 3, until the
    next sign-in, a sync with no lost access or the end of sync.
17. When Google Drive is full, the row shows "Your Google Drive is full. Free some space to keep
    syncing."
18. When the copy was made by a newer version of mAuth, or has an account of a type or with an
    algorithm that this mAuth does not know, sync stops, the device and the copy stay as they are,
    and the row shows "The copy in Google Drive is from a newer mAuth. Update mAuth to sync."
19. A failed sync never removes, changes or adds an account on the device.
20. The screens and sheets follow the light or dark appearance of the system.
21. When a sync fails for a reason that criteria 14-18 and 22 do not name, such as a server error,
    an answer that mAuth cannot read or changes that go on during the whole sync, the row shows
    "Last sync failed. mAuth tries again at the next sync." and, after an earlier sync, "Last good
    sync: today at 14:05".
22. When the copy is damaged, such as a file that is not a copy of mAuth or an account with a secret
    key that mAuth cannot read, sync stops, the device and the copy stay as they are, and the row
    shows "The copy in Google Drive is damaged. Delete it to sync again.". The user deletes the copy
    as in criterion 13 and turns sync on again.

## Scope

- In: the "Google Drive sync" item in the "More" menu, and the "More" button with no accounts; the
  screen "Google Drive sync"; Google sign-in; sync of accounts, removals and counters between
  devices; the two turn-off sheets; Android, iOS and desktop.
- Out: a backup password and any change of it (a later feature); a local backup file; other clouds
  (iCloud, Dropbox, WebDAV); more than one Google account per device; a list of the copy's
  accounts before the merge.

## Edge cases and errors

- The same account is added on two devices before they sync: after sync it shows once.
- An account removed on one device and given a next code on another before sync: the later change
  wins.
- The user turns sync on, on a device with no accounts, and no copy exists: mAuth makes an empty
  copy and shows "On".
- The user turns sync off and on again with another Google account: the device merges with the copy
  of that account; the copy of the first account stays as it is.
- The user turns sync off and on again with the same Google account: the next sync is a first sync
  (criterion 6), and mAuth makes a new copy when there is none.
- The user removes the access of mAuth in the Google account settings: criterion 16.
- Another device deletes the copy during a sync: criterion 14 when mAuth finds no copy to download.
  The user deletes a copy that is already gone: the same as criterion 13.
- The copy has a damaged account: criterion 22. mAuth never removes an account from the copy because
  it cannot read it.
- The user closes the browser of the sign-in on desktop: mAuth cannot see this. After five minutes
  the sign-in ends as not allowed (criterion 3).
- The app closes during a sync: the next sync starts again; no account is lost or doubled.
- Two devices sync at the same time: neither change is lost; the slower device reads the copy again
  and merges.
- The copy or the accounts of the device change in all three tries of a sync: criterion 21. The sync
  counts as failed, and the next sync tries again. When this is the first sync of the device, the
  next sync is still its first sync (criterion 6).
- The user's Google account has two-step sign-in: the platform sign-in handles it.

## Security and privacy

- The copy holds the secret keys of all accounts in a hidden mAuth folder of the user's Google
  Drive. The user cannot see it in the Drive app, other apps cannot read it, and mAuth asks only for
  access to that folder. The copy has no password, and in this feature no screen warns about
  it.
- This is the first feature in which mAuth uses the network. It contacts only Google sign-in and
  Google Drive, only after the user turns sync on, and always over an encrypted connection.
- The sign-in tokens are kept in the secure storage of the platform, never in the accounts database
  or in logs. The secret keys are never logged.
- Turning off with "Delete the copy from Drive" removes all data of mAuth from Google Drive.

## Platforms

Android, iOS and desktop. Accounts sync between any of them.

## Design

- Decision board: https://claude.ai/artifact/AMb8vXcBJDRNA8WxHnHV32
- UI decision board of the first attempt: https://claude.ai/artifact/2QDQFCAVZAaG6sSMeEkMCB (cards
  "Layout of the \"Google Drive sync\" screen" and "How the empty accounts screen opens Google Drive
  sync" have mockups)
- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, row "Google Drive sync":
  SyncMoreEmpty, SyncMore, SyncOff, SyncOn, SyncError, SyncTurnOff, SyncDelete)
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)
- Desktop uses the same layouts in its window.

- Accounts, "More" menu: the round "More" button shows at the right of the large title also with no
  accounts. Its floating menu has "Export accounts" (only with accounts) and "Google Drive sync"
  with a cloud-upload icon.
- Google Drive sync, off: the look of "Export accounts" with a back arrow in place of the close
  button: a 64 px top bar with the 22 px title; the intro text; a raised, bordered card with one
  64 px row, "Google Drive sync" in the strong style and a switch at the right. The switch is off:
  sunken track with a strong outline and a small thumb.
- Off with a notice: under a divider in the card, an error-colored line with an alert icon:
  "Access to Google Drive was not given.", "The sign-in failed. Try again." or "The copy in Google
  Drive was deleted. Google Drive sync is off on this device."
- On: the switch is on (ink track, inverse thumb); under a divider the e-mail, "Not synced yet"
  before the first sync or "Last sync: now" in the secondary ink. No button
  starts a sync, and no state shows a sync in progress.
- Sync failed: the e-mail, an error-colored line with an alert icon (the message of criteria 15-18,
  21 and 22), "Last good sync: today at 14:05" for "no connection" and for criterion 21, and the
  text button "Sign in again" only for "no access". After a failed "Sign in again", the message of
  criterion 3 is an error-colored line with an alert icon above the message of criterion 16.
- Turn-off sheet: the look of "Remove <Issuer> from mAuth?": a bottom sheet over a scrim with a
  handle, the title "Turn off Google Drive sync?", the text, then a dark filled "Keep the copy in
  Drive", an outlined red "Delete the copy from Drive" with a trash icon, and a text "Cancel".
- Delete sheet: the title "Delete the copy from Drive?", the text and "You can't undo this.", then
  an outlined "Cancel" above a red filled "Delete". After a failed deletion, an error-colored line
  with an alert icon is under the text.
