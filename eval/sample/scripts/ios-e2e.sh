#!/usr/bin/env bash
APP_DIR=eval/sample BUNDLE_ID=by.overpas.notes exec "$(dirname "${BASH_SOURCE[0]}")/../../../scripts/ios-e2e.sh" "$@"
