import Shared
import XCTest

enum ScanPage {

    private static let rootContainer = Node(ScanTags.shared.ROOT_CONTAINER)
    private static let closeButton = Node(ScanTags.shared.CLOSE_BUTTON)
    private static let title = Node(ScanTags.shared.TITLE)
    private static let notice = Node(ScanTags.shared.NOTICE)
    private static let enterManuallyButton = Node(ScanTags.shared.ENTER_MANUALLY_BUTTON)

    static func assertRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    static func assertTitleIsNotEmpty() {
        title.assertTextIsNotEmpty()
    }

    static func assertNoticeIsNotEmpty() {
        notice.assertTextIsNotEmpty()
    }

    static func clickCloseButton() {
        closeButton.click()
    }

    static func clickEnterManuallyButton() {
        enterManuallyButton.click()
    }
}
