import XCTest

final class AppLockScreenOpensE2eTest: XCTestCase {

    func testAppLockScreenOpens() {
        XCUIApplication().launch()

        step("Click More button") {
            AccountsPage.clickMoreButton()
            AccountsPage.assertMoreMenuAppLockItemIsDisplayed()
        }

        step("Click App lock") {
            AccountsPage.clickMoreMenuAppLockItem()
            AppLockSettingsPage.assertIsDisplayed()
            AppLockSettingsPage.assertSwitchIsOff()
        }

        step("Check the intro and the switch") {
            AppLockSettingsPage.assertIntroIsNotEmpty()
            AppLockSettingsPage.assertSwitchIsEnabled()
        }
    }
}
