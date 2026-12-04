package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performKeyInput
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.CAMERA_READ_TIMEOUT_MILLIS
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.accounts.ui.add.AccountsAddMenuUi
import by.overpas.mauth.feature.accounts.ui.add.AccountsEmptyUi
import by.overpas.mauth.feature.accounts.ui.camera.AccountsCameraAccessUi
import by.overpas.mauth.feature.accounts.ui.image.AccountsImageStatusUi
import by.overpas.mauth.feature.accounts.ui.image.AccountsImageUi
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsFocused
import com.atiurin.ultron.extensions.assertIsNotSelected
import com.atiurin.ultron.extensions.assertIsSelected
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.getNode
import com.atiurin.ultron.extensions.longClick
import com.atiurin.ultron.extensions.perform
import com.atiurin.ultron.extensions.swipeUp
import com.atiurin.ultron.extensions.typeText
import com.atiurin.ultron.extensions.withAssertion
import com.atiurin.ultron.extensions.withTimeout

object AccountsPage {

    private const val SWIPES_TO_END = 4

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
        node.config.getOrNull(SemanticsProperties.TestTag)
            ?.startsWith(AccountsTags.ACCOUNT_PREFIX) == true
    } and hasText("Counter", substring = true)
    private val moreButton = hasTestTag(AccountsTags.MORE_BUTTON)
    private val barMoreButton = hasTestTag(AccountsTags.BAR_MORE_BUTTON)
    private val moreMenuExportItem = hasTestTag(AccountsTags.MORE_MENU_EXPORT_ITEM)
    private val moreMenuSyncItem = hasTestTag(AccountsTags.MORE_MENU_SYNC_ITEM)
    private val moreMenuAppLockItem = hasTestTag(AccountsTags.MORE_MENU_APP_LOCK_ITEM)
    private val toast = hasTestTag(AccountsTags.TOAST)
    private val nextCodeMenuItem = hasTestTag(AccountsTags.MENU_NEXT_CODE_ITEM)
    private val editMenuItem = hasTestTag(AccountsTags.MENU_EDIT_ITEM)
    private val removeMenuItem = hasTestTag(AccountsTags.MENU_REMOVE_ITEM)
    private val removeConfirmButton = hasTestTag(AccountsTags.REMOVE_CONFIRM_BUTTON)
    private val addMenuScrim = hasTestTag(AccountsTags.ADD_MENU_SCRIM)
    private val addMenuScanItem = hasTestTag(AccountsTags.ADD_MENU_SCAN_ITEM)
    private val addMenuManualItem = hasTestTag(AccountsTags.ADD_MENU_MANUAL_ITEM)
    private val addMenuImportItem = hasTestTag(AccountsTags.ADD_MENU_IMPORT_ITEM)
    private val addMenuImageItem = hasTestTag(AccountsTags.ADD_MENU_IMAGE_ITEM)
    private val imageReading = hasTestTag(AccountsTags.IMAGE_READING)
    private val imageProblemTitle = hasTestTag(AccountsTags.IMAGE_PROBLEM_TITLE)
    private val imageProblemMessage = hasTestTag(AccountsTags.IMAGE_PROBLEM_MESSAGE)
    private val imageProblemCloseButton = hasTestTag(AccountsTags.IMAGE_PROBLEM_CLOSE_BUTTON)
    private val imageProblemChooseAnotherButton = hasTestTag(
        AccountsTags.IMAGE_PROBLEM_CHOOSE_ANOTHER_BUTTON,
    )
    private val emptyImportButton = hasTestTag(AccountsTags.EMPTY_IMPORT_BUTTON)
    private val cameraRationaleTitle = hasTestTag(AccountsTags.CAMERA_RATIONALE_TITLE)
    private val cameraRationaleMessage = hasTestTag(AccountsTags.CAMERA_RATIONALE_MESSAGE)
    private val cameraRationaleNote = hasTestTag(AccountsTags.CAMERA_RATIONALE_NOTE)
    private val cameraRationaleDismissButton = hasTestTag(
        AccountsTags.CAMERA_RATIONALE_DISMISS_BUTTON,
    )
    private val cameraRationaleConfirmButton = hasTestTag(
        AccountsTags.CAMERA_RATIONALE_CONFIRM_BUTTON,
    )
    private val cameraOffTitle = hasTestTag(AccountsTags.CAMERA_OFF_TITLE)
    private val cameraOffMessage = hasTestTag(AccountsTags.CAMERA_OFF_MESSAGE)
    private val cameraOffManualButton = hasTestTag(AccountsTags.CAMERA_OFF_MANUAL_BUTTON)
    private val cameraOffSettingsButton = hasTestTag(AccountsTags.CAMERA_OFF_SETTINGS_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        screen: AccountsScreen,
        onImagePickerLaunch: () -> Unit = {},
    ) {
        setContent {
            FlatbirdTheme {
                AccountsUi(
                    component = screen.component,
                    emptyState = { emptyStateModifier ->
                        AccountsEmptyUi(component = screen.add, modifier = emptyStateModifier)
                    },
                    addMenu = { isVisible, isExtended, addMenuModifier ->
                        AccountsAddMenuUi(
                            component = screen.add,
                            isVisible = isVisible,
                            isExtended = isExtended,
                            modifier = addMenuModifier,
                        )
                    },
                    status = { statusModifier ->
                        AccountsImageStatusUi(component = screen.image, modifier = statusModifier)
                    },
                    sheets = {
                        AccountsImageUi(
                            component = screen.image,
                            rememberImagePicker = { onImagePickerLaunch },
                        )
                        AccountsCameraAccessUi(component = screen.cameraAccess)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    fun assertRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun clickAddButton(assertion: () -> Unit = {}) {
        addButton.withAssertion(block = assertion).click()
    }

    fun clickMoreButton(assertion: () -> Unit = {}) {
        moreButton.withAssertion(block = assertion).click()
    }

    fun clickBarMoreButton() {
        barMoreButton.click()
    }

    fun assertMoreButtonIsDisplayed() {
        moreButton.assertIsDisplayed()
    }

    fun assertMoreButtonDoesNotExist() {
        moreButton.assertDoesNotExist()
    }

    fun assertMoreButtonDescriptionEquals(text: String) {
        moreButton.assertContentDescriptionEquals(text)
    }

    fun assertBarMoreButtonIsDisplayed() {
        barMoreButton.assertIsDisplayed()
    }

    fun assertMoreMenuExportItemTextEquals(text: String) {
        moreMenuExportItem.assertTextEquals(text)
    }

    fun assertMoreMenuExportItemIsDisplayed() {
        moreMenuExportItem.assertIsDisplayed()
    }

    fun assertMoreMenuExportItemDoesNotExist() {
        moreMenuExportItem.assertDoesNotExist()
    }

    fun clickMoreMenuExportItem(assertion: () -> Unit = {}) {
        moreMenuExportItem.withAssertion(block = assertion).click()
    }

    fun assertMoreMenuSyncItemIsDisplayed() {
        moreMenuSyncItem.assertIsDisplayed()
    }

    fun assertMoreMenuSyncItemTextEquals(text: String) {
        moreMenuSyncItem.assertTextEquals(text)
    }

    fun assertMoreMenuSyncItemDoesNotExist() {
        moreMenuSyncItem.assertDoesNotExist()
    }

    fun clickMoreMenuSyncItem(assertion: () -> Unit = {}) {
        moreMenuSyncItem.withAssertion(block = assertion).click()
    }

    fun assertMoreMenuAppLockItemIsDisplayed() {
        moreMenuAppLockItem.assertIsDisplayed()
    }

    fun assertMoreMenuAppLockItemTextEquals(text: String) {
        moreMenuAppLockItem.assertTextEquals(text)
    }

    fun assertMoreMenuAppLockItemDoesNotExist() {
        moreMenuAppLockItem.assertDoesNotExist()
    }

    fun clickMoreMenuAppLockItem(assertion: () -> Unit = {}) {
        moreMenuAppLockItem.withAssertion(block = assertion).click()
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

    fun scrollListToEnd() {
        repeat(SWIPES_TO_END) {
            rootContainer.swipeUp()
        }
    }

    fun clickBarSearchButton() {
        barSearchButton.click()
    }

    fun assertSearchFieldIsFocused() {
        searchField.assertIsFocused()
    }

    fun assertAddButtonDoesNotContain(text: String) {
        (addButton and hasText(text, substring = true)).assertDoesNotExist()
    }

    fun assertAccountIsAboveAddButton(index: Int) {
        val accountBottom = hasTestTag(AccountsTags.account(index)).getNode().boundsInRoot.bottom
        val addButtonTop = addButton.getNode().boundsInRoot.top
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

    fun clickSearchClearButton(assertion: () -> Unit = {}) {
        searchClearButton.withAssertion(block = assertion).click()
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

    fun clickNextCodeMenuItem(assertion: () -> Unit = {}) {
        nextCodeMenuItem.withAssertion(block = assertion).click()
    }

    fun assertEditMenuItemIsDisplayed() {
        editMenuItem.assertIsDisplayed()
    }

    fun clickEditMenuItem(assertion: () -> Unit = {}) {
        editMenuItem.withAssertion(block = assertion).click()
    }

    fun assertRemoveMenuItemIsDisplayed() {
        removeMenuItem.assertIsDisplayed()
    }

    fun clickRemoveMenuItem(assertion: () -> Unit = {}) {
        removeMenuItem.withAssertion(block = assertion).click()
    }

    fun assertRemoveSheetTitleIsDisplayed(title: String) {
        hasText(title).assertIsDisplayed()
    }

    fun assertRemoveConfirmButtonIsDisplayed() {
        removeConfirmButton.assertIsDisplayed()
    }

    fun clickRemoveConfirmButton(assertion: () -> Unit = {}) {
        removeConfirmButton.withAssertion(block = assertion).click()
    }

    fun assertRemoveConfirmButtonDoesNotExist() {
        removeConfirmButton.assertDoesNotExist()
    }

    fun assertAddButtonDescriptionEquals(text: String) {
        addButton.assertContentDescriptionEquals(text)
    }

    fun assertAddMenuScanItemIsDisplayed() {
        addMenuScanItem.assertIsDisplayed()
    }

    fun assertAddMenuManualItemIsDisplayed() {
        addMenuManualItem.assertIsDisplayed()
    }

    fun assertAddMenuScanItemTextEquals(text: String) {
        addMenuScanItem.assertTextEquals(text)
    }

    fun assertAddMenuManualItemTextEquals(text: String) {
        addMenuManualItem.assertTextEquals(text)
    }

    fun assertAddMenuScanItemDoesNotExist() {
        addMenuScanItem.assertDoesNotExist()
    }

    fun clickAddMenuScanItem(assertion: () -> Unit = {}) {
        addMenuScanItem.withAssertion(block = assertion).click()
    }

    fun clickAddMenuManualItem(assertion: () -> Unit = {}) {
        addMenuManualItem.withAssertion(block = assertion).click()
    }

    fun assertAddMenuImportItemIsDisplayed() {
        addMenuImportItem.assertIsDisplayed()
    }

    fun assertAddMenuImportItemTextEquals(text: String) {
        addMenuImportItem.assertTextEquals(text)
    }

    fun clickAddMenuImportItem(assertion: () -> Unit = {}) {
        addMenuImportItem.withAssertion(block = assertion).click()
    }

    fun assertAddMenuImportItemDoesNotExist() {
        addMenuImportItem.assertDoesNotExist()
    }

    fun assertAddMenuImageItemIsDisplayed() {
        addMenuImageItem.assertIsDisplayed()
    }

    fun assertAddMenuImageItemDoesNotExist() {
        addMenuImageItem.assertDoesNotExist()
    }

    fun pressEscape() {
        rootContainer.perform { interaction ->
            interaction.performKeyInput {
                keyDown(Key.Escape)
                keyUp(Key.Escape)
            }
        }
    }

    fun assertAddMenuImageItemTextEquals(text: String) {
        addMenuImageItem.assertTextEquals(text)
    }

    fun clickAddMenuImageItem(assertion: () -> Unit = {}) {
        addMenuImageItem.withAssertion(block = assertion).click()
    }

    fun assertAddMenuItemsAreInOrder() {
        val tops = listOf(addMenuImportItem, addMenuManualItem, addMenuImageItem, addMenuScanItem)
            .map { item -> item.getNode().boundsInRoot.top }
        check(tops == tops.sorted() && tops.distinct().size == tops.size) {
            "Add menu items are not ordered from top to bottom: $tops"
        }
    }

    fun assertImageReadingTextEquals(text: String) {
        imageReading.assertTextEquals(text)
    }

    fun assertImageReadingDoesNotExist() {
        imageReading.assertDoesNotExist()
    }

    fun assertImageProblemTitleEquals(text: String) {
        imageProblemTitle.assertTextEquals(text)
    }

    fun assertImageProblemTitleIsNotEmpty() {
        (imageProblemTitle and textIsNotEmpty()).assertExists()
    }

    fun assertImageProblemMessageEquals(text: String) {
        imageProblemMessage.assertTextEquals(text)
    }

    fun assertImageProblemCloseButtonTextEquals(text: String) {
        imageProblemCloseButton.assertTextEquals(text)
    }

    fun assertImageProblemChooseAnotherButtonTextEquals(text: String) {
        imageProblemChooseAnotherButton.assertTextEquals(text)
    }

    fun assertImageProblemDoesNotExist() {
        imageProblemTitle.assertDoesNotExist()
    }

    fun clickImageProblemCloseButton() {
        imageProblemCloseButton.click()
    }

    fun clickImageProblemChooseAnotherButton() {
        imageProblemChooseAnotherButton.click()
    }

    fun assertEmptyImportButtonTextEquals(text: String) {
        emptyImportButton.assertTextEquals(text)
    }

    fun assertEmptyImportButtonDoesNotExist() {
        emptyImportButton.assertDoesNotExist()
    }

    fun clickEmptyImportButton() {
        emptyImportButton.click()
    }

    fun clickAddMenuScrim() {
        addMenuScrim.click()
    }

    fun assertCameraRationaleIsDisplayed() {
        cameraRationaleTitle.assertIsDisplayed()
    }

    fun assertCameraOffIsDisplayed() {
        cameraOffTitle.assertIsDisplayed()
    }

    fun assertCameraRationaleTitleEquals(text: String) {
        cameraRationaleTitle.assertTextEquals(text)
    }

    fun assertCameraRationaleMessageEquals(text: String) {
        cameraRationaleMessage.assertTextEquals(text)
    }

    fun assertCameraRationaleNoteEquals(text: String) {
        cameraRationaleNote.assertTextEquals(text)
    }

    fun assertCameraRationaleDismissButtonTextEquals(text: String) {
        cameraRationaleDismissButton.assertTextEquals(text)
    }

    fun assertCameraRationaleConfirmButtonTextEquals(text: String) {
        cameraRationaleConfirmButton.assertTextEquals(text)
    }

    fun assertCameraRationaleDoesNotExist() {
        cameraRationaleTitle.assertDoesNotExist()
    }

    fun clickCameraRationaleDismissButton() {
        cameraRationaleDismissButton.click()
    }

    fun clickCameraRationaleConfirmButton() {
        cameraRationaleConfirmButton.click()
    }

    fun assertCameraOffTitleEquals(text: String) {
        cameraOffTitle.assertTextEquals(text)
    }

    fun assertCameraOffMessageEquals(text: String) {
        cameraOffMessage.assertTextEquals(text)
    }

    fun assertCameraOffManualButtonTextEquals(text: String) {
        cameraOffManualButton.assertTextEquals(text)
    }

    fun assertCameraOffSettingsButtonTextEquals(text: String) {
        cameraOffSettingsButton.assertTextEquals(text)
    }

    fun assertCameraOffDoesNotExist() {
        cameraOffTitle.assertDoesNotExist()
    }

    fun clickCameraOffManualButton() {
        cameraOffManualButton.click()
    }

    fun clickCameraOffSettingsButton() {
        cameraOffSettingsButton.click()
    }

    fun assertFirstAccountIsMarked() {
        firstAccount.assertIsSelected()
    }

    fun assertFirstAccountIsNotMarked() {
        firstAccount.assertIsNotSelected()
    }

    fun assertToastTextEquals(text: String) {
        toast.assertTextEquals(text)
    }

    fun assertToastIsNotEmpty() {
        (toast and textIsNotEmpty()).withTimeout(CAMERA_READ_TIMEOUT_MILLIS).assertExists()
    }
}
