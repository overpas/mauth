# 0017. Import flow as one root destination

- Status: accepted
- Date: 2026-10-25
- Feature: import-accounts-from-external-apps

## Context

The import has five parts (app choice, steps, scanner, missing-code sheet, review) that share the
read accounts with their secrets. The secrets must stay in memory and never reach the state keeper.

## Decision

A new `:feature:add:importing` module is one root destination. Its component owns an inner child
stack with no serializer and a session store in the `InstanceKeeper`. After process death the
import starts again at the app choice.

## Alternatives

- Five root destinations with an app-wide in-memory holder: a new shared-state pattern and more
  root navigation.
- The flow inside `:feature:add:scan`: one module with two features.

## Consequences

- Root gets one destination and one navigator.
- The feature has its own scanner UI on `:core:camera` and `ScannerViewfinder`.
