import Shared
import XCTest

enum OtpPage {

    private static let firstOtpText = Node(OtpTags.shared.code(index: 0))
    private static let deleteMenuItem = Node(OtpTags.shared.DELETE_MENU_ITEM)
    private static let deleteConfirmButton = Node(OtpTags.shared.DELETE_CONFIRM_BUTTON)

    static func assertFirstOtpIsNotEmpty() {
        firstOtpText.assertTextIsNotEmpty()
    }

    static func longClickFirstOtp() {
        firstOtpText.longPress()
    }

    static func clickDeleteMenuItem() {
        deleteMenuItem.click()
    }

    static func assertDeleteMenuItemIsDisplayed() {
        deleteMenuItem.assertIsDisplayed()
    }

    static func clickDeleteConfirmButton() {
        deleteConfirmButton.click()
    }

    static func assertDeleteConfirmButtonIsDisplayed() {
        deleteConfirmButton.assertIsDisplayed()
    }

    static func assertDeleteConfirmButtonDoesNotExist() {
        deleteConfirmButton.assertDoesNotExist()
    }
}
