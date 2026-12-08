import XCTest

final class ExportAccountsE2eTest: XCTestCase {

    func testTransferCodeShowsAfterWarning() {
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

        step("Click More button") {
            AccountsPage.clickMoreButton()
            AccountsPage.assertMoreMenuExportItemIsDisplayed()
        }

        step("Click Export accounts") {
            AccountsPage.clickMoreMenuExportItem()
            ExportPickPage.assertIsDisplayed()
        }

        step("Click Transfer codes") {
            ExportPickPage.clickCodesItem()
            ExportChoosePage.assertIsDisplayed()
        }

        step("Click the show codes button") {
            ExportChoosePage.clickShowButton()
            ExportWarningPage.assertIsDisplayed()
        }

        step("Click Show codes") {
            ExportWarningPage.clickConfirmButton()
            ExportCodesPage.assertQrIsDisplayed()
        }
    }

    func testSingleCodeShowsAfterWarning() {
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

        step("Click More button") {
            AccountsPage.clickMoreButton()
            AccountsPage.assertMoreMenuExportItemIsDisplayed()
        }

        step("Click Export accounts") {
            AccountsPage.clickMoreMenuExportItem()
            ExportPickPage.assertIsDisplayed()
        }

        step("Click One QR code per account") {
            ExportPickPage.clickSingleItem()
            ExportChoosePage.assertIsDisplayed()
        }

        step("Click the show codes button") {
            ExportChoosePage.clickShowButton()
            ExportWarningPage.assertIsDisplayed()
        }

        step("Click Show codes") {
            ExportWarningPage.clickConfirmButton()
            ExportCodesPage.assertQrIsDisplayed()
        }
    }
}
