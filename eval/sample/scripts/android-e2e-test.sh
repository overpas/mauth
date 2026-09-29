#!/usr/bin/env bash
APP_DIR=eval/sample APP_ID=by.overpas.notes exec "$(dirname "${BASH_SOURCE[0]}")/../../../scripts/android-e2e-test.sh" "$@"
