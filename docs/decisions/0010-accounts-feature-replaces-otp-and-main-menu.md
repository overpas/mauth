# 0010. Accounts feature replaces the OTP list and the main menu

- Status: accepted
- Date: 2026-10-07
- Feature: accounts-screen

## Context

- The start screen was two feature modules: a code list and a main menu that only held the add
  button and hosted the list. Source: measured: 2026-10-07.
- The accounts redesign puts the list, the add button, the account menu, the remove confirmation
  and the messages on one screen, which replaces the old code list and the old main menu. Source:
  user (accounts-screen spec Goal and Users and flows).
- A feature is one module with a nested tags module and a nested page object module. Source: user
  (architecture reference, section Feature).

## Decision

One new accounts feature module, with its tags and page object modules, owns the start screen. The
code list and the main menu modules go, with their tests and page objects. The root destination of
the main menu becomes the accounts destination, with one component.

## Invariants

- The start screen of the app is the accounts screen. Source: user (accounts-screen spec Users and
  flows). Enforced by: `DefaultMainFlowComponentTest` "initial child equals accounts",
  `MainFlowStackNavigatorTest` "the stack starts on Accounts".
- One feature owns the start screen and its navigation to the add screen. Why: the name of the
  module matches the screen, and no second module hosts the list. Source: user (ADR 0010).
  Enforced by: `AccountsUiTest` "addButtonNavigatesToTheAddScreen".

## Left to code

The names of the modules, of the root destination and of its child, and the shape of the
component.

## Alternatives

- Grow the code list module and delete only the main menu: fewer moved files, but the module name
  no longer matches the screen.

## Consequences

- The E2E tests and the Swift page objects are written again for the new screen.
- The tags exported to the iOS framework change, so the Swift page objects change with them.
