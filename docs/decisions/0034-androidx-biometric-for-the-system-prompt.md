# 0034. androidx.biometric for the system prompt

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

- App lock asks for the fingerprint, the face or the device screen lock on Android and iOS, and a
  device with only a screen lock can use it. Source: user (criteria 3, 4).
- Below API 30, Android has no platform prompt that accepts biometrics and the device screen lock
  in one prompt, and mAuth supports Android versions below API 30. Source: external: Android
  BiometricPrompt.
- System prompts are composable launchers, and DI holds no activity. Source: user (ADR 0016).

## Decision

- Android: androidx.biometric with its Compose launcher. One request accepts class 2 biometrics and
  falls back to the device screen lock.
- iOS: LocalAuthentication with the device owner authentication policy, which accepts Face ID,
  Touch ID and the passcode. No library.
- Desktop: no prompt.

## Invariants

- One prompt accepts biometrics and the device screen lock. Why: a device with only a screen lock
  can use the lock, and a blocked fingerprint or face falls back to the screen lock. Source: user
  (criterion 4, spec edge cases). Enforced by: `AppLockE2eTest`
  "lockAsksForTheDeviceScreenLockUntilTheUserTurnsItOff", which types the PIN in the real prompt.
- The Android prompt accepts class 2 biometrics. Why (inferred): the face unlock of many Android
  devices is class 2 only, and the lock needs no key from the prompt (ADR 0037). Source: user
  (criterion 4). Enforced by: none.
- The prompt result reaches the store as an intent, also when Android makes the screen again while
  the prompt shows. Why: a lost result leaves the protected action waiting. Source: user (ADR
  0016), external: Android configuration changes. Enforced by: `DefaultConfirmationComponentTest`
  "component made on a store with a pending request starts with the prompt requested".
- The iOS app declares the Face ID usage description. Why: iOS ends an app that asks for Face ID
  without it. Source: external: LocalAuthentication. Enforced by: none.

## Left to code

The library coordinates and version, the shape of the launcher, the names of the prompt results
and how each platform error maps to a cancel or a failure.

## Alternatives

- The stable androidx.biometric line before the Compose launcher: the Android activity then has to
  be a fragment activity, and the composable casts the activity.
- The platform biometric prompt and the keyguard PIN screen: two code paths, and API 28 and 29
  cannot mix biometrics and the PIN in one prompt.
- moko-biometry: no release since 2023.

## Consequences

- The build uses a release candidate; the stable release is a version bump.
- The Android activity does not change.
- The prompt is a composable launcher on both platforms, so the store gets its result as an intent.
