# 0019. Camera access store in core

- Status: accepted
- Date: 2026-10-25
- Feature: import-accounts-from-external-apps

## Context

The import needs the camera sheets and the access logic that the accounts `add` store has. Features
must not depend on each other, and shared logic belongs to core modules.

## Decision

`:core:camera` holds a camera-access MVI store with its handlers, a binding container, and the
rationale and "camera access is off" sheets. Each feature component that scans owns an instance and
passes a request key that the granted label gives back.

## Alternatives

- A copy of the handlers, sheets and strings in the import module: no change to accounts, but the
  logic in two places.

## Consequences

- The accounts `add` store keeps only the menu; its camera tests move to `:core:camera`.
- The camera strings get the `camera_access_` prefix.
