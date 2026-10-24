# Emulator camera image per test

Investigation, 2026-10-24. Question: can each Android E2E test choose the image that the emulator back
camera shows, without a reboot?

Setup: emulator 37.2.12, `system-images;android-36.1;google_apis_playstore;arm64-v8a`, the `e2e` AVD
from `scripts/android-emulator.sh`, headless (`-no-window -gpu lavapipe`), port 5584,
`-camera-back environment`, `environment.ini` written before boot.

## Answer

1. **Yes.** A gRPC call changes the image at run time, headless, in about 10 ms:
   `VirtualSceneService/reloadEnvironment` (re-reads `environment.ini`) or
   `EmulatorController/setEnvironment` (sends the keys). No reboot, no camera restart.
2. **The host must make the call.** Instrumentation runs in the app process, and the app has no
   `INTERNET` permission. The simplest reliable seam: the test writes a request to logcat, a host
   relay makes the gRPC call and acknowledges with a debug system property.
3. **The switch is immediate.** The first CameraX analysis frame with the new image arrived 10–62 ms
   after the request, before the acknowledgement reached the test in 47 of 48 switches (2 ms after
   it in one). No old frame arrived after an acknowledgement. The crop rule still holds.

## Findings

### 1. Mechanisms

| Mechanism | Result, headless | Notes |
|---|---|---|
| gRPC `android.emulation.control.incubating.VirtualSceneService/reloadEnvironment`, empty request | Works | Re-reads `<avd>/environment.ini`. gRPC status is 0 even when the image file is missing; only the response body tells: `08 01` (success) or empty. The binary has the message "Cannot reload, AVD didn't load environment.ini", so the AVD must boot with an `environment.ini`. |
| gRPC `android.emulation.control.EmulatorController/setEnvironment`, `map<string,string>` | Works | Also rewrites `environment.ini` on disk. The proto describes it as "environment background for AI glasses", but it drives the same scene. Needs hand-built protobuf. |
| Console `virtualscene-image wall\|table <file>` (`adb emu`, telnet 5584) | Accepted, no effect | Changes only posters of the 3D scene. The console has no command for `scene.mode` or image files. |
| `scene.mode = virtualscene` (3D room) with a poster | Works, unusable | The poster is small, at an angle and outside the crop; a QR on it is not readable without moving the scene camera (`rotateVirtualSceneCamera`). |

How to reach gRPC:

- A default boot has **no gRPC endpoint**. `adb emu grpc <port>` starts it at run time on
  127.0.0.1 with token auth.
- `-grpc <port>` alone binds to **all interfaces with no auth** (`[::]:8584, security: Insecure`).
  Do not use it. `-grpc <port> -grpc-use-token` binds to 127.0.0.1.
- In both safe modes the token is random (88 characters, not the console token) and is only in the
  discovery file, whose path `adb emu avd discoverypath` prints. In this session the emulator could
  write that file; an earlier sandboxed shell could not.
- `curl --http2-prior-knowledge` with `authorization: Bearer <token>` and a 5-byte gRPC frame is
  enough. No `grpcurl` or `protoc` is necessary:

```bash
printf '\0\0\0\0\0' | curl -s --http2-prior-knowledge -X POST \
    -H "content-type: application/grpc" -H "te: trailers" -H "authorization: Bearer $TOKEN" \
    --data-binary @- "http://127.0.0.1:$PORT/android.emulation.control.incubating.VirtualSceneService/reloadEnvironment" | xxd -p
```

### 2. Who can trigger the switch

- **The test process cannot open sockets.** Instrumentation runs as the app UID, and the app has no
  `INTERNET` permission: `run-as by.overpas.mauth nc 10.0.2.2 8584` fails with
  `socket: Operation not permitted`.
- **The shell UID can.** Through `UiAutomation.executeShellCommand`, `nc 10.0.2.2 5584` reaches the
  console and `nc -z 10.0.2.2 8584` reaches gRPC. But the console cannot change the image, and gRPC
  needs HTTP/2, which `nc` cannot speak in a maintainable way.
- **Chosen seam: logcat request, host relay, property acknowledgement.**
  1. The test logs `E2eCamera: <uuid> <image>`.
  2. The relay on the host reads `adb logcat -s E2eCamera:I`, checks that the name has no path and
     the file exists, rewrites `environment.ini` and calls `reloadEnvironment`.
  3. The relay runs `adb shell setprop debug.e2e.camera <uuid>:shown` (or `:failed`).
  4. The test polls `getprop debug.e2e.camera` every 20 ms through `UiAutomation`.

  The round trip took 44–108 ms. The relay ignored a request logged before it started, refused
  `../img/red.png` and reported a missing file as failed.
- Rejected alternatives:
  - `INTERNET` in a debug manifest plus a cleartext policy and an HTTP/2 client in the test: it
    changes the app under test, and the app is offline by design.
  - A content provider in the test APK's own process, which may hold `INTERNET`: no app change, but
    it needs an HTTP/2 client, a token handover and more code than the relay.
  - One Gradle run per image group: no device seam, but each group pays Gradle and install time.

### 3. Timing and crop

- **Analysis stream:** 640x480, rotation 90, 30 frames per second.
- **Black/white switches**, 4 runs × 12 switches, measured on the device:
  - first new analysis frame: 10–62 ms after the request;
  - relative to the acknowledgement: 2 ms after it at most, usually before it;
  - old frames after the acknowledgement: 0 in 48 switches.
- **QR switch:** zxing decoded the first analysis frame after the request, 88–117 ms after it.
  In the app, the scanner read a QR switched in while it was open; the demo E2E test that switches
  before the scanner opens passed in 2.5 s.
- **Crop rule still holds** after a run-time switch. The analysis frame of
  [a 100 px grid](emulator-camera-per-test/analysis-frame-grid.png) shows about x 0–505, y 263–938 of
  the 900x1200 image. The same QR at x 50–450 decodes on frame 0; at x 250–650 it does not decode in
  90 frames.

![Analysis frame of the grid image](emulator-camera-per-test/analysis-frame-grid.png)

## Recommended design

1. **Images:** keep all images in `androidApp/src/androidTest/camera/`. A test names one by file
   name. `back.png` stays the image at boot and the image between tests, so tests without a choice
   keep working, and the AVD always boots with an `environment.ini`.
2. **Script:** after `start_emulator`, `android-e2e-test.sh` calls
   `start_camera_relay "$CAMERA_DIR"` and stops it in its `EXIT` trap. Start the relay only for the
   emulator that the script owns, because the relay rewrites that AVD's `environment.ini`. With
   `ANDROID_SERIAL`, a test that selects an image then fails fast with "no reply".
3. **Test API:** a JUnit rule, `@get:Rule val backCameraImage = BackCameraImage("switch-b.png")`. It
   shows the image in `before()`, before `runE2eTest` starts the activity, and restores `back.png`
   in `after()`. Because no old frame arrives after the acknowledgement, the rule needs no wait.
4. **Test data:** give every QR image its own secret. The duplicate check uses the secret, and the
   database survives between tests. The first mixed run failed because five E2E tests leave
   accounts with `JBSWY3DPEHPK3PXP`, which the first `switch-b.png` also used.

Open points:

- `VirtualSceneService` is in the `incubating` package and can change in a later emulator.
  `EmulatorController/setEnvironment` is the fallback; it needs a small protobuf encoder in bash.
- The relay depends on the discovery file. If a sandbox blocks
  `~/Library/Caches/TemporaryItems/avd/running/`, the relay stops with an error.
- The iOS E2E tests are not covered. A same-named scenario on iOS needs its own mechanism.
- To adopt the design: move `BackCamera` and `BackCameraImage` into the regular `androidTest`
  sources, start the relay from `android-e2e-test.sh`, add tests for the relay in `scripts/tests/`
  (fake `adb` and `curl`, as `test_android_e2e.py` does), and update the testing conventions.

## Prototype on this branch

The prototype is opt-in. Default builds and the existing E2E tests do not change: without the
property, the `androidTest` classes contain no prototype class.

- `scripts/android-camera-relay.sh`: `start_camera_relay <dir> [port]`, `stop_camera_relay`,
  `show_camera_image <name>`.
- `scripts/android-camera-probe.sh`: boots the E2E emulator under the device lock, starts the relay
  and runs the prototype tests. Reproduce all numbers above with it.
- `androidApp/src/androidTest/cameraProbe/kotlin/`: compiled only with `-Pe2e.cameraProbe`.
  - `BackCamera`, `BackCameraImage`: the test side of the seam.
  - `SelectedCameraImageE2eTest`: the scanner adds "Switch B" from `switch-b.png`.
  - `CameraSwitchProbe`, `ProbeFrame`, `ProbeFrames`, `ProbeLifecycleOwner`: the measurements.
- `androidApp/src/androidTest/camera/`: `black.png`, `white.png`, `grid.png`, `switch-b.png`,
  `switch-b-centre.png`.

```bash
./scripts/android-camera-probe.sh
```

One run of all 9 existing E2E tests and the 2 prototype tests on one emulator passed (11 of 11,
47 s).
