import XCTest

final class SearchAccountE2eTest: XCTestCase {

    func testFoundAccountIsDisplayedAfterSearch() {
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
            AddManualPage.typeIssuer("Searchable")
            AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            AddManualPage.assertSaveButtonIsEnabled()
        }

        step("Click Save button") {
            AddManualPage.clickSave()
            AccountsPage.assertRootContainerIsDisplayed()
            AccountsPage.assertFirstAccountIsNotEmpty()
        }

        step("Type search text") {
            AccountsPage.typeSearch("searchable")
            AccountsPage.assertFirstAccountIsNotEmpty()
            AccountsPage.assertSearchClearButtonIsDisplayed()
        }

        step("Click clear search button") {
            AccountsPage.clickSearchClearButton()
            AccountsPage.assertSearchClearButtonDoesNotExist()
        }
    }
}
