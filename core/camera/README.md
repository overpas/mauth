# core:camera

Holds the platform camera for scanning QR codes: the `QrCameraPreview` composable, which shows the
live picture and reports the text of the first QR code it reads, and the
`rememberCameraPermissionRequest` launcher, which shows the system prompt for camera access.

Android uses CameraX and the ZXing core decoder. iOS uses AVFoundation. Desktop has no camera, so
the preview reports a camera error and the prompt reports a denial. The picture stays in memory: the
module records, keeps and sends nothing. The module decides nothing about the text that it reads.
