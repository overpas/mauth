# 0036. The lock as a root child slot

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

- After the unlock, the user is on the same screen, sheet or step as before. Source: user
  (criterion 8).
- Before the unlock, no account data is on the screen or in the accessibility tree. Source: user
  (criterion 6, security and privacy).
- The navigation of the app is one child stack, and navigators bring screens to the front. Source: user
  (architecture reference).
- The root has two children: the lock screen and the main flow. The main flow holds the whole
  navigation stack of the app. Source: user (root navigation).

## Decision

The root component has two children. The main flow is a permanent child: the root makes it once
and keeps it for its own life. It holds the child stack of the app and the navigators of that
stack. The lock is a child slot beside the main flow. The slot follows the app lock state. While
the slot is active, the root UI shows the lock child in place of the main flow, so the main flow is
not composed. The lock does not change the main flow, its stack and its children.

## Invariants

- While mAuth is locked, the root shows only the lock screen and does not compose the main flow.
  Why: account data must not be on the screen or in the accessibility tree before the unlock.
  Source: user (criterion 6, security and privacy). Enforced by: `RootUiTest`
  "testLockScreenIsDisplayedInPlaceOfTheStackWhileLocked".
- A lock and an unlock keep the main flow, its stack and its children. Why: the user comes back to
  the same screen, sheet or step. Source: user (criterion 8). Enforced by: `RootUiTest`
  "testSameScreenReturnsAfterTheLockAndTheUnlock", "testStackReturnsAfterTheUnlock".
- Only the lock state opens and closes the slot. Why: a navigator that brings a screen to the front
  must not put it above the lock. Source: user (decision board). Enforced by:
  `RootNavigationWhileLockedTest` "navigating the main flow while locked keeps the lock child".

## Left to code

The slot configuration, how the root UI changes between the lock and the main flow, and what the
root shows while the lock state is not known yet.

## Alternatives

- A lock configuration on top of the stack: a navigator that brings a screen to the front while
  locked moves it above the lock, and the screen under the lock is composed during the transition.
- One root slot or stack with two configurations that changes the lock and the main flow: each lock
  destroys the main flow, so its stack and the state of its children are lost.
- The main flow below the lock in a root child stack: the root stack must be saved for the state of
  the main flow, so after the system ends the process the saved lock configuration and the lock
  state can disagree until the state is applied, and a second navigation repeats what the lock
  state alone decides.

## Consequences

- The main flow keeps its stack, its children and their state through a lock and an unlock.
- The root has one navigation, the lock slot; the main flow has the stack navigation.
