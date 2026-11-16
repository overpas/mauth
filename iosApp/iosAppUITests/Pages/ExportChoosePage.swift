import Shared
import XCTest

enum ExportChoosePage {

    private static let rootContainer = Node(ExportTags.shared.CHOOSE_ROOT_CONTAINER)
    private static let showButton = Node(ExportTags.shared.CHOOSE_SHOW_BUTTON)

    static func assertIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    static func clickShowButton() {
        showButton.click()
    }
}
