package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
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

object AccountsPage {

    private val rootContainer = hasTestTag(AccountsTags.ROOT_CONTAINER)
    private val addButton = hasTestTag(AccountsTags.ADD_BUTTON)
    private val emptyState = hasTestTag(AccountsTags.EMPTY_STATE)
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
