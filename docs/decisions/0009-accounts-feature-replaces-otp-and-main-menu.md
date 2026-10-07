# 0009. Accounts feature replaces the OTP list and the main menu

- Status: accepted
- Date: 2026-10-07
- Feature: accounts-screen

## Context

The start screen was split into two feature modules: a code list and a main menu that only held the
add button and hosted the list. The accounts redesign puts the list, the add button, the account
menu, the remove confirmation and the messages on one screen.

## Decision

One new feature module, `:feature:accounts` with its `tags` and `ui-test` modules, owns the start
screen. The root `Config.MainMenu` becomes `Config.Accounts`, and `Child.Accounts` holds one
component. The code list and the main menu modules are deleted with their tests and page objects,
and the E2E tests and Swift page objects are rewritten for the new screen.

## Alternatives

- Grow the code list module and delete only the main menu: fewer moved files, but the module name
  no longer matches the screen.

## Consequences

- One feature owns the start screen and its navigation to the add screen.
- The tags exported to the iOS framework change, so the Swift page objects change with them.
