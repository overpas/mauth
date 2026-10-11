# Add account manually: plan

## References

- Business spec: docs/features/add-account-manually/business-spec.md
- Technical design: docs/features/add-account-manually/tech-design.md
- Decisions: docs/decisions/0013-saved-input-for-process-death.md. Obey 0011 (Flatbird standalone
  theme: feature UI never reads `MaterialTheme`, looks live in `:core:design`).
- Design: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (row "Add account manually"),
  https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird). Offline copies, the source of all
  values: `docs/features/add-account-manually/flatbird/screens/Add*.dc.html`,
  `docs/features/add-account-manually/flatbird/guidelines/*.md`,
  `docs/features/accounts-search/flatbird/tokens.json`. Earlier Flatbird guidelines:
  `docs/features/accounts-screen/flatbird/guidelines/`.

## Approach

Paths below are relative to `feature/add/manual/src/` (package `by.overpas.mauth.feature.add.manual`)
unless they start with a module path.

The store moves from "validate while typing, Save disabled" to "check on save". Change handlers
dispatch the value and clear the error of their field. `OnSaveClickHandler` checks name, secret
and (HOTP) counter with the existing validators; with errors it dispatches them, opens the
additional properties when the counter has an error and dispatches a save failure
`InvalidFields`; with none it inserts and publishes `OnSaved`, and an exception from the insert
dispatches the save failure `StoreError`. Each failure has an id from a counter in the state that
grows on each failed tap. A secret normalization (remove whitespace, upper-case) runs before the
check and the decode. `isSaveEnabled` goes away.

Process death (ADR 0013): `@Serializable AddManualSavedInput` without the secret key and the
errors; `AddManualStoreFactory.create(savedInput: AddManualSavedInput?)`; the component consumes it
from `stateKeeper` before `instanceKeeper.getStore` and registers a supplier from `store.state`.
The feature module applies `alias(libs.plugins.kotlinx.serialization)`. The desktop window close
request calls `platformApi.stateSaver()` and then exits.

Back: a new intent `OnBackClick` with a handler that publishes `Label.NavigateBack`; the component
calls `navigator.navigateBack()` (renamed from `navigateToMainMenu`, root implementation unchanged:
pop).

UI state: `AddManualState` loses `isSaveEnabled` and gets `notice: AddManualNotice?` (by meaning:
`InvalidFields(id, count)` while at least one field error exists, `StoreError(id)`), mapped by the
component from the store state.

Design system: new Flatbird components in `:core:design` with Flatbird values only, each with a
UI test in `core/design/src/uiTest/`: `FlatbirdTopBar` (48 dp round back icon button, title in
`title2`-like 22/28 semibold per artboard), `FlatbirdTextField` (String-based `BasicTextField`;
label, placeholder, hint, error line with the error icon, trailing slot; kinds `Plain`, `Secret`
(mask, no autocorrect, password keyboard), `Number`, `Multiline(lines = 3)`; tags for the input
and the error), `SegmentedControl` (radio semantics, selected segment raised with the strong line
and ember text), `FlatbirdSelect` (closed field like the text field with a chevron, list from
`FlatbirdMenu`, chosen item marked with ember-soft and a check), `Disclosure` (row between
hairlines, title, summary, chevron up or down, content below) and `Callout` (error tone: soft
error ground, line border, error icon, title, body; live region). Missing dimens or type roles
go into `Dimens` and the theme. `ValidatedTextField` and `EnumDropdownField` stay with their tests.

UI: `AddManualUi` follows the artboards: `FlatbirdTopBar` (back → `onBackClick`), a scroll column
with the intro, the callout when `notice` is not null, the four fields, the disclosure with the
summary (type, algorithm, digits, TOTP period) and, open, the segmented type with its hint, the
segmented algorithm, the digits select and the period select or the counter field; a
`BottomActionBar` with `FlatbirdButton` "Save account". The screen paints `surface` edge to edge,
pads the safe drawing area itself and keeps the bottom bar above the keyboard. A
`LaunchedEffect(notice?.id)` scrolls to 0 when a notice appears. The secret reveal is
`rememberSaveable` UI state. `RootUi` drops the Material `Surface` and `safeDrawingPadding` for
the add child. Strings: new and changed `add_manual_*` entries for all texts of the spec,
including a plurals entry for the field count ("One field needs fixing." / "Two …" / "Three …"
as written in the spec, so use three explicit strings or a plurals with words, not digits).

## Slices

1. Secret normalization. Test: `commonTest/.../SecretValidatorTest.kt` new cases "spaces and
   lowercase are valid", "only spaces is Empty", "dash is InvalidBase32" fail. Code: a
   normalization function used by `SecretValidator` and `OnSaveClickHandler`. Check:
   `./gradlew :feature:add:manual:jvmTest`.
2. Check on save. Test: `handlers/OnSaveClickHandlerTest.kt` cases: empty name and secret →
   both errors and `InvalidFields` failure, nothing inserted; HOTP empty counter → counter error
   and section open; valid lowercase spaced secret → inserted with the decoded key and `OnSaved`;
   insert throws → `StoreError`, no label; failure id grows on a second failed tap. Change
   handler tests (`OnNameChangeHandlerTest`, `OnSecretChangeHandlerTest`,
   `OnCounterChangeHandlerTest`) assert the value and a cleared error. `OnTypeChangeHandlerTest`:
   HOTP → TOTP clears the counter error. Code: store, handlers, `FakeOtpDb` able to throw.
   Check: `./gradlew :feature:add:manual:jvmTest`.
3. Back intent. Test: `handlers/OnBackClickHandlerTest.kt` publishes `NavigateBack`;
   `AddManualComponentTest` "navigator back is invoked on back click"; update
   `shared/src/commonTest/.../RootAddManualNavigatorTest`. Code: intent, handler, binding,
   navigator rename, `RootAddManualNavigator`. Check: `./gradlew :feature:add:manual:jvmTest
   :shared:jvmTest`.
4. UI state and saved input. Test: `AddManualComponentTest` cases: notice `InvalidFields` count
   follows field errors and becomes null when none is left; `StoreError` notice; save state with a
   `StateKeeperDispatcher`, create a new component from `StateKeeperDispatcher(savedState)` and a
   new instance keeper → same name, issuer, note, type, algorithm, digits, period, counter and
   open section, empty secret, no errors, no notice; the saved state does not hold the secret
   text (serialize and check). Code: `AddManualSavedInput`, store factory parameter, component,
   `AddManualState`, Gradle plugin. Check: `./gradlew :feature:add:manual:jvmTest`.
5. Flatbird components. Test: one UI test class per new component in
   `core/design/src/uiTest/kotlin/by/overpas/mauth/core/design/ui/` (label and hint shown, error
   replaces hint, secret masked and revealed, segmented selection reported, select opens and
   reports the chosen item, disclosure toggles content, callout shows title and body, top bar back
   click). Code: the components. Check: `./gradlew :core:design:jvmTest`.
6. Add screen UI. Test: `uiTest/.../ui/AddManualUiTest.kt` updated: Save enabled on an empty form;
   a save tap on an empty form shows the name error and the banner text "Two fields need fixing.";
   editing the name removes its error; HOTP shows the counter field and the counter hint; the
   summary text "TOTP · SHA-1 · 6 digits · 30 s"; secret reveal button; back click; store error
   banner text. Page object `feature/add/manual/ui-test/.../AddManualPage.kt` and tags
   `AddManualTags` gain the new nodes (back button, banner, reveal button, segmented items,
   select items, summary); keep method names where the action is the same. Code: `AddManualUi`,
   `AddManualComponents`, strings, `RootUi`. Check: `./gradlew :feature:add:manual:jvmTest
   :shared:jvmTest`.
7. Desktop save on close. Code: `desktopApp/src/main/kotlin/by/overpas/mauth/main.kt`. Check:
   `./gradlew :desktopApp:compileKotlin` (or the module's compile task).
8. E2E. Android `androidApp/src/androidTest/kotlin/by/overpas/mauth/e2e/AddAccountE2eTest.kt`
   new test `accountIsSavedAfterSaveErrorsAreFixed`: open add, tap Save, assert the banner,
   type name, issuer and the secret "jbsw y3dp ehpk 3pxp", tap Save, assert the accounts list is
   not empty. iOS `iosApp/iosAppUITests/AddAccountE2eTest.swift`
   `testAccountIsSavedAfterSaveErrorsAreFixed` with the same steps and step names; the Swift page
   object `iosApp/iosAppUITests/Pages/AddManualPage.swift` mirrors the Kotlin one. Update the
   existing E2E tests on both platforms that use removed page object methods (HOTP type pick,
   `assertSaveButtonIsEnabled`). Check: the e2e gates.

## Assumptions

- Assumed: the add feature keeps its flat package (one store); no move into a store package.
- Assumed: the banner of a store error stays until the next tap on Save.
- Assumed: an "invalid fields" banner tap on Save again with the same errors scrolls to it again.
- Assumed: the reveal of the secret key is UI-only state and starts hidden after process death.
- Assumed: the digits and period values stay 5 to 9 and 10, 30, 60, 90 seconds; the period list
  shows "10 seconds" and so on, the digits list shows the number only.
- Assumed: the algorithm labels change to "SHA-1", "SHA-256", "SHA-512" as in the design.
- Assumed: the field focus moves with the keyboard "Next" action from name to issuer to secret key
  to note.
- Assumed: `ValidatedTextField` and `EnumDropdownField` stay in `:core:design` with their tests,
  unused, because the integrity gate forbids deleting test files.
- Assumed: no E2E test for process death; the component test with the state keeper covers it.

## Mandatory gates

- `integrity`: always.
- `detekt`, `unit`: code changes.
- `coverage`: production code changes.
- `e2e-android`, `e2e-ios`: the add screen UI changes.

## Protected-path exceptions

none

## Demo

- ui: changed
- Save with errors, fix, save: Android test
  `by.overpas.mauth.e2e.AddAccountE2eTest#accountIsSavedAfterSaveErrorsAreFixed`, iOS test
  `iosAppUITests/AddAccountE2eTest/testAccountIsSavedAfterSaveErrorsAreFixed`.
- Add an account (changed flow): Android test
  `by.overpas.mauth.e2e.AddAccountE2eTest#accountCodeIsDisplayedAfterAccountIsAddedManually`, iOS
  test `iosAppUITests/AddAccountE2eTest/testAccountCodeIsDisplayedAfterAccountIsAddedManually`;
  the same tests on the base commit for the "before" recording.
