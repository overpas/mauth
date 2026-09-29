#!/usr/bin/env bash
source "$(dirname "${BASH_SOURCE[0]}")/../../../scripts/device-lock.sh"
cd "$(dirname "${BASH_SOURCE[0]}")/.." || exit 1
# Clear old allure artifacts
rm -rf .allure/android/results .allure/android/reports
# Clear the app's data directory
adb shell pm clear by.overpas.notes > /dev/null 2>&1 || true
# Run tests
./gradlew :androidApp:connectedAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true
# Load allure artifacts
mkdir -p .allure/android/results && adb exec-out run-as by.overpas.notes tar -c -C /data/data/by.overpas.notes/files allure-results | tar -x -C .allure/android/results --strip-components=1
# Generate allure report
allure generate .allure/android/results -o .allure/android/reports
