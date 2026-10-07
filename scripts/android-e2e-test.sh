#!/usr/bin/env bash
set -uo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP_DIR="${APP_DIR:-.}"
APP_ID="${APP_ID:-by.overpas.mauth}"
BOOT_TIMEOUT="${BOOT_TIMEOUT:-300}"
if [[ "$APP_DIR" == "." ]]; then
    GRADLE_PROJECT=":androidApp"
else
    GRADLE_PROJECT=":${APP_DIR//\//:}:androidApp"
fi
RESULTS_DIR="$ROOT_DIR/$APP_DIR/.allure/android/results"
REPORTS_DIR="$ROOT_DIR/$APP_DIR/.allure/android/reports"

cd "$ROOT_DIR" || exit 1

boot_id() {
    adb shell cat /proc/sys/kernel/random/boot_id 2>/dev/null | tr -d '\r'
}

wait_for_boot() {
    local deadline=$((SECONDS + BOOT_TIMEOUT))
    until [[ "$(adb get-state 2>/dev/null)" == "device" && "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
        if ((SECONDS >= deadline)); then
            echo "The device did not finish booting in $BOOT_TIMEOUT s" >&2
            return 1
        fi
        sleep 1
    done
}

# Clear old allure artifacts
rm -rf "$RESULTS_DIR" "$REPORTS_DIR"
mkdir -p "$RESULTS_DIR"
# Clear the app's data directory
if ! adb shell pm path "$APP_ID" > /dev/null 2>&1; then
    ./gradlew "$GRADLE_PROJECT:installDebug" || exit 1
fi
initial_boot_id="$(boot_id)"
if ! adb shell pm clear "$APP_ID" > /dev/null 2>&1; then
    echo "Could not clear the data of $APP_ID" >&2
    exit 1
fi
if [[ -n "$initial_boot_id" ]]; then
    for _ in 1 2 3 4 5; do
        sleep 1
        [[ "$(boot_id)" == "$initial_boot_id" ]] || break
    done
    wait_for_boot || exit 1
fi
# Run tests
./gradlew "$GRADLE_PROJECT:connectedAndroidTest" -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true "$@"
status=$?
# Load allure artifacts
adb exec-out run-as "$APP_ID" tar -c -C "/data/data/$APP_ID/files" allure-results | tar -x -C "$RESULTS_DIR" --strip-components=1
# Generate allure report
allure generate "$RESULTS_DIR" -o "$REPORTS_DIR"

exit $status
