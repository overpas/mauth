# 0036. The lock as a root child slot

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

- After the unlock, the user is on the same screen, sheet or step as before. Source: user
  (criterion 8).
- Before the unlock, no account data is on the screen or in the accessibility tree. Source: user
  (criterion 6, security and privacy).
- Root navigation is one child stack, and navigators bring screens to the front. Source: user
  (architecture reference).

## Decision

The root component gets a child slot for the lock beside the stack. The slot follows the app lock
state. While the slot is active, the root UI shows the lock child in place of the stack, so the
stack is not composed. The lock does not change the stack and its children.

## Invariants

- While mAuth is locked, the root shows only the lock screen and does not compose the stack. Why:
  account data must not be on the screen or in the accessibility tree before the unlock. Source:
  user (criterion 6, security and privacy). Enforced by: `RootUiTest`
  "testLockScreenIsDisplayedInPlaceOfTheStackWhileLocked".
- A lock and an unlock keep the stack and its children. Why: the user comes back to the same
  screen, sheet or step. Source: user (criterion 8). Enforced by: `RootUiTest`
  "testSameScreenReturnsAfterTheLockAndTheUnlock", "testStackReturnsAfterTheUnlock".
- Only the lock state opens and closes the slot. Why: a navigator that brings a screen to the front
  must not put it above the lock. Source: user (decision board). Enforced by:
  `RootUiTest` "testLockScreenReturnsAfterTheAppLocksAgain".

## Left to code

The slot configuration, how the root UI changes between the lock and the stack, and what the root
shows while the lock state is not known yet.

## Alternatives

- A lock configuration on top of the stack: a navigator that brings a screen to the front while
  locked moves it above the lock, and the screen under the lock is composed during the transition.

## Consequences

- The stack keeps its children and their state through a lock and an unlock.
- The root component has two navigations.
