import Shared
import XCTest

enum ExportPickPage {

    private static let rootContainer = Node(ExportTags.shared.PICK_ROOT_CONTAINER)
    private static let codesItem = Node(ExportTags.shared.PICK_CODES_ITEM)
    private static let singleItem = Node(ExportTags.shared.PICK_SINGLE_ITEM)

    static func assertIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    static func clickCodesItem() {
        codesItem.click()
    }

    static func clickSingleItem() {
        singleItem.click()
    }
}
