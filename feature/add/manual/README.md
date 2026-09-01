# feature:add:manual

Takes a one-time-password entry typed in by hand: the name, issuer, secret and note, plus the type,
algorithm, digits, period and counter behind the additional properties, and saves it once every
field is valid.

It holds the component, its store, one handler per user event, and the validators that decide when
the entry can be saved. It writes through `core:db` and leaves through a navigator interface
`:shared` implements.
