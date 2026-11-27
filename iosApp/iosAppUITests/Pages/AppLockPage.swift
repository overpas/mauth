import Shared
import XCTest

enum AppLockPage {

    private static let title = Node(LockTags.shared.SETTINGS_TITLE)
    private static let switchRow = Node(LockTags.shared.SETTINGS_SWITCH)
    private static let notice = Node(LockTags.shared.SETTINGS_NOTICE)
    private static let openSettingsButton = Node(LockTags.shared.SETTINGS_OPEN_SETTINGS_BUTTON)

    static func assertIsDisplayed() {
        title.assertIsDisplayed()
    }

    static func assertSwitchIsOff() {
        switchRow.assertIsNotSelected()
    }

    static func assertNoticeIsNotEmpty() {
        notice.assertTextIsNotEmpty()
    }

    static func assertOpenSettingsButtonIsNotEmpty() {
        openSettingsButton.assertTextIsNotEmpty()
    }
}
