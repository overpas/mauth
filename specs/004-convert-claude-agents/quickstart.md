# Quickstart: Validate Claude conversion

## Prerequisites and CLI checks

Use Python 3.9 or later with `uv` available. The commands below supply parser dependencies without modifying global settings.

```bash
uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests
uv run --with pyyaml python scripts/convert-claude.py --help
uv run --with pyyaml python scripts/convert-claude.py --dry-run
```

The CLI suite generates files only inside temporary project copies and parses TOML and YAML there. It covers all present definitions, preserved resources and source files, role links, model inheritance, reviewer restrictions, repeat runs, changed outputs, dry runs, invalid inputs, and destination safety.

## Project gates

Use the installed `gradle-run` skill wrapper for `./gradlew allTests` and `./gradlew koverVerify`, and record each command's result in `verification.md`. Then run device suites sequentially, shutting down the Android emulator before starting the iOS simulator.

```bash
./scripts/android-e2e-test.sh
./scripts/ios-e2e.sh
```

## Delivery checks

```bash
git diff main -- .claude AGENTS.md CLAUDE.md .codex/config.toml
git status --porcelain
git log main..HEAD --oneline
```

The protected-path diff and final status are empty, and the branch log contains committed feature work. Record failures and suites that did not run; do not describe partial verification as a pass.
