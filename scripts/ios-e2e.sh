#!/usr/bin/env bash
set -uo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"

DEVICE="${DEVICE:-iPhone 17 Pro}"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP_DIR="${APP_DIR:-.}"
BUNDLE_ID="${BUNDLE_ID:-by.overpas.mauth.mauth}"
PROJECT_DIR="$ROOT_DIR/$APP_DIR"
RESULTS_DIR="$PROJECT_DIR/.allure/ios/results"
REPORTS_DIR="$PROJECT_DIR/.allure/ios/reports"

# Clear old allure artifacts
rm -rf "$RESULTS_DIR" "$REPORTS_DIR"
mkdir -p "$RESULTS_DIR"

xcrun simctl boot "$DEVICE" 2>/dev/null || true
UDID="$(xcrun simctl list devices booted | awk -v name="    $DEVICE (" 'index($0, name) == 1 { match($0, /\([0-9A-F-]{36}\)/); print substr($0, RSTART + 1, 36); exit }')"
xcrun simctl bootstatus "$UDID"
xcrun simctl uninstall "$UDID" "$BUNDLE_ID" 2>/dev/null || true

xcodebuild test \
    -project "$PROJECT_DIR/iosApp/iosApp.xcodeproj" \
    -scheme iosAppUITests \
    -destination "platform=iOS Simulator,id=$UDID" \
    -resultBundlePath "$RESULTS_DIR/e2e.xcresult" \
    -only-testing:iosAppUITests \
    "$@"
status=$?

# Generate allure report
allure generate "$RESULTS_DIR/e2e.xcresult" -o "$REPORTS_DIR"

exit $status
