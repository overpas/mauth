# 0036. The lock as a root child slot

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

After the unlock the user must be on the same screen, sheet or step as before, and before it no
account data may be on the screen or in the accessibility tree. Root navigation is one child stack,
and navigators bring screens to the front.

## Decision

The root component gets a child slot for the lock beside the stack. The slot follows the app-scoped
lock state. While the slot is active, the root UI shows the lock child in place of the stack, so the
stack is not composed. The stack and its children are not touched.

## Alternatives

- A lock configuration on top of the stack: a navigator that brings a screen to the front while
  locked moves it above the lock, and the screen under the lock is composed during the transition.

## Consequences

- The stack keeps its children and their state through a lock and an unlock.
- The root component has two navigations; only the lock state drives the slot.
