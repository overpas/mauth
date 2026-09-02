# Quickstart: Testable Root Child Factory

How to prove this feature works. Each scenario names the command that settles it, as Principle IX
requires.

## Prerequisites

- A JDK, as configured by the Gradle toolchain. Nothing else for scenarios 1 to 4.
- An Android emulator or device for scenario 5, and Xcode with a simulator for the same scenario.

## Scenario 1 — The new test fails against the old code (FR-007)

The check Principle VIII names. Run before the production change is applied:

```bash
./gradlew :shared:jvmTest --tests '*DefaultRootChildFactoryTest*'
```

**Expected**: compilation fails, or the test fails. Either way it does not pass, which is what
proves it tests something. Record the output; a claim without it is a guess.

## Scenario 2 — Both destinations build from fakes (FR-001, FR-002)

With no emulator, simulator, device, or network:

```bash
./gradlew :shared:jvmTest --tests '*DefaultRootChildFactoryTest*'
```

**Expected**: passes. The main-menu case returns a child carrying both the menu component and the
code-display component; the add-manually case returns an add-manually child. Neither builds a real
graph.

## Scenario 3 — An unregistered destination fails and names itself (FR-004)

Covered by the test suite. An empty registry is asked for a destination.

```bash
./gradlew :shared:jvmTest --tests '*DefaultRootChildFactoryTest*'
```

**Expected**: passes. The failure message contains the configuration's name; a test asserting only
that "something threw" would not satisfy FR-004.

## Scenario 4 — The whole shared module still holds (FR-005, SC-002)

```bash
./gradlew :shared:allTests
```

**Expected**: passes, with the common suite under 30 seconds.

## Scenario 5 — Behaviour did not change (FR-005, SC-005)

Both suites must pass with no edit to either:

```bash
./scripts/android-e2e-test.sh
./scripts/ios-e2e.sh
```

**Expected**: pass. These drive the real app through both destinations and are the behaviour safety
net while construction is rearranged. If either needed an edit to pass, behaviour changed and
FR-005 is broken.

## Scenario 6 — The build stays clean (Principle X, FR-006)

```bash
./gradlew build
```

**Expected**: no warning this change introduced. The unused `AppGraphProviders` parameter and any
import it orphaned must be gone, and every declaration the change adds is `internal`.

## Scenario 7 — Adding a destination edits nothing central (FR-003, SC-003)

Not automated. In a scratch branch add a third `Config` subtype and one `@IntoMap` provider for it,
then:

```bash
git diff --name-only
```

**Expected**: `DefaultRootChildFactory.kt` is absent from the list. Discard the scratch branch
afterwards.

## Scenario 8 — The record of feature 001 is untouched (SC-004)

```bash
git diff --name-only main -- specs/001-constitution-actualization
```

**Expected**: empty. Under Flow-Forward a completed feature directory is a historical record.
