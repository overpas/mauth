import Shared
import XCTest

enum AccountsPage {

    private static let rootContainer = Node(AccountsTags.shared.ROOT_CONTAINER)
    private static let addButton = Node(AccountsTags.shared.ADD_BUTTON)
    private static let emptyState = Node(AccountsTags.shared.EMPTY_STATE)
    private static let searchField = Node(AccountsTags.shared.SEARCH_FIELD)
    private static let searchClearButton = Node(AccountsTags.shared.SEARCH_CLEAR_BUTTON)
    private static let firstAccount = Node(AccountsTags.shared.account(index: 0))
    private static let hotpAccount = Node(identifierPrefix: AccountsTags.shared.ACCOUNT_PREFIX, labelContaining: "Counter")
    private static let moreButton = Node(AccountsTags.shared.MORE_BUTTON)
    private static let moreMenuExportItem = Node(AccountsTags.shared.MORE_MENU_EXPORT_ITEM)
    private static let moreMenuSyncItem = Node(AccountsTags.shared.MORE_MENU_SYNC_ITEM)
    private static let moreMenuAppLockItem = Node(AccountsTags.shared.MORE_MENU_APP_LOCK_ITEM)
    private static let toast = Node(AccountsTags.shared.TOAST)
    private static let nextCodeMenuItem = Node(AccountsTags.shared.MENU_NEXT_CODE_ITEM)
    private static let editMenuItem = Node(AccountsTags.shared.MENU_EDIT_ITEM)
    private static let removeMenuItem = Node(AccountsTags.shared.MENU_REMOVE_ITEM)
    private static let removeConfirmButton = Node(AccountsTags.shared.REMOVE_CONFIRM_BUTTON)
    private static let addMenuScanItem = Node(AccountsTags.shared.ADD_MENU_SCAN_ITEM)
    private static let addMenuManualItem = Node(AccountsTags.shared.ADD_MENU_MANUAL_ITEM)
    private static let addMenuImportItem = Node(AccountsTags.shared.ADD_MENU_IMPORT_ITEM)
    private static let addMenuImageItem = Node(AccountsTags.shared.ADD_MENU_IMAGE_ITEM)
    private static let imageProblemTitle = Node(AccountsTags.shared.IMAGE_PROBLEM_TITLE)
    private static let cameraRationaleTitle = Node(AccountsTags.shared.CAMERA_RATIONALE_TITLE)
    private static let cameraRationaleConfirmButton = Node(AccountsTags.shared.CAMERA_RATIONALE_CONFIRM_BUTTON)
    private static let cameraOffTitle = Node(AccountsTags.shared.CAMERA_OFF_TITLE)

    static func assertRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    static func clickAddButton() {
        addButton.click()
    }

    static func assertAddButtonIsDisplayed() {
        addButton.assertIsDisplayed()
    }

    static func typeSearch(_ text: String) {
        searchField.typeText(text)
    }

    static func clickSearchClearButton() {
        searchClearButton.click()
    }

    static func assertSearchClearButtonIsDisplayed() {
        searchClearButton.assertIsDisplayed()
    }

    static func assertSearchClearButtonDoesNotExist() {
        searchClearButton.assertDoesNotExist()
    }

    static func assertEmptyStateIsDisplayed() {
        emptyState.assertIsDisplayed()
    }

    static func assertFirstAccountIsNotEmpty() {
        firstAccount.assertTextIsNotEmpty()
    }

    static func assertAccountIsNotEmpty(named name: String) {
        Node(identifierPrefix: AccountsTags.shared.ACCOUNT_PREFIX, labelContaining: name).assertTextIsNotEmpty()
    }

    static func assertHotpAccountIsNotEmpty() {
        hotpAccount.scrollTo(in: rootContainer).assertTextIsNotEmpty()
    }

    static func clickFirstAccount() {
        firstAccount.click()
    }

    static func longClickFirstAccount() {
        firstAccount.longPress()
    }

    static func longClickHotpAccount() {
        hotpAccount.scrollTo(in: rootContainer).longPress()
    }

    static func assertNextCodeMenuItemIsDisplayed() {
        nextCodeMenuItem.assertIsDisplayed()
    }

    static func assertNextCodeMenuItemDoesNotExist() {
        nextCodeMenuItem.assertDoesNotExist()
    }

    static func clickNextCodeMenuItem() {
        nextCodeMenuItem.click()
    }

    static func assertEditMenuItemIsDisplayed() {
        editMenuItem.assertIsDisplayed()
    }

    static func clickEditMenuItem() {
        editMenuItem.click()
    }

    static func assertRemoveMenuItemIsDisplayed() {
        removeMenuItem.assertIsDisplayed()
    }

    static func clickRemoveMenuItem() {
        removeMenuItem.click()
    }

    static func assertRemoveConfirmButtonIsDisplayed() {
        removeConfirmButton.assertIsDisplayed()
    }

    static func clickRemoveConfirmButton() {
        removeConfirmButton.click()
    }

    static func assertRemoveConfirmButtonDoesNotExist() {
        removeConfirmButton.assertDoesNotExist()
    }

    static func assertAddMenuScanItemIsDisplayed() {
        addMenuScanItem.assertIsDisplayed()
    }

    static func assertAddMenuManualItemIsDisplayed() {
        addMenuManualItem.assertIsDisplayed()
    }

    static func clickAddMenuScanItem() {
        addMenuScanItem.click()
    }

    static func clickAddMenuManualItem() {
        addMenuManualItem.click()
    }

    static func assertAddMenuImageItemIsDisplayed() {
        addMenuImageItem.assertIsDisplayed()
    }

    static func clickAddMenuImageItem() {
        addMenuImageItem.click()
    }

    static func assertImageProblemTitleIsNotEmpty() {
        imageProblemTitle.assertTextIsNotEmpty()
    }

    static func assertAddMenuImportItemIsDisplayed() {
        addMenuImportItem.assertIsDisplayed()
    }

    static func clickAddMenuImportItem() {
        addMenuImportItem.click()
    }

    static func assertCameraRationaleIsDisplayed() {
        cameraRationaleTitle.assertIsDisplayed()
    }

    static func clickCameraRationaleConfirmButton() {
        cameraRationaleConfirmButton.click()
    }

    static func assertCameraOffIsDisplayed() {
        cameraOffTitle.assertIsDisplayed()
    }

    static func clickMoreButton() {
        moreButton.click()
    }

    static func assertMoreMenuExportItemIsDisplayed() {
        moreMenuExportItem.assertIsDisplayed()
    }

    static func clickMoreMenuExportItem() {
        moreMenuExportItem.click()
    }

    static func assertMoreMenuSyncItemIsDisplayed() {
        moreMenuSyncItem.assertIsDisplayed()
    }

    static func clickMoreMenuSyncItem() {
        moreMenuSyncItem.click()
    }

    static func assertMoreMenuAppLockItemIsDisplayed() {
        moreMenuAppLockItem.assertIsDisplayed()
    }

    static func clickMoreMenuAppLockItem() {
        moreMenuAppLockItem.click()
    }

    static func assertToastIsNotEmpty() {
        toast.assertTextIsNotEmpty()
    }
}
