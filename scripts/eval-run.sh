#!/usr/bin/env bash
set -uo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
HOST="$(uname -s)-$(uname -m)"

case "$HOST" in
    Darwin-arm64) TARGET="MacosArm64" ;;
    Linux-aarch64) TARGET="LinuxArm64" ;;
    Linux-x86_64) TARGET="LinuxX64" ;;
    *) echo "Unsupported host: $HOST" >&2; exit 1 ;;
esac

"$PROJECT_DIR/gradlew" -p "$PROJECT_DIR" ":eval:runner:runDebugExecutable$TARGET" "$@"
