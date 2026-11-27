# 0021. Insert-if-new-secret in OtpDb

- Status: accepted
- Date: 2026-10-30
- Feature: add-account-from-image

## Context

- The accounts screen needs the duplicate check and the save that the scan feature does. Source:
  user (criterion 9).
- Shared logic between features belongs to core modules, not to a feature that another feature
  uses. Source: user (architecture reference).
- The manual add stores a known secret again with no message, so stored accounts can already share
  a secret. Source: user (add-account-manually spec Scope).

## Decision

The database gets an insert that stores an account only when no stored account has its secret, in
one statement, and reports whether it stored the account. Each feature maps the result and the
errors to its own UI. The scan handler is left as it is.

## Invariants

- An insert with a new secret stores the account and reports it as new; an insert with a known
  secret stores nothing and reports it as known. Why: the image flow shows the duplicate sheet on a
  known secret. Source: user (criterion 9). Enforced by: `SqliteOtpDbTest` "new secret is inserted
  and reported as new", "known secret is not inserted and reported as known".
- The duplicate check adds no unique index on the secret, no schema change and no migration. Why:
  stored accounts can already share a secret, so a migration to a unique index fails. Source: user
  (this decision). Enforced by: none.
- The manual add and the import keep an insert with no duplicate check. Why: with the check they
  skip a known secret with no message. Source: user (this decision). Enforced by: none.

## Left to code

The name, the signature and the SQL form of the insert, and how the scan handler does its check
until someone moves it to the new insert.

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

- Every fake of the database gets the new insert.
- The scan handler keeps its separate check and insert until someone moves it to the new insert.
