# core:otp

Holds one-time-password generation: the algorithms, their configuration, the secret that a code
comes from, and the reading of a secret as the user types it. Vetted libraries supply the
cryptographic and encoding primitives; only what no vetted library supplies is written here.

Callers reach generation through one entry point, not through an algorithm directly. The codes are
also available as a flow that emits again each time the code changes.

It also reads account data from the import formats that it supports, such as the `otpauth://` text
of a QR code, or reports that the text is not account data. It writes accounts in the export formats
that it supports.
