# 0017. Import flow as one root destination

- Status: accepted
- Date: 2026-10-25, amended 2026-11-16
- Feature: import-accounts-from-external-apps

## Context

The import has five parts (app choice, steps, scanner, missing-code sheet, review) that share the
read accounts with their secrets. The secrets must stay in memory and never reach the state keeper.

## Decision

A new `:feature:add:importing` module is one root destination. A session store in the
`InstanceKeeper` keeps the read accounts and holds the current step (Pick, GoogleSteps,
TransferScanner, Review) and whether the missing-code sheet shows. The import component exposes
only its state and the UI shows the step from it; the scanner component state shows the sheet.
System back goes to the store as an intent.
After process death the import starts again at the app choice.

Amendment: the first version had an inner child stack on the component. That breaks the
architecture rule that a component exposes at most one observable state and one events property, so
the step moved into the store state.

## Alternatives

- Five root destinations with an app-wide in-memory holder: a new shared-state pattern and more
  root navigation.
- The flow inside `:feature:add:scan`: one module with two features.
- An inner child stack on the component: one more public property than the architecture rule
  allows.

## Consequences

- Root gets one destination and one navigator.
- The feature has its own scanner UI on `:core:camera` and `ScannerViewfinder`.
- The inner screens change with no Decompose stack animation.
