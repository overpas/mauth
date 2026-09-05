# Validation: Synchronize Codex definitions

## Prerequisites

Work in the isolated `005-sync-codex-definitions` worktree with Python 3.9+, uv, the Claude definitions, and the mapping file. Use temporary project copies for destructive scenarios; real project generation is the final implementation task.

## CLI scenarios

Run `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` and `uv run --python /usr/bin/python3 --with pyyaml --with tomli python -m unittest discover -s scripts/tests`. Expected results cover the three mappings and edited mapping data, deletion/rename/Codex-only definitions, preflight failure immutability, dry-run reports, preserved resources, repeat timestamps, valid output formats, and reviewer restrictions.

Run `uv run --with pyyaml python scripts/convert-claude.py --dry-run`, then `uv run --with pyyaml python scripts/convert-claude.py`, then repeat the dry run. The final preview must show only unchanged output paths plus the known reviewer allowlist warning, with no created, updated, or deleted paths.

## Constitution gate

Product engineer uses the `gradle-run` skill wrapper for `./gradlew allTests` and `./gradlew koverVerify`, then runs `./scripts/android-e2e-test.sh` and `./scripts/ios-e2e.sh` sequentially. Shut down and confirm each device platform before starting the other, record all four results and warnings, and report failures or unrun suites without claiming success.

## Delivery evidence

After all coder tasks, run converge and repeat coder repair plus converge until Converged; analyze must already have run before implementation. Product engineer records stage and command evidence in this feature directory after review, commits intended files, and uses `git status --porcelain` plus `git log --oneline` and the branch diff to prove a clean, committed, unmerged branch without original-checkout edits or changes to completed feature records.
