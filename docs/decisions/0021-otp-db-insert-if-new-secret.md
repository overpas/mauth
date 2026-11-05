# 0021. Insert-if-new-secret in OtpDb

- Status: accepted
- Date: 2026-10-30
- Feature: add-account-from-image

## Context

The accounts screen needs the duplicate check and the save that the scan feature does in its
`SaveAccountHandler`. Features must not depend on each other, and shared logic belongs to core
modules.

## Decision

`OtpDb` gets `insertIfNewSecret(info): Boolean`. One `INSERT ... SELECT ... WHERE NOT EXISTS`
statement inserts the entry only when no entry has its secret, and the method returns `false` when
no row is inserted. Each feature maps the result and
the errors to its own UI. The scan handler is left as it is.

## Alternatives

- A copy of the check and the insert in the accounts feature: no core change, but the same steps in
  two places.
- A core saver class that both features use: one more type for one call.
- A count query and an insert in one transaction: two queries for one save.
- The check in the existing insert query: the manual add and the import would skip a known secret
  with no message.
- A unique index on the secret with `INSERT OR IGNORE`: a schema change, and the migration fails
  when stored entries already share a secret.
- The new method, with the scan handler moved to it too: no old form left, but the scan feature and
  its tests change.

## Consequences

- Every `FakeOtpDb` gets the new method.
- The scan handler keeps its two calls until someone moves it to the new method.
