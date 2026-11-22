#!/usr/bin/env bash
set -uo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUNDLE_ID="by.overpas.mauth.mauth"
DERIVED_DATA="$ROOT_DIR/iosApp/build"

iphones="$(xcrun simctl list devices available | awk '
    /^-- iOS [0-9.]+ --$/ { version = $3; next }
    /^-- / { version = ""; next }
    version != "" && $1 == "iPhone" {
        match($0, /\([0-9A-F-]{36}\)/)
        print (index($0, "(Booted)") ? "booted" : "shutdown") "\t" version "\t" substr($0, RSTART + 1, 36)
    }
')"
UDID="$({
    grep '^booted' <<< "$iphones"
    grep '^shutdown' <<< "$iphones" | sort -s -t $'\t' -k2,2Vr
} | head -1 | cut -f3)"
if [[ -z "$UDID" ]]; then
    echo "No iPhone simulator is available. Install an iOS simulator runtime in Xcode > Settings > Components." >&2
    exit 1
fi

xcrun simctl boot "$UDID" 2>/dev/null || true
xcrun simctl bootstatus "$UDID" || exit 1
open "devices://device/open?id=$UDID" 2>/dev/null || open -a Simulator --args -CurrentDeviceUDID "$UDID"

xcodebuild build \
    -project "$ROOT_DIR/iosApp/iosApp.xcodeproj" \
    -scheme iosApp \
    -configuration Debug \
    -destination "platform=iOS Simulator,id=$UDID" \
    -derivedDataPath "$DERIVED_DATA" \
    || exit 1

xcrun simctl install "$UDID" "$DERIVED_DATA/Build/Products/Debug-iphonesimulator/mauth.app" || exit 1
exec xcrun simctl launch --console --terminate-running-process "$UDID" "$BUNDLE_ID"
