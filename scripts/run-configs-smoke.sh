#!/usr/bin/env bash
set -uo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/device-lock.sh"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

E2E_DEVICE_LOCK_HELD=1 python3 -m unittest discover -s "$ROOT_DIR/scripts/smoke" -v "$@"
