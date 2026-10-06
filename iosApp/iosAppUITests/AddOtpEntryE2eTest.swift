import XCTest

final class AddOtpEntryE2eTest: XCTestCase {

    func testOtpCodeIsDisplayedAfterEntryIsAddedManually() {
        XCUIApplication().launch()

        step("Click Add button") {
            MainMenuPage.clickAddButton()
            AddManualPage.assertAddManualRootContainerIsDisplayed()
        }

        step("Enter OTP data") {
            AddManualPage.typeName("alice@example.com")
            AddManualPage.typeIssuer("Example")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            AddManualPage.assertSaveButtonIsEnabled()
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            MainMenuPage.assertMainMenuRootContainerIsDisplayed()
        }

        step("Assert non-empty OTP is displayed") {
            OtpPage.assertFirstOtpIsNotEmpty()
        }
    }
}
