# feature:otp

Shows a code for every stored one-time-password entry and keeps each TOTP code refreshed on its own
period.

It holds the component, its store and the handler that computes the codes, and it takes generation
from `core:otp` and entries from `core:db`. `:shared` places it beside the main menu; it names no other
feature.
