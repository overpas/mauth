#!/usr/bin/env bash
source "$(dirname "${BASH_SOURCE[0]}")/../../../scripts/device-lock.sh"
SAMPLE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$SAMPLE_DIR/../.." || exit 1
# Clear old allure artifacts
rm -rf "$SAMPLE_DIR/.allure/android/results" "$SAMPLE_DIR/.allure/android/reports"
# Clear the app's data directory
adb shell pm clear by.overpas.notes > /dev/null 2>&1 || true
# Run tests
./gradlew :eval:sample:androidApp:connectedAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true
# Load allure artifacts
mkdir -p "$SAMPLE_DIR/.allure/android/results" && adb exec-out run-as by.overpas.notes tar -c -C /data/data/by.overpas.notes/files allure-results | tar -x -C "$SAMPLE_DIR/.allure/android/results" --strip-components=1
# Generate allure report
allure generate "$SAMPLE_DIR/.allure/android/results" -o "$SAMPLE_DIR/.allure/android/reports"
