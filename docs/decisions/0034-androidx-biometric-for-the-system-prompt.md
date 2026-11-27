# 0034. androidx.biometric for the system prompt

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

App lock asks for the fingerprint, the face or the device screen lock on Android and iOS. Android
has no platform prompt that mixes biometrics and the device PIN below API 30, and mAuth supports
API 24. `MainActivity` is a `ComponentActivity`, and system prompts are composable launchers with
no activity in DI (ADR 0016).

## Decision

- Android: `androidx.biometric` and `androidx.biometric:biometric-compose` 1.4.0-rc01. A composable
  launcher from `rememberAuthenticationLauncher` sends one biometric request with the device
  credential fallback and the class 2 strength.
- iOS: LocalAuthentication with the device owner authentication policy, which accepts Face ID,
  Touch ID and the passcode. No library.
- Desktop: no prompt.

## Alternatives

- androidx.biometric 1.1.0, the stable version: `MainActivity` must become a `FragmentActivity`,
  and the composable must cast the activity.
- The platform `BiometricPrompt` and the KeyguardManager PIN screen: two code paths, and API 28 and
  29 cannot mix biometrics and the PIN in one prompt.
- moko-biometry: no release since 2023.

## Consequences

- A release candidate is in the build; a later stable 1.4.0 is a version bump.
- `MainActivity` does not change.
- The prompt is a composable launcher on both platforms, so the store gets its result as an intent.
