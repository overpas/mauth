import Shared
import XCTest

enum ExportPage {

    private static let pickRootContainer = Node(ExportTags.shared.PICK_ROOT_CONTAINER)
    private static let pickCodesItem = Node(ExportTags.shared.PICK_CODES_ITEM)
    private static let chooseRootContainer = Node(ExportTags.shared.CHOOSE_ROOT_CONTAINER)
    private static let chooseShowButton = Node(ExportTags.shared.CHOOSE_SHOW_BUTTON)
    private static let warningTitle = Node(ExportTags.shared.WARNING_TITLE)
    private static let warningConfirmButton = Node(ExportTags.shared.WARNING_CONFIRM_BUTTON)
    private static let codesQr = Node(ExportTags.shared.CODES_QR)

    static func assertPickIsDisplayed() {
        pickRootContainer.assertIsDisplayed()
    }

    static func clickPickCodesItem() {
        pickCodesItem.click()
    }

    static func assertChooseIsDisplayed() {
        chooseRootContainer.assertIsDisplayed()
    }

    static func clickChooseShowButton() {
        chooseShowButton.click()
    }

    static func assertWarningIsDisplayed() {
        warningTitle.assertIsDisplayed()
    }

    static func clickWarningConfirmButton() {
        warningConfirmButton.click()
    }

    static func assertCodesQrIsDisplayed() {
        codesQr.assertIsDisplayed()
    }
}
