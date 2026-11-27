# 0020. QR image reading in a core module, FileKit on desktop

- Status: accepted
- Date: 2026-10-30
- Feature: add-account-from-image

## Context

- Android, iOS and desktop need a system picker for one image and a QR reader for a still image.
  Source: user (criterion 3).
- The camera module is for the camera. Source: user (ADR 0014).
- A store starts a system UI through a composable UI launcher. Source: user (ADR 0016).
- On Android and iOS the picker is the one of the platform, not one picker library for all
  platforms. Source: user (criterion 3).
- The JDK image reader cannot read WebP. Source: external: JDK ImageIO.
- ZXing runs on Android and on the JVM. Source: external: ZXing.
- Vision finds no code in a picked image on the iOS simulator. Source: measured: 2026-10-30.
- Newer FileKit releases need newer Compose and Kotlin versions than the project uses. Source:
  external: FileKit.

## Decision

A new core module holds the picker as a composable UI launcher and a QR image reader that is bound
per platform. Android uses the Photo Picker and ZXing; iOS uses the Photos picker and Vision, with
CIDetector when Vision fails or finds no code; desktop uses the FileKit open-file dialog, Skia from
Compose Desktop to decode PNG, JPEG and WebP, and ZXing. Android and the JVM share the ZXing code,
and FileKit is a desktop dependency only.

## Invariants

- On iOS the reader uses CIDetector when Vision fails or finds no code. Why: with Vision only, no
  code is found in a picked image on the simulator, so the iOS E2E test cannot pass. Source:
  measured: 2026-10-30. Enforced by: `ChooseQrImageE2eTest` "testAccountIsAddedFromPickedImage" on
  iOS.
- The desktop reader decodes PNG, JPEG and WebP. Why: the JDK image reader cannot read WebP.
  Source: user (criterion 3), external: JDK ImageIO. Enforced by: `JvmQrImageReaderTest` "png with
  a qr code is read", "webp with a qr code is read".
- FileKit is used only in desktop code. Why: Android and iOS use the pickers of the platform.
  Source: user (criterion 3). Enforced by: none.
- FileKit stays on the newest release that builds with the Compose and Kotlin versions of the
  project. Why: a newer release does not build. Source: user (this decision), external: FileKit.
  Enforced by: none.

## Left to code

The API of the launcher and of the reader, the decode calls and the size limit on each platform,
the source set that shares the ZXing code, the dependency container and the pinned version numbers.

## Alternatives

- Extend the camera module: no new module, but its scope grows past the camera.
- The reader in the platform module: ZXing moves into the platform module.
- `java.awt.FileDialog` on desktop: no new library, but own filter and threading code and weaker
  native dialogs on Linux.
- FileKit on all platforms: one picker API, not chosen by the user.
- Vision only on iOS: one reader, but Vision finds no code in a picked image on the simulator, so
  the iOS E2E test cannot pass.
- ImageIO with the TwelveMonkeys WebP plugin: a second new library.
- ImageIO only: no WebP.

## Consequences

- One new library, pinned until the project moves to the Compose and Kotlin versions that newer
  FileKit releases need.
- The iOS reader has two code paths.
- Store handlers test with a fake reader and a fake picked image.
- No E2E test picks a file on desktop, because the native dialog cannot be driven offscreen.
