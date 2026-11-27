# 0015. Scanner as a child of the accounts screen

- Status: superseded
- Date: 2026-10-17
- Feature: qr-code-account-scanning

## Context

- After a good scan the scanner closes, and the accounts screen scrolls to the new account, marks
  it and shows "Account added", so the accounts screen must get the id of the new account. Source:
  user (criterion 11).
- Root screens talk to each other only through navigators that change the root stack, and a root
  navigator must not reach a child component; see the navigation invariants of the
  [accounts screen design](../features/accounts-screen/tech-design.md). Source: user (architecture
  reference, section Navigation).

## Decision

Superseded: the scanner is a root destination, and the root navigator gives the id of the new
account to the accounts screen. See the
[technical design](../features/qr-code-account-scanning/tech-design.md).

The first decision made the scanner a slot child of the accounts screen, built from the scan
feature module. The accounts screen implemented the scanner navigator: a saved account closed the
slot and gave the id to the list, "Enter manually" closed the slot and went to the manual screen,
and close and back only closed the slot. The slot config was serializable. The root stack did not
change.

## Invariants

None: the decision is superseded. The technical design holds the invariants of the scanner.

## Left to code

Nothing: the decision is superseded.

## Alternatives

- The scanner as a root screen with an app-scoped "account added" stream: a new event bus pattern
  and a root navigation change. The root destination that replaced this decision has no such
  stream.

## Consequences

- The accounts feature depended on the scan feature and created its graph.
- The accounts UI drew the scanner full screen over the list.
- A later root screen that also adds accounts needed its own way to report the new id.
