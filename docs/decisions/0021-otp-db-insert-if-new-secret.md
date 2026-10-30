# 0021. Insert-if-new-secret in OtpDb

- Status: accepted
- Date: 2026-10-30
- Feature: add-account-from-image

## Context

The accounts screen needs the duplicate check and the save that the scan feature does in its
`SaveAccountHandler`. Features must not depend on each other, and shared logic belongs to core
modules.

## Decision

`OtpDb` gets `insertIfNewSecret(info): Boolean`. It checks the secret and inserts the entry in one
transaction and returns `false` when the secret is already stored. Each feature maps the result and
the errors to its own UI. The scan handler is left as it is.

## Alternatives

- A copy of the check and the insert in the accounts feature: no core change, but the same steps in
  two places.
- A core saver class that both features use: one more type for one call.
- The new method, with the scan handler moved to it too: no old form left, but the scan feature and
  its tests change.

## Consequences

- Every `FakeOtpDb` gets the new method.
- The scan handler keeps its two calls until someone moves it to the new method.
