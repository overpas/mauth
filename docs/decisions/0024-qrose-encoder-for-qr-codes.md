# 0024. qrose encoder for QR codes

- Status: accepted
- Date: 2026-11-15
- Feature: account-export

## Context

mAuth must draw QR codes on Android, iOS and desktop. `zxing-core` is only in the Android and JVM
source set of `:core:qr-image` and does not run on iOS. The `qrose` 1.3.1 Compose painter depends on
Compose UI 1.12.1, newer than the 1.11.1 of the project. Its module `qrose-encoder-matrix` 1.3.1
depends on the Kotlin standard library only and ships Android, JVM, iosArm64 and
iosSimulatorArm64.

## Decision

`:core:design` uses `io.github.alexzhirkevich:qrose-encoder-matrix` 1.3.1 in common code to encode
the text into a module matrix. Its composable `FlatbirdQrCode(text, contentDescription, modifier)`
draws the modules on a Canvas, dark on white with a quiet zone, in both appearances.

## Alternatives

- zxing on Android and JVM plus Core Image `CIQRCodeGenerator` on iOS: two encoders that can
  differ, and cinterop pixel reading on iOS.
- The full `qrose` Compose painter: it pulls Compose UI 1.12.1 over 1.11.1 for every module.

## Consequences

- A new library in `libs.versions.toml`.
- The drawing code is own code in `:core:design` and needs a UI test.
