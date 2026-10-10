package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performSemanticsAction
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.accounts.AccountsComponent
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.longClick
import com.atiurin.ultron.extensions.typeText

object AccountsPage {

    private const val SCROLL_TO_END_DISTANCE = 100_000f

    private val rootContainer = hasTestTag(AccountsTags.ROOT_CONTAINER)
    private val addButton = hasTestTag(AccountsTags.ADD_BUTTON)
    private val emptyState = hasTestTag(AccountsTags.EMPTY_STATE)
    private val barSearchButton = hasTestTag(AccountsTags.BAR_SEARCH_BUTTON)
    private val searchField = hasTestTag(AccountsTags.SEARCH_FIELD)
    private val searchClearButton = hasTestTag(AccountsTags.SEARCH_CLEAR_BUTTON)
    private val searchCount = hasTestTag(AccountsTags.SEARCH_COUNT)
    private val noMatchState = hasTestTag(AccountsTags.NO_MATCH_STATE)
    private val noMatchClearButton = hasTestTag(AccountsTags.NO_MATCH_CLEAR_BUTTON)
    private val firstAccount = hasTestTag(AccountsTags.account(0))
    private val hotpAccount = SemanticsMatcher("Account row of a counter based account") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(AccountsTags.ACCOUNT_PREFIX) == true
    } and hasText("Counter", substring = true)
    private val toast = hasTestTag(AccountsTags.TOAST)
    private val nextCodeMenuItem = hasTestTag(AccountsTags.MENU_NEXT_CODE_ITEM)
    private val editMenuItem = hasTestTag(AccountsTags.MENU_EDIT_ITEM)
    private val removeMenuItem = hasTestTag(AccountsTags.MENU_REMOVE_ITEM)
    private val removeConfirmButton = hasTestTag(AccountsTags.REMOVE_CONFIRM_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: AccountsComponent) {
        setContent {
            FlatbirdTheme {
                AccountsUi(
                    component = component,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    fun assertRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun clickAddButton() {
        addButton.click()
    }

    fun assertAddButtonIsDisplayed() {
        addButton.assertIsDisplayed()
    }

    fun assertAddButtonDoesNotExist() {
        addButton.assertDoesNotExist()
    }

    fun assertAddButtonContains(text: String) {
        addButton.assertTextContains(text)
    }

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.scrollListToEnd() {
        onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy ->
            scrollBy(0f, SCROLL_TO_END_DISTANCE)
        }
        waitForIdle()
    }

    fun clickBarSearchButton() {
        barSearchButton.click()
    }

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.assertSearchFieldIsFocused() {
        onNode(searchField).assertIsFocused()
    }

    fun assertAddButtonDoesNotContain(text: String) {
        (addButton and hasText(text, substring = true)).assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.assertAccountIsAboveAddButton(index: Int) {
        val accountBottom = onNode(hasTestTag(AccountsTags.account(index))).getBoundsInRoot().bottom
        val addButtonTop = onNode(addButton).getBoundsInRoot().top
        check(accountBottom <= addButtonTop) {
            "Account $index ends at $accountBottom, the add button starts at $addButtonTop"
        }
    }

    fun typeSearch(text: String) {
        searchField.typeText(text)
    }

    fun assertSearchFieldIsDisplayed() {
        searchField.assertIsDisplayed()
    }

    fun assertSearchFieldDoesNotExist() {
        searchField.assertDoesNotExist()
    }

    fun clickSearchClearButton() {
        searchClearButton.click()
    }

    fun assertSearchClearButtonIsDisplayed() {
        searchClearButton.assertIsDisplayed()
    }

    fun assertSearchClearButtonDoesNotExist() {
        searchClearButton.assertDoesNotExist()
    }

    fun assertSearchCountEquals(text: String) {
        searchCount.assertTextEquals(text)
    }

    fun assertNoMatchStateContains(text: String) {
        (hasAnyAncestor(noMatchState) and hasText(text)).assertIsDisplayed()
    }

    fun clickNoMatchClearButton() {
        noMatchClearButton.click()
    }

    fun assertEmptyStateIsDisplayed() {
        emptyState.assertIsDisplayed()
    }

    fun assertEmptyStateDoesNotExist() {
        emptyState.assertDoesNotExist()
    }

    fun assertFirstAccountContains(text: String) {
        firstAccount.assertTextContains(text)
    }

    fun assertFirstAccountIsNotEmpty() {
        (firstAccount and textIsNotEmpty()).assertExists()
    }

    fun assertHotpAccountIsNotEmpty() {
        (hotpAccount and textIsNotEmpty()).assertExists()
    }

    fun longClickHotpAccount() {
        hotpAccount.longClick()
    }

    fun clickFirstAccount() {
        firstAccount.click()
    }

    fun longClickFirstAccount() {
        firstAccount.longClick()
    }

    fun assertNextCodeMenuItemIsDisplayed() {
        nextCodeMenuItem.assertIsDisplayed()
    }

    fun assertNextCodeMenuItemDoesNotExist() {
        nextCodeMenuItem.assertDoesNotExist()
    }

    fun clickNextCodeMenuItem() {
        nextCodeMenuItem.click()
    }

    fun assertEditMenuItemIsDisplayed() {
        editMenuItem.assertIsDisplayed()
    }

    fun clickEditMenuItem() {
        editMenuItem.click()
    }

    fun assertRemoveMenuItemIsDisplayed() {
        removeMenuItem.assertIsDisplayed()
    }

    fun clickRemoveMenuItem() {
        removeMenuItem.click()
    }

    fun assertRemoveSheetTitleIsDisplayed(title: String) {
        hasText(title).assertIsDisplayed()
    }

    fun assertRemoveConfirmButtonIsDisplayed() {
        removeConfirmButton.assertIsDisplayed()
    }

    fun clickRemoveConfirmButton() {
        removeConfirmButton.click()
    }

    fun assertRemoveConfirmButtonDoesNotExist() {
        removeConfirmButton.assertDoesNotExist()
    }

    fun assertToastTextEquals(text: String) {
        toast.assertTextEquals(text)
    }

    fun assertToastIsNotEmpty() {
        (toast and textIsNotEmpty()).assertExists()
    }
}
