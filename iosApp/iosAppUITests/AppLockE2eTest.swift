import XCTest

final class AppLockE2eTest: XCTestCase {

    func testAppLockScreenOpensWithSwitchOff() {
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
