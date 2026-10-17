# feature:add:scan

Adds an account from a QR code: it shows the live camera picture, reads the `otpauth://` text that
the first good code holds, checks that no stored account has the same secret key, saves the account
at once and reports its id. A code that is not an account code, a duplicate, a camera that cannot
start and a failed save show a notice and keep the scanner looking.

It holds the component, its store, one handler per user event, and the scanner UI. It leaves through
a navigator interface that the parent screen implements. It decides nothing about the camera access:
the parent screen opens the scanner only when the access is on, and the scanner closes itself when it
finds the access lost.
