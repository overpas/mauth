# Add account manually: plan (live validation)

## References

- Business spec: docs/features/add-account-manually/business-spec.md (AC 4, 8 to 12, 15, 18 and
  the "Design" notes are the corrected behavior).
- Technical design: docs/features/add-account-manually/tech-design.md
- Decisions: docs/decisions/0013-saved-input-for-process-death.md. Obey 0011 (Flatbird standalone
  theme: feature UI never reads `MaterialTheme`, looks live in `:core:design`).
- Design: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (row "Add account manually"),
  https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird). Offline copies:
  `docs/features/add-account-manually/flatbird/screens/AddEmpty.dc.html` (disabled Save and its
  line), `flatbird/guidelines/`, `docs/features/accounts-search/flatbird/tokens.json`.

## Approach

The branch starts from the accepted `add-account-manually` work. Change only the validation and
save behavior; keep the Flatbird look, the components, the fields, the reveal, the disclosure, the
secret normalization, the store-error banner and the saved input (ADR 0013).

Paths below are relative to `feature/add/manual/src/` (package `by.overpas.mauth.feature.add.manual`)
unless they start with a module path.

Store, live checks:
- `OnNameChangeHandler` dispatches the name and the error of `NameValidator` (as on `develop`).
- `SecretValidator` returns `Empty`, `InvalidBase32` (a character that is not Base32 after the
  normalization) or the new `SecretError.Incomplete` (only Base32 characters, but the decode
  fails). `OnSecretChangeHandler` dispatches the secret and, at once, `Empty` or `InvalidBase32` or
  no error. For `Incomplete` it dispatches no error and forwards a new store `Action` (for example
  `Action.CheckSecretLength(secret)`); its `ActionHandler` waits 1 second and dispatches
  `Incomplete` only when `state.secret` is still that secret. This is the stale-check pattern of
  the accounts notification expiry; there is no job cancellation. The store gets an `Action` type
  and the executor factory gets the action handlers.
- The counter has no error: an edit that clears it gives 0, and the field drops a digit that would
  make it larger than 2147483647. `CounterInputSanitizer` does both (empty → 0, a value that
  `CounterValidator` rejects → `Discarded`). The counter becomes non-null `Long` in the store state,
  the intent, `AddManualFieldEditing`, `AddManualState` and `AddManualSavedInput`.
  `counterError`, `CounterErrorChanged`, `AdditionalPropertiesShown`, the counter error line and
  its tag, `CounterError.Empty` and the two counter error strings go away. `CounterValidator` stays
  as the range rule of the sanitizer.
- `OnTypeChangeHandler` only dispatches the type.
- Save enablement: the store state gets `isSaveEnabled`, set after each name, secret, type or
  counter change from `AddManualValidator` over the current values (not from the shown errors, so
  a key in its 1 second pause keeps Save disabled). Default `false`, also after a restore.
- `OnSaveClickHandler`: no checks that dispatch errors and no `InvalidFields`. It inserts when
  `AddManualValidator` finds no error (a guard; the button is disabled otherwise) and publishes
  `OnSaved`; an exception from the insert dispatches the store error with a growing id as now.
  `SaveFailure.InvalidFields`, `AddManualErrors.isEmpty` users that only served it and
  `AddManualNotice.InvalidFields` go away; the notice keeps only the store error.

UI state and UI:
- `AddManualState` gets `isSaveEnabled` and `isSaveHintShown` (name blank or normalized secret
  empty), loses `counterError`; the notice keeps only the store error.
- `:core:design` `FlatbirdButton` gets `enabled: Boolean = true`: disabled draws at the Flatbird
  disabled opacity (0.45, from the artboard; a named value in `:core:design`), is not clickable and
  reports disabled semantics. Test in `core/design/src/uiTest/.../FlatbirdButtonTest.kt`.
- `AddManualUi`: the bottom bar shows the line "Add a name and a secret key to save." (14 px,
  secondary ink, centered, tag `AddManualTags.SAVE_HINT`) above "Save account" while
  `isSaveHintShown`; the button uses `enabled = state.isSaveEnabled`. The callout shows only the
  store error; the scroll to the banner stays.
- Strings: add `add_manual_save_hint` and `add_manual_secret_error_incomplete_message` ("This key
  looks incomplete. Check that you typed all of it."); remove the three
  `add_manual_notice_invalid_fields_*` strings and the counter error strings.

Leftovers:
- `shared/src/commonTest/kotlin/by/overpas/mauth/RootAddManualNavigatorTest.kt`: rename the two
  tests from `navigateToMainMenu …` to `navigateBack …`.
- iOS state restoration: checked, no change. On an iOS 26.5 simulator the scene-based SwiftUI app
  still calls `shouldSaveSecureApplicationState` and `shouldRestoreSecureApplicationState` of the
  app delegate adaptor (log lines on HOME press and on relaunch), and the add screen came back with
  the typed name after HOME, `simctl terminate` and relaunch. The system restoration archive holds
  the stack and `AddManualSavedInput` without the secret. This is the pattern of the Decompose iOS
  sample. Do not change `iosApp/iosApp/iOSApp.swift`.

## Slices

1. Secret check. Test: `commonTest/.../SecretValidatorTest.kt` new cases "complete key of valid
   characters is valid", "key of 1, 3 or 6 valid characters is Incomplete", "bad character in a key
   of incomplete length is InvalidBase32" fail. Code: `SecretError`, `SecretValidator`. Check:
   `./gradlew :feature:add:manual:jvmTest`.
2. Live name and secret errors. Test: `handlers/OnNameChangeHandlerTest.kt` "emptied name
   dispatches the Empty error"; `handlers/OnSecretChangeHandlerTest.kt` "emptied secret dispatches
   Empty", "bad character dispatches InvalidBase32", "incomplete secret dispatches no error and
   forwards the length check"; a new `handlers/<CheckSecretLength>HandlerTest.kt` "Incomplete is
   dispatched after 1 second when the secret is unchanged", "nothing is dispatched when the secret
   changed", on virtual time. Code: handlers, store `Action`, executor factory, bindings. Check:
   `./gradlew :feature:add:manual:jvmTest`.
3. Counter never empty or too large. Test: `CounterInputSanitizerTest.kt` "empty input gives 0",
   "number above 2147483647 is discarded", "2147483647 is a number"; `CounterValidatorTest.kt`
   follows the non-null counter; `handlers/OnCounterChangeHandlerTest.kt` and
   `handlers/OnTypeChangeHandlerTest.kt` lose the counter error cases. Code: sanitizer, validator,
   counter types, saved input, UI counter field. Check: `./gradlew :feature:add:manual:jvmTest`.
4. Save enablement and save. Test: `AddManualComponentTest.kt` cases: fresh state has no errors,
   Save disabled and the hint shown; valid name and secret enable Save and hide the hint; an
   incomplete key keeps Save disabled and shows `Incomplete` after 1 second; an emptied name shows
   its error and disables Save; a valid save inserts and navigates back; an insert failure shows
   the store error notice and stays; no notice for field errors. `handlers/OnSaveClickHandlerTest.kt`
   keeps the insert, label, lowercase key, issuer, HOTP and store error cases, and "nothing is
   inserted when fields are invalid"; the `InvalidFields`, error dispatch and section opening cases
   go away. `AddManualComponentRestoreTest.kt`: after a restore Save is disabled and the hint
   shows. Code: store, handlers, `AddManualState`, `AddManualNotice`, component. Check:
   `./gradlew :feature:add:manual:jvmTest`.
5. Disabled Flatbird button. Test: `FlatbirdButtonTest.kt` "disabled button is not enabled and
   does not report clicks". Code: `FlatbirdButton`. Check: `./gradlew :core:design:jvmTest`.
6. Add screen UI. Test: `uiTest/.../ui/AddManualUiTest.kt`: Save disabled and the hint shown on an
   empty form with no errors; typing a name and a valid key enables Save and hides the hint; an
   emptied name shows its error; a key with a bad character shows the Base32 error at once; an
   incomplete key shows the incomplete error (wait on the fake's state, not `awaitIdle`); a cleared
   counter shows 0; the store error banner shows its text; the cases for the counted banner and
   the counter errors go away. Page object `feature/add/manual/ui-test/.../AddManualPage.kt` and
   `AddManualTags`: add `assertSaveButtonIsNotEnabled`, the hint assertions, a secret edit that
   removes the last character, remove the counter error and counted banner helpers that no test
   uses. Code: `AddManualUi`, `AddManualComponents`, strings. Check:
   `./gradlew :feature:add:manual:jvmTest :core:design:jvmTest`.
7. Navigator test names. Code: `shared/src/commonTest/kotlin/by/overpas/mauth/RootAddManualNavigatorTest.kt`.
   Check: `./gradlew :shared:jvmTest`.
8. E2E. Android `androidApp/src/androidTest/kotlin/by/overpas/mauth/e2e/AddAccountE2eTest.kt`:
   rewrite `accountIsSavedAfterSaveErrorsAreFixed` and rename it to
   `accountIsSavedAfterSecretErrorIsFixed`: open add, type the name and issuer, type the secret
   "jbsw y3dp ehpk 3pxp8", assert the secret error is displayed and Save is not enabled, remove the
   last character, assert the secret error is not displayed and Save is enabled, tap Save, assert
   the accounts list is not empty. iOS `iosApp/iosAppUITests/AddAccountE2eTest.swift`: the same for
   `testAccountIsSavedAfterSaveErrorsAreFixed`, renamed to
   `testAccountIsSavedAfterSecretErrorIsFixed`, with the same step names; the Swift page object
   `iosApp/iosAppUITests/Pages/AddManualPage.swift` and `Ui/Node.swift` get the needed methods
   (secret error node, `assertIsNotEnabled`, a delete key press); remove the banner methods that no
   test uses. Keep both file names. Check: the e2e gates.

## Assumptions

- Assumed: the 1 second pause for the incomplete key runs in the store as a forwarded action with
  a stale check, like the notification expiry of the accounts screen.
- Assumed: `isSaveEnabled` and `isRequiredInputMissing` live in the store state. The name and
  secret handlers forward `Action.CheckInput`; its action handler alone sets both from
  `AddManualValidator` over the values, so the pause of the incomplete key never enables Save.
- Assumed: the counter becomes a non-null `Long` everywhere, and the saved input type changes with
  it; no saved state of an older app version needs to load.
- Assumed: `CounterValidator` stays as the yes/no range rule that the counter sanitizer uses; the
  form check covers only the name and the secret key, because the counter cannot be out of range.
- Assumed: the store error banner stays until the next tap on Save (as on the base branch).
- Assumed: the disabled opacity is 0.45, from the empty artboard.
- Assumed: the hint uses the 14/20 body role in secondary ink, centered, as in the artboard.
- Assumed: no E2E test for the iOS restore; the manual simulator check above and the component
  restore tests cover it.
- Assumed: `plan.md` of the previous run is replaced by this plan; git keeps the old one.

## Mandatory gates

- `integrity`: always.
- `detekt`, `unit`: code changes.
- `coverage`: production code changes.
- `e2e-android`, `e2e-ios`: the add screen UI changes.

## Protected-path exceptions

none

## Demo

- ui: changed
- Live secret error, disabled Save, fix, save: Android test
  `by.overpas.mauth.e2e.AddAccountE2eTest#accountIsSavedAfterSecretErrorIsFixed`, iOS test
  `iosAppUITests/AddAccountE2eTest/testAccountIsSavedAfterSecretErrorIsFixed`.
- Save with errors (changed flow, "before"): on the base commit `23ffafb1`, Android test
  `by.overpas.mauth.e2e.AddAccountE2eTest#accountIsSavedAfterSaveErrorsAreFixed`, iOS test
  `iosAppUITests/AddAccountE2eTest/testAccountIsSavedAfterSaveErrorsAreFixed`.
- Add an account: Android test
  `by.overpas.mauth.e2e.AddAccountE2eTest#accountCodeIsDisplayedAfterAccountIsAddedManually`, iOS
  test `iosAppUITests/AddAccountE2eTest/testAccountCodeIsDisplayedAfterAccountIsAddedManually`.

## Review follow-up

After the build, the user asked for these changes on the same branch:

- One `CheckInput` action handler sets the save flags; the field handlers only forward it, and the
  UI state mapping only copies the flags.
- The store keeps only `failedSaveCount`; the UI state has `saveErrorId`. `SaveFailure`,
  `AddManualNotice`, `AddManualErrors` and `CounterError` go away.
- The incomplete key UI tests live in `AddManualUiTest` on a virtual clock and check the error
  text. The Android E2E test removes the last secret character with a delete key press, as iOS
  does, without the reveal tap.
