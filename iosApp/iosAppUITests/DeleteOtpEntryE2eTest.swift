import XCTest

final class DeleteOtpEntryE2eTest: XCTestCase {

    func testDeleteConfirmationClosesAfterEntryIsDeleted() {
        XCUIApplication().launch()

        step("Click Add button") {
            MainMenuPage.clickAddButton()
            AddManualPage.assertAddManualRootContainerIsDisplayed()
        }

        step("Enter OTP data") {
            AddManualPage.typeName("bob@example.com")
            AddManualPage.typeIssuer("Example")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            AddManualPage.assertSaveButtonIsEnabled()
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            MainMenuPage.assertMainMenuRootContainerIsDisplayed()
            OtpPage.assertFirstOtpIsNotEmpty()
        }

        step("Long click first OTP") {
            OtpPage.longClickFirstOtp()
            OtpPage.assertDeleteMenuItemIsDisplayed()
        }

        step("Click Delete menu item") {
            OtpPage.clickDeleteMenuItem()
            OtpPage.assertDeleteConfirmButtonIsDisplayed()
        }

        step("Click Delete confirm button") {
            OtpPage.clickDeleteConfirmButton()
            OtpPage.assertDeleteConfirmButtonDoesNotExist()
        }
    }
}
