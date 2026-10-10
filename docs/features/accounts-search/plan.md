# Accounts search: plan

## References

- Business spec: docs/features/accounts-search/business-spec.md
- Technical design: none
- Decisions: none new. Obey 0010 (one accounts feature), 0011 (Flatbird standalone theme: feature UI
  never reads `MaterialTheme`, looks live in `:core:design`), 0012 (clipboard).
- Design: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (row "Accounts list, direction A with
  search"), https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird). Offline copies, the
  source of all values: `docs/features/accounts-search/flatbird/screens/AltSearch*.dc.html`,
  `flatbird/guidelines/{SearchField,CollapsingTitleScaffold,FloatingActionButton,layout}.md`,
  `flatbird/tokens.json`. The earlier Flatbird copies are in `docs/features/accounts-screen/flatbird/`.

## Approach

Search is list logic, so the search text lives in the list store of the accounts feature. Its state
keeps all accounts, the search text and the found accounts; the reducer recomputes the found
accounts when either the accounts or the text change, with one pure matching function (issuer and
name, case-insensitive substring of the trimmed text; a blank text finds all). Two new intents
change and clear the text. The component maps the store state to new UI state fields; the UI
filters nothing. Menu and remove-confirmation lookups keep using all accounts.

The text field is String-based and goes through the store, like the add screen fields.

Three new Flatbird components and one icon button go into `:core:design`, with Flatbird values
only: `SearchField`, `CollapsingTitleScaffold` (large title part plus the collapsed bar), and
`FloatingActionButton` (extended and compact, animated, reduce-motion aware), and
`FlatbirdIconButton`. `EmptyState` gets an optional action slot. New dimens: `fab = 56.dp` and what
the components need, as `Dimens` properties.

The accounts UI drops `ScreenHeader` and `BottomActionBar` (keep both components and their tests in
`:core:design`). One scroll container holds the large title, the search field (only when there is at
least one account), the hint or count, and the list card or the no-match state, with bottom padding
of `space20` plus the bottom safe area so the button never covers the last row. Over it: the
collapsed bar (shown when the large title has scrolled away, about 60 dp, with a search icon button
that animates the scroll to 0 and requests focus on the search field), the toast, and the floating
"Add account" button (extended only when the scroll value is 0; hidden while the trimmed text is not
blank; 16 dp from the end and 32 dp above the bottom safe area). Scroll position, the collapsed and
extended flags and the focus request are UI-only state from `rememberScrollState`; they hold no
feature logic. The keyboard "Search" action hides the keyboard. The empty state (no accounts)
stays as now, inside the same layout, with the extended button.

## Slices

1. Matching rule. Test: `feature/accounts/src/commonTest/.../list/AccountSearchTest.kt` fails to
   compile (no search function); cases: issuer match, name match, case, trimmed spaces, blank text
   finds all, issuer null, no match, order kept. Code: `list/AccountSearch.kt`. Check:
   `./gradlew :feature:accounts:jvmTest`.
2. Store search state. Test: `AccountListStoreTest` gets reducer cases for `Message.SearchQueryChanged`
   and for `AccountsUpdated` with an active text (found accounts recomputed); new
   `list/handlers/OnSearchQueryChangeHandlerTest.kt` and `OnSearchClearHandlerTest.kt` fail (no
   intents). Code: `AccountListStore` (State: `items`, `query`, `foundItems`, `isLoaded`; Intents
   `OnSearchQueryChange(query)`, `OnSearchClear`; Message `SearchQueryChanged(query)`), the two
   handlers bound like the existing ones. Check: `./gradlew :feature:accounts:jvmTest`.
3. Component and UI state. Test: `DefaultAccountsComponentStateTest` cases for found items,
   `searchQuery`, `isSearching`, `hasAccounts`; a navigation or intent test that
   `onSearchQueryChange`/`onSearchClear` reach the store. Code: `AccountsState` (`items` = found
   accounts shown, `hasAccounts`, `searchQuery`, `isSearching`; keep the other fields),
   `AccountsComponent` methods `onSearchQueryChange(query)` and `onSearchClear()`, the preview
   component. Check: `./gradlew :feature:accounts:jvmTest`.
4. Design system components. Test: new uiTest files in `core/design/src/uiTest/.../ui/`:
   `SearchFieldTest` (typed text reaches the callback; clear button exists only with text and calls
   `onClear`), `FlatbirdIconButtonTest` (click and content description), `FloatingActionButtonTest`
   (label shown when extended, not shown when compact, click), `CollapsingTitleScaffoldTest` (bar title
   shown only when collapsed, action click), an `EmptyStateTest` case for the action. Code: the
   components in `core/design/.../ui/`, dimens in `Dimens`. Check: `./gradlew :core:design:jvmTest`.
5. Strings and tags. Code: in the Accounts section of `strings.xml`: `accounts_search_field_placeholder`
   "Search accounts", `accounts_search_clear_description` "Clear search",
   `accounts_search_count` plurals ("%1$d account" / "%1$d accounts"),
   `accounts_no_match_title` "No accounts match “%1$s”", `accounts_no_match_description`
   "Search looks at the site and the account name.", `accounts_no_match_clear_label`
   "Clear search", `accounts_bar_search_description` "Search accounts". `AccountsTags`:
   `SEARCH_FIELD`, `SEARCH_CLEAR_BUTTON`, `SEARCH_COUNT`, `NO_MATCH_STATE`,
   `NO_MATCH_CLEAR_BUTTON`, `BAR_SEARCH_BUTTON`; `ADD_BUTTON` moves to the floating button.
6. Accounts UI. Test: `AccountsUiTest` new camelCase tests, one concrete-value assertion each, all
   through `AccountsPage`: `searchShowsOnlyTheMatchingAccount`, `searchCountNamesTheFoundAccounts`,
   `clearButtonShowsAllAccountsAgain`, `noMatchStateNamesTheSearchText`,
   `noMatchClearButtonShowsAllAccountsAgain`, `searchFieldDoesNotExistWithoutAccounts`,
   `addButtonDoesNotExistWhileSearching`, `addButtonLabelIsDisplayedAtTheTop`; existing tests keep
   passing (`addButtonNavigatesToTheAddScreen` uses the floating button). Page object methods:
   `typeSearch(text)`, `clickSearchClearButton()`, `assertSearchClearButtonDoesNotExist()`,
   `assertSearchCountEquals(text)`, `assertNoMatchStateContains(text)`,
   `clickNoMatchClearButton()`, `assertSearchFieldDoesNotExist()`, `assertSearchFieldIsDisplayed()`,
   `assertAddButtonDoesNotExist()`, `assertAddButtonContains(text)`, `assertAccountCountEquals(n)`
   or an equivalent. Seed-then-replace when typing into an empty field (String TextField swallows
   no-op edits); on the Robolectric host wait with `waitUntil` on visible state, not `awaitIdle`
   after `replaceText`. Code: `AccountsUi.kt`, `AccountsComponents.kt`. Check:
   `./gradlew :feature:accounts:jvmTest :feature:accounts:testAndroidHostTest`.
7. E2E. Test: `androidApp/src/androidTest/.../e2e/SearchAccountE2eTest.kt`
   `foundAccountIsDisplayedAfterSearch`: steps "Click Add account button", "Enter account data"
   (a unique issuer such as "Searchable"), "Click Save button", "Type search text" (part of the
   issuer; assert the first account is not empty and the clear button is displayed), "Click clear
   search button" (assert the clear button does not exist). Assert leftover-safe: the DB keeps
   accounts between tests. Mirror in `iosApp/iosAppUITests/SearchAccountE2eTest.swift`
   `testFoundAccountIsDisplayedAfterSearch` with the same step names, and extend
   `Pages/AccountsPage.swift` with the same method names (`typeSearch`, `clickSearchClearButton`,
   `assertSearchClearButtonIsDisplayed`, `assertSearchClearButtonDoesNotExist`). Add the new Swift
   file to the `iosAppUITests` target. Existing e2e tests keep passing with the floating button.
   Check: `./scripts/android-e2e-test.sh`, then `./scripts/ios-e2e.sh`.

## Assumptions

- Assumed: no technical design step; no trigger applies (no new library, module, schema, security,
  navigation or DI change; the String text field through the store follows the add screen).
- Assumed: the search text lives in the existing list store, not in a new store, because filtering
  needs the accounts the list store owns.
- Assumed: the found count uses a Compose `<plurals>` resource with `pluralStringResource`, the first
  plural in the repo.
- Assumed: scroll position, the collapsed bar, the extended button and the focus request are UI-only
  Compose state; the collapse threshold is the large title height (about 60 dp).
- Assumed: `ScreenHeader` and `BottomActionBar` stay in `:core:design` with their tests, unused by the
  accounts screen.
- Assumed: the collapsed bar and the button respect the top and bottom safe areas; the screen does
  not add IME padding (the button is hidden while a search text is typed).

## Mandatory gates

`integrity`, `detekt`, `unit`, `coverage` (production code changes), `e2e-android` and `e2e-ios`
(UI changed).

## Protected-path exceptions

none

## Demo

- ui: changed
- Search an account, clear the search: Android test
  `by.overpas.mauth.e2e.SearchAccountE2eTest#foundAccountIsDisplayedAfterSearch`, iOS test
  `iosAppUITests/SearchAccountE2eTest/testFoundAccountIsDisplayedAfterSearch`.
- New look of the accounts screen (collapsing title, floating button): the same tests, and
  `by.overpas.mauth.e2e.RemoveAccountE2eTest#removeConfirmationClosesAfterAccountIsRemoved` /
  `iosAppUITests/RemoveAccountE2eTest/testRemoveConfirmationClosesAfterAccountIsRemoved`.
- Changed flow, "before" recording on the base commit:
  `by.overpas.mauth.e2e.RemoveAccountE2eTest#removeConfirmationClosesAfterAccountIsRemoved` and
  `iosAppUITests/RemoveAccountE2eTest/testRemoveConfirmationClosesAfterAccountIsRemoved`.
