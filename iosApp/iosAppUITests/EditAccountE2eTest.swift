import XCTest

final class EditAccountE2eTest: XCTestCase {

    func testAccountIsEditedAndSaved() {
        XCUIApplication().launch()
        let name = "edit\(Int(Date().timeIntervalSince1970) % 1_000_000)"
        let change = "changed\(Int(Date().timeIntervalSince1970) % 1_000_000)"

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuManualItemIsDisplayed()
        }

        step("Click Enter manually") {
            AccountsPage.clickAddMenuManualItem()
            AddManualPage.assertAddManualRootContainerIsDisplayed()
        }

        step("Enter account data") {
            AddManualPage.typeName(name)
            AddManualPage.typeIssuer("Example")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            AddManualPage.assertSaveButtonIsEnabled()
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            AccountsPage.assertRootContainerIsDisplayed()
            AccountsPage.assertFirstAccountIsNotEmpty()
        }

        step("Type search text") {
            AccountsPage.typeSearch(name)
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

        step("Change the name") {
            EditAccountPage.typeName(change)
            EditAccountPage.assertSaveButtonIsEnabled()
        }

        step("Click Save changes button") {
            EditAccountPage.clickSave()
            AccountsPage.assertRootContainerIsDisplayed()
        }

        step("Clear search text") {
            AccountsPage.clickSearchClearButton()
            AccountsPage.assertSearchClearButtonDoesNotExist()
        }

        step("Type changed name in search") {
            AccountsPage.typeSearch(change)
            AccountsPage.assertFirstAccountIsNotEmpty()
        }
    }
}
