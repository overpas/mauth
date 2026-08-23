import XCTest

final class AddOtpEntryE2eTest: XCTestCase {

    func testOtpCodeIsDisplayedAfterEntryIsAddedManually() {
        XCUIApplication().launch()

        MainMenuPage.clickAddButton()

        AddManualPage.typeName("alice@example.com")

        AddManualPage.typeIssuer("Example")

        AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")

        AddManualPage.clickSave()

        MainMenuPage.assertMainMenuRootContainerIsDisplayed()

        OtpPage.assertOtpIsNotEmpty()
    }
}
