# 0024. qrose encoder for QR codes

- Status: accepted
- Date: 2026-11-15
- Feature: account-export

## Context

- mAuth draws the transfer codes as QR codes on Android, iOS and desktop. Source: user (account
  export spec, platforms).
- zxing, the QR decoder that the project uses on Android and JVM, is a Java library and does not
  run on iOS. Source: external: zxing.
- The full `qrose` Compose painter depends on a newer Compose UI than the project uses. Source:
  external: qrose.
- Its module `qrose-encoder-matrix` depends only on the Kotlin standard library and ships Android,
  JVM, iosArm64 and iosSimulatorArm64. Source: external: qrose.

## Decision

The design system uses `io.github.alexzhirkevich:qrose-encoder-matrix` in common code to encode
the text into a module matrix. Its own QR code composable draws the modules on a canvas.

## Invariants

- The QR code is dark modules on a white ground with a quiet zone, in the light and the dark
  appearance. Why: cameras read a dark code on a light ground and need the quiet zone to find it.
  Source: user (criterion 16), external: QR code standard. Enforced by: none.
- The QR library brings no Compose dependency. Why: a library that needs a newer Compose UI raises
  it for every module. Source: user (this decision), external: qrose. Enforced by: none.
- All platforms use the same encoder. Why: two encoders can give different codes for one text.
  Source: user (this decision). Enforced by: none.

## Left to code

The module size, the size of the quiet zone, the shape of the ground and the size of the code on
the screen.

## Alternatives

- zxing on Android and JVM plus Core Image `CIQRCodeGenerator` on iOS: two encoders that can
  differ, and cinterop pixel reading on iOS.
- The full `qrose` Compose painter: it pulls its newer Compose UI over the one of the project for
  every module.

## Consequences

- A new library in the version catalog.
- The drawing code is own code of the design system and needs a UI test.
