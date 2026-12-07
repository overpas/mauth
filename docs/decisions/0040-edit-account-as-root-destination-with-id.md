# 0040. Edit account as a root destination with the account id

- Status: accepted
- Date: 2026-12-07
- Feature: account-editing

## Context

- The edit screen changes the name, the issuer and the note of one saved account, and it must
  show the same account after process death. Source: user (account-editing spec, criteria 2
  and 12).
- A feature does not depend on another feature. Source: user (architecture reference).
- Each other full screen of the main flow is its own feature module and one destination of the
  main flow stack (ADR 0017, ADR 0023). Source: user (ADR 0017, ADR 0023).
- No main flow destination had an argument: the child builders did not get the config. Source:
  code (main flow child factory, 2026-12-07).
- The user chose not to take part in the planning and delegated this decision. Source: user
  (feature factory planning question).

## Decision

A new edit feature module, with its tags and page object modules, is the main flow destination
`EditAccount(accountId)`. The main flow child builders also get the config, so that the edit
builder gives the id to the edit graph. The edit screen reports a save to the accounts feature
through the account results channel of the core module, as the add screen does.

## Invariants

- The account id is in the main flow config, never in a shared store. Why: the stack saves its
  configs for process death, so the edit screen shows the same account after a restore. Source:
  user (criterion 12). Enforced by: `MainFlowAccountsNavigatorTest` "edit opens EditAccount with
  the account id".
- The edit feature does not depend on the add feature or on the accounts feature. Why: no
  feature depends on another feature. Source: user (architecture reference). Enforced by: none.

## Left to code

The names of the module, the config and the result kind, the builder signature, and the way the
edit store loads and saves the account.

## Alternatives

- The id in a new core store that the accounts feature writes before it navigates: a hidden
  order, and the id is lost after process death unless the store saves it too.
- An edit mode in the add feature: a branch in most add handlers and twice the add tests, and it
  still needs the id in the config.
- The edit screen as a child of the accounts feature: the largest feature gets one more screen,
  and the accounts UI must switch to a full screen and handle back for it.

## Consequences

- Every main flow child builder gets the config; the other builders ignore it.
- The iOS framework exports one more tags module.
