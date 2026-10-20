import XCTest

final class AddAccountE2eTest: XCTestCase {

    func testAccountCodeIsDisplayedAfterAccountIsAddedManually() {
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

    func testAccountIsSavedAfterSecretErrorIsFixed() {
        XCUIApplication().launch()

        step("Click Add account button") {
            AccountsPage.clickAddButton()
            AccountsPage.assertAddMenuManualItemIsDisplayed()
        }

        step("Click Enter manually") {
            AccountsPage.clickAddMenuManualItem()
            AddManualPage.assertAddManualRootContainerIsDisplayed()
        }

        step("Enter name and issuer") {
            AddManualPage.typeName("erin@example.com")
            AddManualPage.typeIssuer("Example")
            AddManualPage.assertSaveButtonIsNotEnabled()
        }

        step("Enter secret with a bad character") {
            AddManualPage.typeSecret("jbsw y3dp ehpk 3pxp8")
            AddManualPage.assertSecretErrorIsDisplayed()
            AddManualPage.assertSaveButtonIsNotEnabled()
        }

        step("Remove the last character") {
            AddManualPage.removeLastCharacterOfSecret()
            AddManualPage.assertSecretErrorIsNotDisplayed()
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
