# Demo capture

- `android`: the fully qualified class of an Android E2E test, optionally with `#method`.
- `ios`: `iosAppUITests/<Class>/<testMethod>`.
- Record Android first, then iOS. Never run the emulator and the simulator at the same time,
  because the machine has not enough RAM for both.
- A "before" worktree needs `local.properties`.
