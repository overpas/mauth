# 0017. Import flow as one root destination

- Status: accepted
- Date: 2026-10-25, amended 2026-11-16
- Feature: import-accounts-from-external-apps

## Context

- The app choice, the steps, the scanner, the missing-code sheet and the review share the read
  accounts with their secrets. Source: user (users and flows of the spec).
- The secrets stay only in memory, so that they cannot leak through the saved state for process
  death. Source: user (security section of the spec).
- A component exposes at most one observable state and at most one events property. Source: user
  (architecture reference).
- No feature depends on another feature. Source: user (architecture reference).

## Decision

A new import feature module is one root destination. A session store that lives with the
component instance, not in its saved state, keeps the read accounts, the current step and whether
the missing-code sheet shows. The component exposes only its state, and the UI shows the step from
it.

## Invariants

- The read codes and secrets are never in the saved state, so after process death the import
  starts again at the app choice. Why (inferred): the secrets give access to all accounts of the
  user. Source: user (security section and edge cases of the spec). Enforced by: none.
- The read codes stay while the import screens are open: back from the review returns to the steps
  and keeps them. Source: user (criterion 21). Enforced by: `DefaultImportComponentTest` "read codes
  stay after a return to the steps", "back from the review returns to the steps".
- System back moves through the steps of the store: from the app choice it closes the import, and
  from the scanner with no code read it returns to the steps. Source: user (criteria 4, 13).
  Enforced by: `DefaultImportComponentTest` "system back from the app choice closes the import",
  "system back in the scanner with no code read returns to the steps".

## Left to code

The names of the steps, how the UI picks the screen from the state, how system back reaches the
store as an intent, and the state that shows the sheet.

## Alternatives

- Five root destinations with an app-wide in-memory holder: a new shared-state pattern and more
  root navigation.
- The flow inside the QR scan feature module: one module with two features.
- An inner child stack on the component (the first version of this decision): one more public
  property than the architecture rule allows.

## Consequences

- Root gets one destination and one navigator.
- The feature has its own scanner UI on the shared camera module and the shared viewfinder.
- The inner screens change with no stack animation.
