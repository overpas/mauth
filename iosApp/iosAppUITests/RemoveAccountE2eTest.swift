import XCTest

final class RemoveAccountE2eTest: XCTestCase {

    func testRemoveConfirmationClosesAfterAccountIsRemoved() {
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuManualItemIsDisplayed()
        }

        step("Click Enter manually") {
            AccountsPage.clickAddMenuManualItem()
            AddManualPage.assertAddManualRootContainerIsDisplayed()
        }

        step("Enter account data") {
            AddManualPage.typeName("bob@example.com")
            AddManualPage.typeIssuer("Example")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            AddManualPage.assertSaveButtonIsEnabled()
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            AccountsPage.assertRootContainerIsDisplayed()
            AccountsPage.assertFirstAccountIsNotEmpty()
        }

        step("Long click first account") {
            AccountsPage.longClickFirstAccount()
            AccountsPage.assertRemoveMenuItemIsDisplayed()
        }

        step("Click Remove from mAuth menu item") {
            AccountsPage.clickRemoveMenuItem()
            AccountsPage.assertRemoveConfirmButtonIsDisplayed()
        }

        step("Click Remove from mAuth confirm button") {
            AccountsPage.clickRemoveConfirmButton()
            AccountsPage.assertRemoveConfirmButtonDoesNotExist()
        }
    }
}
