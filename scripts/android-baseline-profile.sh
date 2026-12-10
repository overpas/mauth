#!/usr/bin/env bash
set -uo pipefail
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

case "${1:-}" in
    generate)
        tasks=(:androidApp:generateBaselineProfile)
        ;;
    benchmark)
        tasks=(:androidApp:baseline-profile:connectedBenchmarkQaAndroidTest)
        ;;
    *)
        echo "Usage: $0 generate|benchmark" >&2
        exit 2
        ;;
esac
shift

source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"
source "$(dirname "${BASH_SOURCE[0]}")/android-emulator.sh"

cd "$ROOT_DIR" || exit 1

if [[ -z "${ANDROID_SERIAL:-}" ]]; then
    trap 'stop_emulator; release_device_lock' EXIT
    start_emulator || exit 1
fi

./gradlew "${tasks[@]}" "$@"
