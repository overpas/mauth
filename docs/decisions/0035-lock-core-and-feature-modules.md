# 0035. Lock core and feature modules

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

- Actions in the accounts and sync features and on the screen "App lock" ask for the prompt first.
  Source: user (criterion 9).
- A feature does not depend on another feature. Why: a change of one feature does not change the
  others. Source: user (architecture reference).
- The camera access has the same shape: a store in a core module that each feature component owns
  and asks with a request key. Source: user (ADR 0019).

## Decision

- A lock core module holds the lock flag, the app lock state, the check for a device screen lock,
  the prompt launcher and a confirmation store. Each feature component that has a protected action
  owns a confirmation instance and asks it with a request key; the confirmed label gives the key
  back.
- A lock feature module holds the screen "App lock" and the lock screen.

## Invariants

- The accounts and sync features depend on the lock core module and never on the lock feature
  module. Why: a feature does not depend on another feature. Source: user (decision board;
  architecture reference). Enforced by: none.
- With the lock off, a request confirms at once and shows no prompt. Why: with the lock off, mAuth
  works as before the feature. Source: user (criterion 11). Enforced by: `OnRequestHandlerTest`
  "the lock off confirms at once with the key", "the lock off shows no prompt".
- A protected action runs only after the confirmed label gives back its own key. A cancelled or
  failed prompt confirms nothing. Source: user (criteria 9, 10). Enforced by:
  `OnPromptResultHandlerTest` "a cancelled prompt confirms nothing", "a failed prompt confirms
  nothing", `DefaultAccountsConfirmationTest` "a confirmation of another key changes nothing".

## Left to code

The module names and paths, the test-tag and UI-test companion modules, the request keys, and the
intents, state and labels of the confirmation store.

## Alternatives

- All in the lock core module, screens included: feature screens in a core module, against the
  module layout of the architecture reference.
- A prompt service in the platform module with a holder of the current activity: an activity in DI,
  the alternative that ADR 0016 rejected.

## Consequences

- The confirmation flow has one set of handler tests in the lock core module.
- Each feature tests only that its actions wait for the confirmation.
