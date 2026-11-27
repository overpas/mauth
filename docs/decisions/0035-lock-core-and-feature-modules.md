# 0035. Lock core and feature modules

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

Five actions in three features ask for the prompt first: export and the removal of an account
(accounts), turning on sync and deleting the copy (sync), and turning off the lock (the screen "App
lock"). Features must not depend on each other. The camera access has the same shape: a store in a
core module that each feature component owns, asked with a request key (ADR 0019).

## Decision

- `:core:lock` holds the enabled flag of the lock, the app-scoped lock state, the prompt launcher
  and a confirmation store with its handlers. Each feature component that has a protected action
  owns a confirmation instance and asks it with a request key; the confirmed label gives the key
  back. With the lock off, a request confirms at once.
- `:feature:lock`, with its `tags` and `ui-test` modules, holds the screen "App lock" and the lock
  screen.

## Alternatives

- All in `:core:lock`, screens included: feature screens in a core module, against the module
  layout of the architecture reference.
- A prompt service in `:core:platform` with a current-activity holder: an activity in DI, the
  alternative that ADR 0016 rejected.

## Consequences

- Accounts and sync depend on `:core:lock`, never on `:feature:lock`.
- The confirmation flow has one set of handler tests in `:core:lock`.
