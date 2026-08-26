#!/usr/bin/env bash
# Clear old allure artifacts
rm -rf .allure/results .allure/reports
# Clear the app's data directory
adb shell pm clear by.overpas.mauth > /dev/null 2>&1 || true
# Run tests
./gradlew :androidApp:connectedAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true
# Load allure artifacts
mkdir -p .allure/results && adb exec-out run-as by.overpas.mauth tar -c -C /data/data/by.overpas.mauth/files allure-results | tar -x -C .allure/results --strip-components=1
# Generate allure report
allure generate .allure/results -o .allure/reports
