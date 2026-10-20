# feature:accounts

The start screen of the app. It lists every stored account with its issuer, name and current code,
counts down the validity of time-based codes, copies a code on tap, and offers a menu on long press:
the next code of a counter-based account, an edit stub and removal after a confirmation. It also
leads to the manual add screen and shows an empty state when there are no accounts.

It holds the component, the store with its handlers and the UI of the screen.

It also owns how a new account starts. On Android and iOS the add button opens a menu with a scan and a
manual choice, a sheet that explains the camera use before the first system prompt, a sheet for
camera access that is off, and the scanner as a child of the screen. The scanned account shows as
marked in the list, with a short message. On desktop the add button leads to the manual screen.
