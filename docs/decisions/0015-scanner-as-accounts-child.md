# 0015. Scanner as a child of the accounts screen

- Status: superseded
- Date: 2026-10-17
- Feature: qr-code-account-scanning

## Context

After a good scan the scanner closes, and the accounts screen scrolls to the new account, marks it
and shows "Account added". The accounts screen must get the id of the new account. Root screens
talk to each other only through navigators that change the root stack, and a root navigator must
not reach a child component (root navigation cycle rule).

## Decision

The scanner is a Decompose `childSlot` of the accounts component, built from the separate module
`:feature:add:scan`. The accounts component implements the scanner's `ScanNavigator` internally:
`onAccountAdded(id)` closes the slot and gives the id to the list store, `navigateToAddManually()`
closes the slot and calls `AccountsNavigator`, and `close()` only closes the slot. The slot config
is serializable, and back closes the slot. The root stack does not change.

## Alternatives

- The scanner as a root screen with an app-scoped "account added" stream: a new event bus pattern
  and a root navigation change.

## Consequences

- `:feature:accounts` depends on `:feature:add:scan` and creates its graph.
- The accounts UI draws the scanner full screen over the list.
- A later root screen that also adds accounts needs its own way to report the new id.
