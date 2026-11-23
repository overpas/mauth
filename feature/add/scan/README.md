# feature:add:scan

Adds an account from a QR code that the live camera reads, saves it at once and reports its id. It
refuses text that is not account data and an account whose secret is already stored. Every failure
shows a notice and keeps the scanner looking.

It leaves through a navigator interface. It decides nothing about camera access: the scanner closes
itself when it finds the access lost.
