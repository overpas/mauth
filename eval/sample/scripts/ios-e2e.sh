#!/usr/bin/env bash
set -uo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/../../../scripts/device-lock.sh"

DEVICE="${DEVICE:-iPhone 17 Pro}"
BUNDLE_ID="by.overpas.notes"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RESULTS_DIR="$PROJECT_DIR/.allure/ios/results"
REPORTS_DIR="$PROJECT_DIR/.allure/ios/reports"

# Clear old allure artifacts
rm -rf "$RESULTS_DIR" "$REPORTS_DIR"
mkdir -p "$RESULTS_DIR"

xcrun simctl boot "$DEVICE" 2>/dev/null || true
xcrun simctl bootstatus "$DEVICE"
xcrun simctl uninstall "$DEVICE" "$BUNDLE_ID" 2>/dev/null || true

xcodebuild test \
    -project "$PROJECT_DIR/iosApp/iosApp.xcodeproj" \
    -scheme iosAppUITests \
    -destination "platform=iOS Simulator,name=$DEVICE" \
    -resultBundlePath "$RESULTS_DIR/e2e.xcresult" \
    -only-testing:iosAppUITests \
    "$@"
status=$?

# Generate allure report
allure generate "$RESULTS_DIR/e2e.xcresult" -o "$REPORTS_DIR"

exit $status
