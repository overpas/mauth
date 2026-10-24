#!/usr/bin/env bash
set -uo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"
source "$(dirname "${BASH_SOURCE[0]}")/android-emulator.sh"
source "$(dirname "${BASH_SOURCE[0]}")/android-camera-relay.sh"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP_ID="by.overpas.mauth"
CAMERA_DIR="$ROOT_DIR/androidApp/src/androidTest/camera"
PROBE_TESTS="by.overpas.mauth.e2e.camera.CameraSwitchProbe,by.overpas.mauth.e2e.SelectedCameraImageE2eTest"

cd "$ROOT_DIR" || exit 1

if [[ -z "${ANDROID_SERIAL:-}" ]]; then
    trap 'stop_camera_relay; stop_emulator; release_device_lock' EXIT
    start_emulator || exit 1
else
    trap 'stop_camera_relay' EXIT
fi

if adb shell pm path "$APP_ID" > /dev/null 2>&1; then
    adb shell pm clear "$APP_ID" > /dev/null 2>&1
fi
adb logcat -c
start_camera_relay "$CAMERA_DIR" "${E2E_GRPC_PORT:-$((E2E_EMULATOR_PORT + 3000))}" || exit 1
./gradlew :androidApp:connectedAndroidTest -Pe2e.cameraProbe \
    "-Pandroid.testInstrumentationRunnerArguments.class=$PROBE_TESTS" "$@"
status=$?
adb logcat -d -v raw -s CameraProbe:I
exit $status
