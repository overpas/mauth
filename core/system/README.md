# core:system

Holds the application's reading of the current time, supplied through the graph so that anything
depending on the clock can be given a fixed one in a test.

It is called by `core:otp`, whose TOTP generation is a function of the current time.
