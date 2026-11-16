import Shared
import XCTest

enum ExportWarningPage {

    private static let title = Node(ExportTags.shared.WARNING_TITLE)
    private static let confirmButton = Node(ExportTags.shared.WARNING_CONFIRM_BUTTON)

    static func assertIsDisplayed() {
        title.assertIsDisplayed()
    }

    static func clickConfirmButton() {
        confirmButton.click()
    }
}
