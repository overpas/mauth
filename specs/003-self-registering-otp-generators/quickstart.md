# Quickstart: Self-Registering OTP Generators

How to prove this feature works. Each scenario names the command that settles it, as Principle IX
requires.

Run these one at a time. `./gradlew build` exhausts the daemon heap on this machine and does not
finish, so the narrow tasks below are the gate.

## Prerequisites

- A JDK, as configured by the Gradle toolchain. Nothing else for scenarios 1 to 4.
- For scenario 5, an Android emulator, then separately an iOS simulator. Never both at once.

## Scenario 1 — The new test fails against the old code (FR-008)

The check Principle VIII names. Run before the dispatcher is changed:

```bash
./gradlew :core:otp:jvmTest --tests '*CommonOtpGeneratorTest*'
```

**Expected**: compilation fails, or the test fails. Either way it does not pass. Record the output;
a claim without it is a guess.

## Scenario 2 — Each configuration reaches its own algorithm (FR-004, FR-005)

```bash
./gradlew :core:otp:jvmTest
```

**Expected**: passes with nothing attached. The counter-based case reaches the counter-based
generator and the time-based case reaches the time-based one. `HotpGeneratorTest` and
`TotpGeneratorTest` pass unedited, which is what proves the produced codes are unchanged.

## Scenario 3 — An unregistered configuration fails and names itself (FR-003)

Covered by the same suite: an empty registry is asked for a code.

**Expected**: the failure message contains the configuration's name. A test asserting only that
"something threw" does not satisfy FR-003.

## Scenario 4 — The nearest consumer still works (FR-004)

```bash
./gradlew :feature:otp:jvmTest
```

**Expected**: passes. `ComputeOtpHandler` is the one production caller of `CommonOtpGenerator`.

## Scenario 5 — Metro assembles the registry in the real graph

```bash
./gradlew :androidApp:assembleDebug
```

**Expected**: succeeds. A malformed `@IntoMap` binding or an unsatisfiable map is a compile-time
failure in Metro, so this is where a wiring mistake surfaces.

If the task reports `UP-TO-DATE`, that alone proves nothing. Confirm the outputs are newer than the
source before believing it:

```bash
find core/otp/build/classes -newer core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/di/OtpBindingContainer.kt | head
```

## Scenario 6 — Behaviour did not change (FR-006, SC-004)

One platform at a time. The Android script needs an emulator already running; the iOS script boots
its own simulator, so the emulator must be killed first.

```bash
# emulator booted, simulator off
./scripts/android-e2e-test.sh
adb emu kill        # confirm with: adb devices

# emulator off
./scripts/ios-e2e.sh
xcrun simctl shutdown "iPhone 17 Pro"
```

**Expected**: both pass with no edit to either suite. Note the limit: `AddOtpEntryE2eTest` adds a
time-based entry only, so the counter-based path is covered by `HotpGeneratorTest` and the new
dispatcher test, not end to end.

## Scenario 7 — Adding an algorithm does not edit the dispatcher (FR-002, SC-001)

Not automated. In a scratch branch add a third `OtpConfig` subtype, a generator, and one
registration, then:

```bash
git diff --name-only
```

**Expected**: `CommonOtpGenerator.kt` is absent from the list. Discard the scratch branch
afterwards.

## Scenario 8 — The record of feature 002 is untouched (SC-005)

```bash
git diff --name-only main -- specs/002-testable-root-child-factory
```

**Expected**: empty. Under Flow-Forward a completed feature directory is a historical record.
