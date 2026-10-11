# 0013. Saved input for process death

- Status: accepted
- Date: 2026-10-11
- Feature: add-account-manually

## Context

The add screen must give back its input after the system stops the app, except the secret key.
Stores live in the instance keeper, so they survive a configuration change but not process death.
No feature keeps saved state yet. All three apps give the root component a state keeper, but the
desktop app never writes its saved state file.

## Decision

- A feature keeps input for process death in a separate serializable type that holds only the kept
  fields. The component consumes it from the Decompose state keeper, gives it to the store factory
  as the initial state, and registers a supplier that maps the current store state to it.
- Secrets, validation errors and one-shot results are never part of that type.
- The feature module applies the Kotlin serialization plugin for that type.
- The desktop app writes its saved state through the state saver when the window closes, so the
  navigation stack and the saved input come back after a restart.

## Alternatives

- Serializable store state with transient fields: one missing annotation writes the secret key to
  disk, and the store state becomes a storage format.
- No desktop save: the user wants desktop to restore the input after a restart.

## Consequences

- On desktop the name, issuer, note and additional properties of an unsaved account, and the
  navigation stack, are written unencrypted to the saved state file in the working folder.
- Android and iOS keep the saved state in the system saved-state storage of the app.
- The next feature that keeps input follows the same shape.
