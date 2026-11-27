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
            AppLockPage.assertIsDisplayed()
            AppLockPage.assertSwitchIsOff()
        }

        step("Check the intro and the switch") {
            AppLockPage.assertIntroIsNotEmpty()
            AppLockPage.assertSwitchIsEnabled()
        }
    }
}
