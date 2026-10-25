#!/usr/bin/env bash
set -uo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"
source "$(dirname "${BASH_SOURCE[0]}")/android-emulator.sh"
source "$(dirname "${BASH_SOURCE[0]}")/../core/ui-test/camera/scripts/camera-relay.sh"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROBE_DIR="$ROOT_DIR/core/ui-test/camera/src/androidDeviceTest/probe/camera"

cd "$ROOT_DIR" || exit 1

if [[ -z "${ANDROID_SERIAL:-}" ]]; then
    trap 'stop_camera_relay; stop_emulator; release_device_lock' EXIT
    start_emulator || exit 1
else
    trap 'stop_camera_relay' EXIT
fi

adb logcat -c
start_camera_relay "$PROBE_DIR" "${E2E_GRPC_PORT:-$((E2E_EMULATOR_PORT + 3000))}" || exit 1
./gradlew :core:ui-test:camera:connectedAndroidDeviceTest -Pe2e.cameraProbe "$@"
status=$?
adb logcat -d -v raw -s CameraProbe:I
exit $status
