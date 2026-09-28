#!/usr/bin/env bash
source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"
# Clear old allure artifacts
rm -rf .allure/android/results .allure/android/reports
# Clear the app's data directory
adb shell pm clear by.overpas.mauth > /dev/null 2>&1 || true
# Run tests
./gradlew :androidApp:connectedAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true
# Load allure artifacts
mkdir -p .allure/android/results && adb exec-out run-as by.overpas.mauth tar -c -C /data/data/by.overpas.mauth/files allure-results | tar -x -C .allure/android/results --strip-components=1
# Generate allure report
allure generate .allure/android/results -o .allure/android/reports
