#!/usr/bin/env bash
set -uo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP_DIR="${APP_DIR:-.}"
APP_ID="${APP_ID:-by.overpas.mauth}"
if [[ "$APP_DIR" == "." ]]; then
    GRADLE_PROJECT=":androidApp"
else
    GRADLE_PROJECT=":${APP_DIR//\//:}:androidApp"
fi
RESULTS_DIR="$ROOT_DIR/$APP_DIR/.allure/android/results"
REPORTS_DIR="$ROOT_DIR/$APP_DIR/.allure/android/reports"

cd "$ROOT_DIR" || exit 1

# Clear old allure artifacts
rm -rf "$RESULTS_DIR" "$REPORTS_DIR"
mkdir -p "$RESULTS_DIR"
# Clear the app's data directory
adb shell pm clear "$APP_ID" > /dev/null 2>&1 || true
# Run tests
./gradlew "$GRADLE_PROJECT:connectedAndroidTest" -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true "$@"
status=$?
# Load allure artifacts
adb exec-out run-as "$APP_ID" tar -c -C "/data/data/$APP_ID/files" allure-results | tar -x -C "$RESULTS_DIR" --strip-components=1
# Generate allure report
allure generate "$RESULTS_DIR" -o "$REPORTS_DIR"

exit $status
