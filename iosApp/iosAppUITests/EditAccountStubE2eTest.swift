import XCTest

final class EditAccountStubE2eTest: XCTestCase {

    func testComingSoonMessageIsDisplayedAfterEditIsPicked() {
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
            AddManualPage.typeName("carol@example.com")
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
            AccountsPage.assertEditMenuItemIsDisplayed()
        }

        step("Click Edit account menu item") {
            AccountsPage.clickEditMenuItem()
            EditAccountPage.assertEditAccountRootContainerIsDisplayed()
        }
    }
}
