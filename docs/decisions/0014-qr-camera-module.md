# 0014. QR camera in a core module

- Status: accepted
- Date: 2026-10-17
- Feature: qr-code-account-scanning

## Context

Adding an account by QR code needs a live camera preview, QR decoding and a torch on Android and
iOS. Desktop has no camera. The project has no camera code or library. A later import from
Google Authenticator also scans QR codes. mAuth is an authenticator, so the camera code must not
send data off the device.

## Decision

A new `:core:camera` Compose module holds the common composables `QrCameraPreview` and
`rememberCameraPermissionRequest`. Android uses CameraX for the preview and ZXing core for the
decoding. iOS uses AVFoundation (`AVCaptureMetadataOutput` with the QR type) through Kotlin/Native
interop in a `UIKitView`, with no Swift code. Desktop has an actual that reports a camera error.
The platform code stays thin, and all decisions about the read text live in the feature store.

## Alternatives

- ML Kit barcode scanning (bundled): better detection, but a Google SDK that collects usage metrics.
- A community KMP scanner library: less code, but a small-maintainer dependency in a security app
  and less control over the look.
- The camera code inside `:feature:add:scan`: the import feature would have to copy or move it.
- A Swift scanner view injected at app start: new cross-language glue in the iOS app entry.

## Consequences

- One camera API for the scan and the later import.
- The Android app gets CameraX and ZXing core; the iOS app gets no new package.
- The camera actuals cannot run in unit tests and count against the coverage bound.
