# Phase 0 Research: Constitution Actualization

Nine decisions this plan rests on. Each was settled by reading the code, not by preference. Two
reverse what the audit assumed, and both make the work smaller.

## 1. How the secret store leaves the backup

**Decision**: Set `android:allowBackup="false"` on the `<application>` element in
`androidApp/src/main/AndroidManifest.xml`.

**Rationale**: The app declares no permission and one exported activity, which is its launcher. The
only route by which the plaintext store leaves the device today is the platform backup, which
`allowBackup="true"` currently permits. Turning the flag off closes every backup transport at once —
`adb backup`, Auto Backup, and Backup-to-Device — and is the smallest change that stops the gap from
deepening while encryption stays out of scope.

**Alternatives considered**: `android:dataExtractionRules` with a rule excluding the database file
keeps backup on for the rest of the app data. Rejected because the app has no other data worth
backing up, so the rule would carry a maintenance cost for no user benefit, and an exclusion that
names a file drifts when the file is renamed. `android:fullBackupContent` is the pre-API-31 form of
the same idea and would have to be maintained alongside it.

## 2. What a stored entry that the app cannot read does

**Decision**: `OtpEntryMapper.map(OtpEntry)` returns `OtpInfo?`, returning `null` when the stored
type or algorithm is not one the app recognises. `SqliteOtpDb` changes `map(mapper::map)` to
`mapNotNull(mapper::map)` in both `all()` and `getAll()`.

**Rationale**: Principle XI names a stored row as untrusted input. Today `OtpType.valueOf` and
`HashingAlgorithm.valueOf` throw on an unrecognised string, and because `all()` maps the whole list
inside a `Flow`, one bad row denies the user every entry they hold. Returning `null` and filtering
puts the validation in the mapper, which owns the translation, and leaves the store's contract
unchanged for every valid row.

**Alternatives considered**: A sealed result type carrying the reason, surfaced to the user as a
corrupt-entry row. Rejected under Principle IV — the database is app-private, so an unreadable row
can only arise from a defect in this app, and building a user-facing report for it is a feature with
no live second caller. The spec's acceptance scenario was corrected from "reports that entry" to
"excludes that entry" to match, rather than leaving the spec describing work this plan does not do.

## 3. The shape of the secret type

**Decision**: Add `Secret` to `core:otp` as an ordinary class wrapping a `ByteArray`, with
`equals`/`hashCode` delegating to `contentEquals`/`contentHashCode`, a `toString` that prints no
bytes, and defensive copies on the way in and on the way out. `OtpConfig.key: ByteArray` becomes
`OtpConfig.secret: Secret`, and `HotpConfig` and `TotpConfig` drop their hand-written
`equals`/`hashCode` in favour of the ones `data class` generates.

**Rationale**: Both configurations re-implement the same comparison for the same reason — a raw
`ByteArray` compares by identity — which is exactly the "must change together for the same reason"
test Principle V sets. A type that owns its equality removes both copies. The defensive copies serve
Principle III: a `ByteArray` handed out unwrapped is published mutable state. The redacting
`toString` serves Principle XI, because `HotpConfig` and `TotpConfig` are data classes whose
generated `toString` prints every property, and any of them reaching an error message would print
the secret.

**Alternatives considered**: `@JvmInline value class Secret(val bytes: ByteArray)`. Rejected because
a value class delegates `equals` to the underlying value, which for `ByteArray` is identity — the
very defect being fixed — and overriding `equals` in a value class is not a settled Kotlin feature.
Also rejected: leaving `key: ByteArray` and extracting a shared comparison helper, which leaves the
invalid state representable and the invariant outside the type.

**Naming**: the field is renamed `key` to `secret`. The stored column, `SecretValidator` and
`SecretError` already call this concept a secret; `key` is a second word for it, which Principle I
says must be corrected on sight.

## 4. Removing the three validator abstractions under Metro

**Decision**: Delete the `NameValidator`, `SecretValidator` and `CounterValidator` interfaces. Each
nested `Impl` becomes the top-level class under the interface's old name, keeps `@Inject`, and drops
`@ContributesBinding`. The three handlers that take a validator, and the six tests that build one,
change only in that `Validator.Impl()` becomes `Validator()`.

**Rationale**: Each interface has one implementation, no fake, and no caller outside the module, so
Principle IV's check fails on all three counts. Metro constructor-injects an `@Inject`-annotated
class without an explicit binding, so removing the interface removes the `@ContributesBinding` and
nothing else. All three are already `internal`, so Principle III's interface exception does not
apply.

**Verification point**: the graph must still generate. If Metro turns out to require the binding,
the fallback is to keep the class and add an explicit provider, not to restore the interface.

**Not changed**: `IdGenerator` keeps its interface. A UI-test fake in
`feature/add/manual/src/uiTest/` is its second implementation, which Principle IV accepts.

## 5. The `RootChildFactory` casts (simpler than the audit assumed)

**Decision**: Change the four declarations that read `RootChildFactory<Any>` to
`RootChildFactory<DefaultRootComponent.Config>`. Both unchecked casts then disappear on their own.

**Rationale**: The audit read this as a variance problem needing an `in` or `out` parameter. It is
not. `RootChildFactory`, `RootGraphProviders`, `RootDependencies` and `Config` are all `internal` in
`:shared`, and `RootGraphProviders.rootNavigator` already names
`StackNavigation<DefaultRootComponent.Config>` explicitly in the same signature. Nothing forces the
`Any`; naming the real type at the four declaration sites makes both `as RootChildFactory<Any>`
casts unnecessary, in `di/AppGraphProviders.kt:20` and `uiTest/FakeDefaultRootChildFactory.kt:32`.

**Alternatives considered**: declaration-site `in Config` variance. It would work, but it is a
larger change that keeps a type parameter no caller varies over.

## 6. Where the counter range lives

**Decision**: `CounterError.OutOfRange` becomes `data class OutOfRange(val min: Long, val max: Long)`.
`CounterValidator` keeps the bounds as private constants and puts them into the error it returns.
`CounterError.text` in `ui/AddManualComponents.kt` reads `error.min` and `error.max` instead of
`CounterValidator.MIN_COUNTER` and `CounterValidator.MAX_COUNTER`, and drops its import of the
validator.

**Rationale**: Principle II says a rule must not be restated at a call site. The validator owns the
permitted range; the UI currently reaches across the boundary to format a message about it, so
changing the range means editing both. Carrying the bounds on the error gives the rule one home and
leaves the UI with nothing to know.

## 7. What replaces the removed prose

**Decision**: Delete the fourteen-line block on `CounterInputSanitizer` and add nothing in its place.

**Rationale**: Principle X forbids the comment and Principle I says a declaration needing prose must
be renamed or split. Neither applies here, because the knowledge already exists elsewhere:
`CounterInputSanitizerTest` has nineteen cases whose names state precisely what the paragraphs
state — `several leading zeroes are absorbed`, `digits separated by a space are discarded`,
`empty input empties the field`, `decimal fraction is discarded`. The block duplicates the test
suite. The rationale it carries belongs in the change description, which is where the constitution
puts a reason.

## 8. The twelve unimplemented placeholders

**Decision**: Replace every `TODO("Not yet implemented")` in `PreviewAddManualComponent` (eleven) and
`PreviewMainMenuComponent` (one) with an empty body.

**Rationale**: These are preview stubs whose only job is to satisfy the component interface so a
`@Preview` can render. They have nothing to do, and an empty body says so; `TODO` says work is
outstanding and Principle X forbids one that no tracked issue covers. An empty body also stops a
preview from crashing if a control is clicked in an interactive preview.

## 9. Where the `core:design` tests go (simpler than the audit assumed)

**Decision**: Add `core/design/src/uiTest/`. No build change is needed beyond the two test
dependencies.

**Rationale**: The audit reported that `core:design` has no test source set. In fact
`core/design/build.gradle.kts` applies `kmp-compose-lib`, which already wires `commonTest`,
`uiTest`, `androidHostTest`, `androidDeviceTest` and `jvmTest`; the module simply has no test files.
`EnumDropdownField` and `ValidatedTextField` are composables, so `src/uiTest/` is their home per the
project's test-placement rule. The module needs `implementation(projects.core.uiTest)` and
`implementation(libs.ultron.compose)` on `commonTest`, because `:core:ui-test` takes Ultron as
`implementation`.

**Note**: both composables already take their test tag as a parameter, so the tests supply their own
tags and no `tags` module is needed for `core:design`.

## Handler naming

**Decision**: Rename all eleven handlers in `feature/add/manual/.../handlers/` from
`On<Event>IntentHandler` to `On<Event>Handler`, and spell `Props` as `Properties` throughout.

**Rationale**: Two of the eleven — `OnHashingAlgorithmChangeIntentHandler` and
`OnAdditionalPropsClickIntentHandler` — are six words, over Principle I's five-word class range.
Renaming only those two would leave one concept named two ways. Dropping `Intent` from all eleven
fixes both, removes a suffix that restates the `IntentHandler` type they implement, and matches
`ComputeOtpHandler` in `feature:otp`, which already uses the bare form for an action handler. `Props`
is an invented abbreviation, which Principle I forbids; the state field beside it is already
`showAdditionalProperties`.
