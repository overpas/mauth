# 0041. Black-box smoke tests for the minified Android build

- Status: accepted
- Date: 2026-12-09
- Feature: release-r8-shrinking

## Context

- The Android QA build and the production build are shrunk and obfuscated. A missing keep rule
  shows only at run time. Source: user (goal: the QA build is as near to production as possible).
- The Android E2E tests run inside the app process and share its classes, so a shrinker removes
  from the app the code that only the tests use. Source: external: Android Gradle plugin test
  packaging.

## Decision

- A separate test module drives the installed minified app from its own process through the
  accessibility tree. It shares no classes with the app.
- The smoke tests cover the flows whose libraries have the highest risk under shrinking: start, add
  an account, read the encrypted database after a restart, export, app lock after a restart, and
  the sync screen.
- The Android app shows its test tags as resource ids, so that a test in another process finds the
  nodes.
- The Android E2E run includes the smoke tests, on the same emulator.
- A QA build with no QA keystore gets the debug signature, so that the minified build can be
  installed locally and in CI.

## Invariants

- The smoke tests run on the build type that QA gets, and the app has no keep rule that only a
  test needs. Why: a rule for the tests can hide a missing production rule. Source: user (decision
  of 2026-12-09). Enforced by: none.
- Each smoke test leaves the device with no PIN. Why: the other E2E tests need a device with no
  screen lock. Source: user (ADR 0039). Enforced by: none.

## Left to code

The plugin of the module, the locators, the page objects, the waits and the shell commands.

## Alternatives

- The full E2E suite on a minified variant: the app needs keep rules only for the tests, so the
  tested APK is not the QA APK.
- A script that only starts the app and reads the log: it finds start-up failures only.

## Consequences

- A cold start with the lock on has an Android test, which ADR 0039 could not have.
- Accessibility services see the test tags as resource ids in each Android build.
- The smoke page objects mirror the Compose page objects on a toolchain that cannot use them.
- The Android E2E run also builds the minified app, so it takes longer.
