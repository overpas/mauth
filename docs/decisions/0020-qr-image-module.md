# 0020. QR image reading in a core module, FileKit on desktop

- Status: accepted
- Date: 2026-10-30
- Feature: add-account-from-image

## Context

Android, iOS and desktop need a system picker for one image and a QR reader for a still image. ADR
0014 keeps `:core:camera` for the camera. ZXing is only in `androidMain` of `:core:camera`, no
picker exists, and the JDK ImageIO cannot read WebP.

## Decision

A new `:core:qr-image` module holds the picker as a composable UI launcher, as in ADR 0016, and a
`QrImageReader` service that is bound per platform. Android uses the Photo Picker, `BitmapFactory`
and ZXing. iOS uses `PHPickerViewController` and Vision, with CIDetector as the fallback when Vision
fails or finds no code. Desktop uses the FileKit 0.15.0 open-file
dialog, Skia from Compose Desktop to decode PNG, JPEG and WebP, and ZXing. The ZXing code is shared
by Android and JVM. FileKit is a `jvmMain` dependency only. 0.15.0 is the newest FileKit release on
Kotlin 2.4.10 and Compose 1.11.1, the versions of the project.

## Alternatives

- Extend `:core:camera`: no new module, but its scope grows past the camera.
- The reader in `:core:platform`: ZXing moves into the platform module.
- `java.awt.FileDialog` on desktop: no new library, but own filter and threading code and weaker
  native dialogs on Linux.
- FileKit on all platforms: one picker API, not chosen by the user.
- Vision only on iOS: one reader, but Vision finds no code in a picked image on the simulator, so the
  iOS E2E test cannot pass.
- ImageIO with the TwelveMonkeys WebP plugin: a second new library.
- ImageIO only: no WebP.

## Consequences

- One new library, pinned to 0.15.0 until the project moves to Compose 1.12 and Kotlin 2.4.20.
- The iOS reader has two code paths.
- Store handlers test with a fake reader and a fake picked image.
- No E2E test picks a file on desktop, because the native dialog cannot be driven offscreen.
