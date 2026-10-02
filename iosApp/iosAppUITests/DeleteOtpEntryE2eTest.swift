import XCTest

final class DeleteOtpEntryE2eTest: XCTestCase {

    func testDeleteConfirmationClosesAfterEntryIsDeleted() {
        XCUIApplication().launch()

        step("Click Add button") {
            MainMenuPage.clickAddButton()
        }

        step("Enter OTP data") {
            AddManualPage.typeName("bob@example.com")
            AddManualPage.typeIssuer("Example")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            MainMenuPage.assertMainMenuRootContainerIsDisplayed()
        }

        step("Long click first OTP") {
            OtpPage.longClickFirstOtp()
        }

        step("Click Delete menu item") {
            OtpPage.clickDeleteMenuItem()
        }

        step("Click Delete confirm button") {
            OtpPage.clickDeleteConfirmButton()
        }

        step("Assert delete confirmation is closed") {
            OtpPage.assertDeleteConfirmButtonDoesNotExist()
        }
    }
}
