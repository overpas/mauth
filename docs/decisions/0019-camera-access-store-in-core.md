# 0019. Camera access store in core

- Status: accepted
- Date: 2026-10-25
- Feature: import-accounts-from-external-apps

## Context

- The import asks for the camera with the same sheets, texts and buttons as "Scan QR code" in the
  add menu. Source: user (criterion 6).
- Shared logic between features belongs to core modules, so that no feature depends on another.
  Source: user (architecture reference).

## Decision

The camera core module holds a camera-access store with its handlers, a binding container, and the
rationale and "camera access is off" sheets. Each feature component that scans owns an instance
and passes a request key that the grant gives back.

## Invariants

- One implementation serves the add menu and the import, so their camera sheets and texts stay the
  same. Source: user (criterion 6). Enforced by: `DefaultImportComponentTest` "scan transfer codes
  before the first ask shows the rationale", "scan transfer codes after a denial shows the camera
  off step".
- A grant goes on with the action that asked for it, and a denial opens no scanner. Why: one screen
  can ask for the camera for "Scan QR code" and for "Scan transfer codes". Source: user (criteria 4,
  6). Enforced by: `OnAccessResultHandlerTest` "access is granted with the kept key when the access
  is granted", `DefaultImportComponentTest` "scanner opens after the access is granted in the
  prompt", "scanner does not open after a denial".

## Left to code

The store state and handlers, how a feature graph includes the binding container, and the names of
the camera strings.

## Alternatives

- A copy of the handlers, sheets and strings in the import module: no change to accounts, but the
  logic in two places.

## Consequences

- The accounts add store keeps only the menu. The camera access logic and its tests live in the
  camera core module.
