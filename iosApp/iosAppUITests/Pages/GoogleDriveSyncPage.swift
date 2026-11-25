import Shared
import XCTest

enum GoogleDriveSyncPage {

    private static let backButton = Node(GoogleDriveSyncTags.shared.BACK_BUTTON)
    private static let title = Node(GoogleDriveSyncTags.shared.TITLE)
    private static let switchRow = Node(GoogleDriveSyncTags.shared.SWITCH)

    static func assertIsDisplayed() {
        title.assertIsDisplayed()
    }

    static func assertSwitchIsOff() {
        switchRow.assertIsNotSelected()
    }

    static func clickBackButton() {
        backButton.click()
    }
}
