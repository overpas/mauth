# feature:otp

Shows the current one-time-password code for a stored entry and keeps it refreshed as time passes.

It holds the component, its store and the handler that computes a code, and it takes generation from
`core:otp` and entries from `core:db`. `:shared` places it beside the main menu; it names no other
feature.
