# ScannerViewfinder
The live camera area of a scan screen: the picture dimmed around a clear square window with corner marks, a hint under it, and room for one message at the top.

**Provide** `feed` (the camera preview: a `<video>` on the web, the platform's preview view natively; it fills the area), `hint` (one sentence that says what to point at: "Point the camera at the QR code the site shows"), and optionally `found` (true for the moment a usable code is in the window), `size` (the window's side, default 248px), `aria-label` (default "Camera") and `children` (one `Banner` for a code that could not be used, or for a camera or save failure).

**Behaviour** — it always draws with the Night tokens (`data-theme="dark"` on its root), whatever the app's theme, because it sits on a camera picture: `scrim` dims outside the window, the corner marks are 2px `ink` strokes with `radius-lg` corners, the hint is `body` in `ink`. Without a picture yet it shows `surface-sunken`. When a usable code is found the marks turn `success` and the screen moves on at once; the person does nothing. A code that cannot be used leaves the camera running and puts a `Banner` (`warning` for a code that is not an account, `info` for one already added) at the top edge, edge to edge, until a code with another result is read; the same code read again does not show its message again. A camera that cannot start keeps `surface-sunken` with a `warning` Banner ("The camera can't start."), and a save that fails keeps the camera running with a `warning` Banner ("Couldn't save this account."). There is no moving scan line: nothing depends on motion, and the hint says what to do.

**Use it** for every camera scan, full width under the screen's top bar, with the top bar and any bottom action in Night tokens too. The screen keeps its torch as a `secondary` `IconButton` with the `torch` icon and `aria-pressed`, hidden on a device with no torch, and a full-width `secondary` Button to go the manual way.

**Platform** — on Android the preview is CameraX `PreviewView`, on iOS `AVCaptureVideoPreviewLayer`; both keep this overlay drawn on top, so the two apps look alike. Ask for the camera only after the person chose to scan. Without camera access the scanner does not open: a `Sheet` on the screen the person came from says so, with "Enter manually" and "Open settings".

**Don't** add a second window, tint the picture with `ember`, show a spinner while looking (looking is the normal state), put text over the window, or show success only as colour: the list and its "Account added" toast confirm it.

Tokens: Night `scrim`, `surface-sunken`, `ink`, `success`, `radius-lg`, `space-6`, the `body` type style, `duration-base`, `ease-standard`.
