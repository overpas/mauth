# Quickstart: Validating Constitution Actualization

How to prove each slice of this feature works. Every functional requirement in
[spec.md](./spec.md) names a command; this guide runs them in the order the slices land.

## Prerequisites

- JDK 21 and the Android SDK, with `sdk.dir` set in `local.properties`. `ANDROID_HOME` on this
  machine points at `platform-tools` rather than the SDK root, so prefer `local.properties`.
- An Android emulator or device running, for the device and end-to-end suites.
- Xcode with an iOS simulator, for the iOS end-to-end suite.

## Step 0 — Capture the baseline before changing anything

Behaviour preservation is FR-015, and it can only be shown against a green starting point.

```bash
./gradlew allTests
./gradlew koverVerify
./scripts/android-e2e-test.sh
./scripts/ios-e2e.sh
```

Record which of these pass. A suite that is already failing cannot be evidence that behaviour was
preserved, so either fix it first or state plainly in the completion report that it was already
failing and what that leaves unverified.

## Step 1 — Secrets (US1, FR-001 to FR-003)

```bash
./gradlew :core:db:allTests      # unreadable stored row is excluded, not thrown on
./gradlew :core:otp:allTests     # Secret compares by content and prints no bytes
grep -n 'allowBackup' androidApp/src/main/AndroidManifest.xml
```

**Expected**: both suites pass, including a new `core:db` test that maps a row whose type or
algorithm is not recognised and asserts the list keeps every other entry. `allowBackup` reads
`false`.

**End-to-end check for FR-001**, on a connected device:

```bash
./gradlew :androidApp:installDebug
adb shell bmgr backupnow by.overpas.mauth
```

**Expected**: the backup manager reports that the package does not participate in backup.

## Step 2 — Module documentation (US2, FR-004, FR-005)

```bash
for m in shared core/* androidApp desktopApp \
         feature/otp feature/otp/tags feature/otp/ui-test \
         feature/main-menu feature/main-menu/tags feature/main-menu/ui-test \
         feature/add/manual feature/add/manual/tags feature/add/manual/ui-test; do
  [ -f "$m/README.md" ] || echo "missing: $m"
done
```

**Expected**: no output — all 20 modules covered. Then read each README and confirm it is one to
five sentences, states who calls the module, and lists no files. The two to read most carefully are
`core/platform/README.md` and `core/arch/README.md`, which must draw an explicit boundary, because
the audit could not judge their breadth without one.

## Step 3 — Visibility (US3, FR-006, FR-007)

```bash
./gradlew build
./gradlew allTests
```

**Expected**: both pass. This is the whole check — a declaration narrowed to `internal` that another
module needs fails compilation, and the fix is to leave that one public and correct
[contracts/module-surfaces.md](./contracts/module-surfaces.md).

## Step 4 — Names, comments and seams (US4, FR-008 to FR-011)

```bash
grep -rn --include='*.kt' -E '(^|[^:])//|/\*|TODO\(' \
  shared/src core/*/src feature/*/src feature/*/*/src androidApp/src desktopApp/src \
  | grep -v '/commonTest/\|/uiTest/\|/jvmTest/\|/androidTest/\|/androidHostTest/'
./gradlew build
./gradlew allTests
```

**Expected**: the grep prints nothing. It currently prints thirteen lines — one comment block on
`CounterInputSanitizer` and twelve placeholders across the two preview components — so it is a real
before-and-after check, not a formality.

## Step 5 — Ownership (US5, FR-012)

```bash
./gradlew :core:otp:allTests
./gradlew :feature:add:manual:allTests
./gradlew :shared:jvmTest
```

**Expected**: all pass. To confirm the rules really moved, change the counter bounds in
`CounterValidator` and rerun — the message the UI shows must follow without any edit outside that
file. Changing a byte of a secret must change `HotpConfig` equality without any edit outside
`Secret`.

## Step 6 — Coverage (US6, FR-013)

```bash
./gradlew allTests
./gradlew koverVerify
./gradlew koverHtmlReport   # report at build/reports/kover/
```

**Expected**: `koverVerify` passes at or above 80% line coverage. Each new test must fail against
the old behaviour — revert the construct under test and confirm the test goes red before accepting
it, per Principle VIII.

## Step 7 — Whole-feature acceptance (FR-014, FR-015)

```bash
./gradlew build          # no new warning
./gradlew allTests
./gradlew koverVerify
./scripts/android-e2e-test.sh
./scripts/ios-e2e.sh
```

**Expected**: everything that passed in Step 0 passes again, and `./gradlew build` prints no warning
that Step 0 did not. The end-to-end suites are the evidence for FR-015: they drive the installed
app, so a green run means no behaviour a user can see has changed.

Report any suite that did not run, and why, rather than omitting it. Principle IX treats a claim of
completion without the command's output as a guess.
