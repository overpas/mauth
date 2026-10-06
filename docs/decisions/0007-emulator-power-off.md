# 0007. Emulator power-off instead of a hard kill

- Status: accepted
- Date: 2026-10-07

## Context

The gate runner and the demo capture boot a cold AVD (`-no-snapshot-load -no-snapshot-save`) and
stopped it with `adb emu kill` right after the tests. The hard kill loses recent guest writes: the
next boot did not know the app package, but the app database survived, and Allure files were
truncated to 0 bytes. The Android e2e script ignored the failed `pm clear`, so the next test started
with stale data.

## Decision

The emulator is stopped with `adb shell sync`, then `adb shell reboot -p`. The emulator process
exits about 2 s after the guest powers off, and the guest writes survive. `emu kill` and then a
signal to the process group are fallbacks after a timeout. The stop also waits until `adb devices`
no longer lists the serial, because adb keeps it as `offline` for about a second and the next boot
then looks like the old device.

The Android e2e script installs the app when `pm path` does not find it, so `pm clear` always wipes
leftover data, and stops when `pm clear` fails.

## Alternatives

- `sync` and `emu kill`: keeps the synced files, but system_server gets no chance to write the state it holds in memory.
- `adb uninstall` when `pm clear` fails: does nothing for a package that the device does not know,
  and leftover data stays.
- Fail when `pm clear` fails, without an install: fails on every device that never had the app.

## Consequences

A clean stop takes a few seconds more than a hard kill. The first e2e run on a device without the
app runs one more Gradle task to install it.
