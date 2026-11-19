import XCTest

final class GoogleDriveSyncE2eTest: XCTestCase {

    func testSyncScreenOpensFromMoreMenu() {
        XCUIApplication().launch()

        step("Click More button") {
            AccountsPage.clickMoreButton()
            AccountsPage.assertMoreMenuSyncItemIsDisplayed()
        }

        step("Click Google Drive sync") {
            AccountsPage.clickMoreMenuSyncItem()
            GoogleDriveSyncPage.assertIsDisplayed()
            GoogleDriveSyncPage.assertSwitchIsOff()
        }

        step("Click Back button") {
            GoogleDriveSyncPage.clickBackButton()
            AccountsPage.assertRootContainerIsDisplayed()
        }
    }
}
