# 0014. QR camera in a core module

- Status: accepted
- Date: 2026-10-17
- Feature: qr-code-account-scanning

## Context

- The scan needs a live camera picture, QR decoding and a torch on Android and iOS. Source: user
  (criteria 9, 10, 11).
- Desktop has no camera and no scan. Source: user (criterion 19).
- The import from other apps also scans QR codes. Source: user
  ([ADR 0017](0017-import-flow-as-one-root-destination.md)).
- Features must not depend on each other, so shared code goes to core modules. Source: user
  (architecture reference).
- mAuth is an authenticator, so the camera code must send no data off the device. Source: user (spec
  Security and privacy).

## Decision

A core camera module holds the common camera composables: the preview that reports the read text,
the torch state and the camera errors, and the access prompt. Android uses CameraX for the picture
and ZXing core for the decoding; iOS uses AVFoundation through Kotlin/Native interop, with no Swift
code; desktop reports a camera error. The platform code stays thin, and all decisions about the
read text live in the feature store.

## Invariants

- The camera code and its libraries send nothing off the device, and keep no picture. Why
  (inferred): a picture of a QR code holds the secret key. Source: user (spec Security and
  privacy). Enforced by: none.
- The platform camera code reports only raw events (a read text, torch availability, a camera
  error). The feature store decides what a text means. Why: the platform camera code runs in no
  unit test, and the store does. Source: user (ADR 0014). Enforced by: none.
- A feature that scans uses the core camera module, not the camera code of another feature.
  Source: user (architecture reference). Enforced by: none.

## Left to code

The composable signatures, the preview view per platform, the frame format and the analysis setup,
and the reader options.

## Alternatives

- ML Kit barcode scanning (bundled): better detection, but a Google SDK that collects usage metrics.
- A community KMP scanner library: less code, but a small-maintainer dependency in a security app
  and less control over the look.
- The camera code inside the scan feature: the import feature would have to copy or move it.
- A Swift scanner view injected at app start: new cross-language glue in the iOS app entry.

## Consequences

- One camera API serves the scan and the import.
- The Android app gets CameraX and ZXing core; the iOS app gets no new package.
- The camera code on the platforms runs in no unit test and counts against the coverage bound.
