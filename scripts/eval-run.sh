#!/usr/bin/env bash
set -uo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RUNNER_DIR="$PROJECT_DIR/eval/runner"
RESOURCES_DIR="$RUNNER_DIR/src/commonMain/resources"
HOST="$(uname -s)-$(uname -m)"

case "$HOST" in
    Darwin-arm64) TASK_TARGET="MacosArm64"; BIN_TARGET="macosArm64" ;;
    Linux-aarch64) TASK_TARGET="LinuxArm64"; BIN_TARGET="linuxArm64" ;;
    Linux-x86_64) TASK_TARGET="LinuxX64"; BIN_TARGET="linuxX64" ;;
    *) echo "Unsupported host: $HOST" >&2; exit 1 ;;
esac

REPETITIONS="$(sed -n 's/^repetitions=//p' "$RESOURCES_DIR/config.properties")"

"$PROJECT_DIR/gradlew" -p "$PROJECT_DIR" ":eval:runner:linkDebugExecutable$TASK_TARGET" || exit 1

exec "$RUNNER_DIR/build/bin/$BIN_TARGET/debugExecutable/runner.kexe" \
    --project "$PROJECT_DIR" \
    --golden-set "$RESOURCES_DIR/golden_set.json" \
    --repetitions "$REPETITIONS" \
    --output "$RUNNER_DIR/build/eval" \
    --baseline "$RUNNER_DIR/baseline.csv" \
    "$@"
