import XCTest

final class AddAccountE2eTest: XCTestCase {

    func testAccountCodeIsDisplayedAfterAccountIsAddedManually() {
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AddManualPage.assertAddManualRootContainerIsDisplayed()
        }

        step("Enter account data") {
            AddManualPage.typeName("alice@example.com")
            AddManualPage.typeIssuer("Example")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            AddManualPage.assertSaveButtonIsEnabled()
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            AccountsPage.assertRootContainerIsDisplayed()
        }

        step("Assert non-empty account is displayed") {
            AccountsPage.assertFirstAccountIsNotEmpty()
        }
    }
}
