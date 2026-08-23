#!/usr/bin/env bash
set -euo pipefail

DEVICE="${DEVICE:-iPhone 17 Pro}"
BUNDLE_ID="by.overpas.mauth.mauth"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

xcrun simctl boot "$DEVICE" 2>/dev/null || true
xcrun simctl bootstatus "$DEVICE"
xcrun simctl uninstall "$DEVICE" "$BUNDLE_ID" 2>/dev/null || true

xcodebuild test \
    -project "$PROJECT_DIR/iosApp/iosApp.xcodeproj" \
    -scheme iosAppUITests \
    -destination "platform=iOS Simulator,name=$DEVICE" \
    -only-testing:iosAppUITests \
    "$@"
