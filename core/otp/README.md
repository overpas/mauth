# core:otp

Holds one-time-password generation: the HOTP and TOTP algorithms, the configuration each needs, the
`Secret` the code is derived from, and Base32 decoding of a secret as a user types it. The HMAC and
Base32 primitives come from vetted libraries; only the RFC 4226 truncation is written here.

Callers reach generation through the single `CommonOtpGenerator` rather than through either
algorithm directly. `RefreshingOtpGenerator`
wraps it as a flow of codes: a TOTP config re-emits on every period boundary, a HOTP config emits once.

`OtpAuthUriParser` reads the `otpauth://` text of a QR code into the fields of an account, or reports that
the text is not an account code. It checks the type, secret, algorithm, digits, period and counter.
