import Shared
import XCTest

enum AppLockSettingsPage {

    private static let title = Node(LockTags.shared.SETTINGS_TITLE)
    private static let switchRow = Node(LockTags.shared.SETTINGS_SWITCH)
    private static let intro = Node(LockTags.shared.SETTINGS_INTRO)

    static func assertIsDisplayed() {
        title.assertIsDisplayed()
    }

    static func assertSwitchIsOff() {
        switchRow.assertIsNotSelected()
    }

    static func assertSwitchIsEnabled() {
        switchRow.assertIsEnabled()
    }

    static func assertIntroIsNotEmpty() {
        intro.assertTextIsNotEmpty()
    }
}
