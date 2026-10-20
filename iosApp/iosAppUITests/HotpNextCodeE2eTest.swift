import XCTest

final class HotpNextCodeE2eTest: XCTestCase {

    func testMenuClosesAfterNextCodeIsGenerated() {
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
            AddManualPage.typeName("dave@example.com")
            AddManualPage.typeIssuer("Example")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            AddManualPage.clickAdditionalProperties()
            AddManualPage.clickHotpType()
            AddManualPage.assertSaveButtonIsEnabled()
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            AccountsPage.assertRootContainerIsDisplayed()
            AccountsPage.assertHotpAccountIsNotEmpty()
        }

        step("Long click counter based account") {
            AccountsPage.longClickHotpAccount()
            AccountsPage.assertNextCodeMenuItemIsDisplayed()
        }

        step("Click Next code menu item") {
            AccountsPage.clickNextCodeMenuItem()
            AccountsPage.assertNextCodeMenuItemDoesNotExist()
        }

        step("Assert non-empty account is displayed") {
            AccountsPage.assertHotpAccountIsNotEmpty()
        }
    }
}
