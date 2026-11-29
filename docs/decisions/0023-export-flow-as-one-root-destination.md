# 0023. Export flow as one root destination

- Status: accepted
- Date: 2026-11-15, amended 2026-11-16
- Feature: account-export

## Context

- The export has a choice of the way, a choice of the accounts, a warning sheet and the codes.
  The choice of the accounts and the codes share the accounts with their secrets. Source: user
  (users and flows of the account export spec).
- The secrets stay in memory and never go to the saved state for process death, because anyone
  who reads them can make the sign-in codes of the user. Source: user
  (security section of the account export spec).
- A feature does not depend on another feature, so the export cannot live in the import feature.
  Source: user (architecture reference).
- A component exposes at most one observable state and one events property. Source: user
  (architecture reference).
- The import already is one root destination with a session store (ADR 0017). Source: user
  (ADR 0017).

## Decision

A new export feature module is one root destination with its own navigator. A session store in
the instance keeper loads the accounts, keeps the ticks, builds the codes and holds the current
step and whether the warning sheet shows. The component exposes only its state, and system back
goes to the store as an intent.

## Invariants

- The session store lives in the instance keeper, never in the state keeper. After process death
  the export starts again at the choice of the way, with all ticks lost. Why: the store holds the
  secrets. Source: user (security section and edge cases of the account export spec).
  Enforced by: none.
- System back closes the warning first; from the choice of the accounts it returns to the choice
  of the way; from the codes it closes the export; from the choice of the way the root handles it.
  Source: user (criteria 3, 8, 11). Enforced by: `DefaultExportComponentTest` "system back closes
  the warning", "system back with the warning open keeps the account choice", "system back from
  the account choice returns to the choice of the way", "system back from the codes closes the
  export", "system back from the choice of the way is left to the root".
- To close the export shows the accounts screen. Source: user (criterion 11). Enforced by:
  `MainFlowExportNavigatorTest` "close returns to Accounts in MainFlowNavigator".

## Left to code

The names of the steps, the shape of the store state, the child builder and the DI wiring, and
the way the accounts feature opens the export.

## Alternatives

- Three root destinations with the ticked account ids in the configs: three root configs and
  navigators, the counts computed twice, and a second pattern beside ADR 0017.
- An inner child stack and a child slot on the component, as in the first version of ADR 0017:
  two more public properties than the architecture rule allows. The first version of this
  decision had them; the amendment moved the step and the warning into the store state.

## Consequences

- Root gets one destination and one navigator.
- Process death drops the ticks.
- The inner screens change with no stack animation.
