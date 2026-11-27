import XCTest

final class AppLockE2eTest: XCTestCase {

    func testAppLockNeedsScreenLock() {
        XCUIApplication().launch()

        step("Click More button") {
            AccountsPage.clickMoreButton()
            AccountsPage.assertMoreMenuAppLockItemIsDisplayed()
        }

        step("Click App lock") {
            AccountsPage.clickMoreMenuAppLockItem()
            AppLockPage.assertIsDisplayed()
            AppLockPage.assertSwitchIsOff()
        }

        step("Check the screen lock notice") {
            AppLockPage.assertNoticeIsNotEmpty()
            AppLockPage.assertOpenSettingsButtonIsNotEmpty()
        }
    }
}
